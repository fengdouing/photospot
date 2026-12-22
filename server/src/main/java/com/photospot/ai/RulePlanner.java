package com.photospot.ai;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.photospot.ai.agent.tool.WeatherTool;
import com.photospot.entity.Spot;
import com.photospot.mapper.PhotoMapper;
import com.photospot.mapper.SpotMapper;
import com.photospot.vo.AgentStepVO;
import com.photospot.vo.PhotoRefVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.PlanStopVO;
import com.photospot.vo.PlanVO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * 规则模式（降级方案）：不调大模型，纯 SQL + 规则生成同样结构的 PlanVO。
 * 触发时机：① 没配 AI_API_KEY；② 大模型报错 / 超时；③ 事实校验不通过。
 * 目标：无论哪种情况，接口都不空白、页面不白屏。
 */
@Component
public class RulePlanner {

    private final SpotMapper spotMapper;
    private final PhotoMapper photoMapper;
    private final WeatherTool weatherTool;

    public RulePlanner(SpotMapper spotMapper, PhotoMapper photoMapper, WeatherTool weatherTool) {
        this.spotMapper = spotMapper;
        this.photoMapper = photoMapper;
        this.weatherTool = weatherTool;
    }

    /** 生成一份「按 favCount 排序」的机位规划 */
    public PlanVO plan(String query, String city, IntentParser.PlanIntent intent, Consumer<AgentStepVO> onStep) {
        emit(onStep, new AgentStepVO(1, "intent", "ok", intent.describe()));

        // 城市 → 城市+题材+难度 → 城市+难度 → 只有城市，逐级放宽，尽量不返回空
        List<Spot> spots = searchSpots(city, intent.theme(), intent.maxDifficulty());
        if (spots.isEmpty() && intent.theme() != null) {
            spots = searchSpots(city, null, intent.maxDifficulty());
        }
        if (spots.isEmpty()) {
            spots = searchSpots(city, null, null);
        }
        emit(onStep, new AgentStepVO(2, "search_spots", spots.isEmpty() ? "fail" : "ok",
                spots.isEmpty() ? "没有找到匹配的机位" : "找到 " + spots.size() + " 个候选机位"));

        PlanVO vo = new PlanVO();
        vo.setWeather(weatherTool.query(city, LocalDate.now().toString()));

        if (spots.isEmpty()) {
            vo.setStops(new ArrayList<>());
            vo.setSummary(city == null || city.isBlank()
                    ? "暂时没有可用的机位数据，先去「机位」页建一个吧"
                    : "「" + city + "」还没有收录机位，换个城市或先去「机位」页新建一个吧");
            return vo;
        }

        // 按可用时长决定去几个机位：1 小时 → 1 个，2 小时 → 3 个，半天 → 4 个
        int maxStops = intent.hours() == null ? 3 : (int) Math.max(1, Math.min(4, Math.round(intent.hours() / 0.75)));
        List<Spot> picked = new ArrayList<>(spots.subList(0, Math.min(maxStops, spots.size())));

        int cursor = Math.max(0, Math.min(23, intent.startHour())) * 60;
        int startMin = cursor;
        int idx = 1;
        for (Spot s : picked) {
            PlanStopVO stop = new PlanStopVO();
            stop.setOrder(idx++);
            stop.setSpotId(s.getId());
            stop.setSpotName(s.getName());
            stop.setArriveAt(fmt(cursor));
            int stay = stayMinutes(s, intent);
            stop.setStayMinutes(stay);
            stop.setBestTime(s.getBestTime());
            stop.setOrientation(s.getOrientation());
            stop.setDifficulty(s.getDifficulty());
            stop.setReason(reason(s));
            stop.setParamsTip(paramsTip(s.getTheme()));
            stop.setRefPhotos(refPhotos(s.getId(), 2));
            vo.getStops().add(stop);
            cursor += stay + 15;
        }
        emit(onStep, new AgentStepVO(3, "rank_photos", "ok", "已为 " + picked.size() + " 个机位挑选参考作品"));

        vo.setSummary(String.format("%s %s-%s，%d 个机位，总步行约 %.1fkm",
                intent.dayLabel(), fmt(startMin), fmt(cursor - 15), picked.size(), totalKm(picked)));
        emit(onStep, new AgentStepVO(4, "rule_plan", "ok", "已按收藏数 + 题材匹配生成路线"));
        return vo;
    }

    /** 只查 status=1 且未删除的机位，按收藏数倒序（降级链的核心排序） */
    private List<Spot> searchSpots(String city, String theme, Integer maxDifficulty) {
        LambdaQueryWrapper<Spot> w = new LambdaQueryWrapper<>();
        w.eq(Spot::getStatus, 1).isNull(Spot::getDeletedAt);
        if (city != null && !city.isBlank()) {
            w.eq(Spot::getCity, city);
        }
        if (theme != null && !theme.isBlank()) {
            w.eq(Spot::getTheme, theme);
        }
        if (maxDifficulty != null) {
            w.le(Spot::getDifficulty, maxDifficulty);
        }
        w.orderByDesc(Spot::getFavCount).orderByDesc(Spot::getPhotoCount).orderByDesc(Spot::getId);
        w.last("LIMIT 8");
        return spotMapper.selectList(w);
    }

    private static int stayMinutes(Spot s, IntentParser.PlanIntent intent) {
        if (intent.hours() != null && intent.hours() <= 1) {
            return 30;
        }
        if ("夜景".equals(s.getTheme())) {
            return 60;
        }
        return 45;
    }

    private static String reason(Spot s) {
        StringBuilder sb = new StringBuilder();
        if (s.getBestTime() != null && !s.getBestTime().isBlank()) {
            sb.append("最佳时段：").append(s.getBestTime()).append("；");
        }
        if (s.getOrientation() != null && !s.getOrientation().isBlank()) {
            sb.append("朝向").append(s.getOrientation()).append("；");
        }
        if (s.getTheme() != null && !s.getTheme().isBlank()) {
            sb.append("题材「").append(s.getTheme()).append("」");
        }
        sb.append(" · 收藏 ").append(s.getFavCount() == null ? 0 : s.getFavCount())
          .append(" · 作品 ").append(s.getPhotoCount() == null ? 0 : s.getPhotoCount());
        return sb.toString();
    }

    /** 按题材给一组起步参数 */
    private static String paramsTip(String theme) {
        if (theme == null) {
            return "f/8 1/125s ISO100，建议带三脚架";
        }
        return switch (theme) {
            case "夜景" -> "f/8 8~15s ISO100，建议带三脚架 + 快门线";
            case "风光" -> "f/8~f/11 1/125s ISO100，可加 CPL / ND 滤镜";
            case "建筑" -> "f/8 1/250s ISO100，注意竖直线条与透视校正";
            case "街拍" -> "f/2.8 1/250s ISO400，抓拍为主";
            case "人像" -> "f/1.8 1/200s ISO200，注意眼神光";
            case "星空" -> "f/2.8 20s ISO3200，使用三脚架";
            default -> "f/8 1/125s ISO100";
        };
    }

    /** 该机位下点赞最高的若干作品 */
    private List<PhotoRefVO> refPhotos(Long spotId, int limit) {
        List<PhotoCardVO> list = new ArrayList<>(photoMapper.selectBySpot(spotId, 30));
        list.sort(Comparator.comparingInt((PhotoCardVO c) -> c.getLikeCount() == null ? 0 : c.getLikeCount()).reversed());
        List<PhotoRefVO> refs = new ArrayList<>();
        for (PhotoCardVO c : list) {
            if (refs.size() >= limit) {
                break;
            }
            PhotoRefVO r = new PhotoRefVO();
            r.setPhotoId(c.getId());
            r.setTitle(c.getTitle());
            r.setCoverUrl(toUrl(c.getCoverKey()));
            refs.add(r);
        }
        return refs;
    }

    private static String toUrl(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return (key.startsWith("http") || key.startsWith("/")) ? key : "/" + key;
    }

    /** 相邻机位的直线距离之和（公里） */
    private static double totalKm(List<Spot> spots) {
        double km = 0;
        for (int i = 1; i < spots.size(); i++) {
            Spot a = spots.get(i - 1);
            Spot b = spots.get(i);
            if (a.getLat() == null || a.getLng() == null || b.getLat() == null || b.getLng() == null) {
                continue;
            }
            km += haversine(a.getLat().doubleValue(), a.getLng().doubleValue(),
                    b.getLat().doubleValue(), b.getLng().doubleValue());
        }
        return km;
    }

    private static double haversine(double lat1, double lng1, double lat2, double lng2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * r * Math.asin(Math.sqrt(a));
    }

    private static String fmt(int minutes) {
        int m = ((minutes % 1440) + 1440) % 1440;
        return String.format("%02d:%02d", m / 60, m % 60);
    }

    private static void emit(Consumer<AgentStepVO> onStep, AgentStepVO step) {
        if (onStep != null) {
            onStep.accept(step);
        }
    }
}