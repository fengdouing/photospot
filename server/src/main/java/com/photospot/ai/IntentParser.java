package com.photospot.ai;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.photospot.entity.Spot;
import com.photospot.mapper.SpotMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 意图识别：把「周六下午在陆家嘴，有2小时，想拍城市夜景，别太难走」拆成结构化字段。
 * 默认走关键词规则（0 token 成本、结果稳定）；只有配置了 photospot.ai.intent-model 时
 * 才会用便宜的小模型补一次识别，模型失败自动退回规则结果。
 */
@Component
public class IntentParser {

    private static final Logger log = LoggerFactory.getLogger(IntentParser.class);

    /** 时长：2小时 / 1.5h / 2个小时 */
    private static final Pattern HOURS = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:个)?(?:小时|h|H)");

    /** 题材关键词，按顺序匹配（夜景放在建筑前面，避免「城市夜景」被判成建筑） */
    private static final String[][] THEME_KEYWORDS = {
            {"夜景", "夜景"}, {"蓝调", "夜景"}, {"灯光", "夜景"}, {"夜", "夜景"},
            {"建筑", "建筑"}, {"高楼", "建筑"}, {"大楼", "建筑"}, {"城市", "建筑"},
            {"街拍", "街拍"}, {"扫街", "街拍"}, {"街头", "街拍"}, {"人文", "街拍"},
            {"人像", "人像"}, {"写真", "人像"}, {"模特", "人像"},
            {"风光", "风光"}, {"日出", "风光"}, {"日落", "风光"}, {"风景", "风光"},
            {"湖", "风光"}, {"海", "风光"}, {"山", "风光"}, {"自然", "风光"},
            {"星空", "星空"}, {"银河", "星空"},
            {"微距", "微距"}, {"花", "微距"},
    };

    /** 说这些词 = 不想走太远，难度上限压到 2 */
    private static final String[] EASY_WORDS = {
            "别太难走", "不要太难", "不难走", "好走", "轻松", "带娃", "带孩子", "带老人",
            "不想走太远", "不累", "省力", "随便逛逛"
    };

    private static final String[] WEEK_DAYS = {
            "周一", "周二", "周三", "周四", "周五", "周六", "周日"
    };

    private final SpotMapper spotMapper;
    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;

    public IntentParser(SpotMapper spotMapper, LlmClient llmClient, ObjectMapper objectMapper) {
        this.spotMapper = spotMapper;
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
    }

    /** 结构化意图：city / theme / maxDifficulty / hours / startHour / dayLabel */
    public record PlanIntent(String city, String theme, Integer maxDifficulty, Double hours,
                             int startHour, String dayLabel) {

        /** 给前端步骤时间线用的一句话描述 */
        public String describe() {
            StringBuilder sb = new StringBuilder("已识别：");
            sb.append(city == null ? "不限城市" : "城市=" + city);
            sb.append(" · 题材=").append(theme == null ? "不限" : theme);
            sb.append(" · 难度≤").append(maxDifficulty == null ? "不限" : maxDifficulty);
            sb.append(" · 时长=").append(hours == null ? "不限" : trimNum(hours) + " 小时");
            return sb.toString();
        }

        private static String trimNum(double d) {
            return d == Math.floor(d) ? String.valueOf((int) d) : String.valueOf(d);
        }
    }

    /** 主入口：先规则、再（可选）小模型 */
    public PlanIntent parse(String query, String city) {
        String q = query == null ? "" : query.trim();
        List<Spot> spots = listSpots();
        PlanIntent rule = new PlanIntent(
                resolveCity(q, city, spots),
                // 判断题材前先去掉城市名 / 机位名，避免「上海」的「海」被当成风光题材
                matchTheme(stripPlaces(q, spots)),
                matchDifficulty(q),
                matchHours(q),
                matchStartHour(q),
                matchDay(q));
        return mergeWithSmallModel(q, rule);
    }

    // ---------- 规则识别 ----------

    private String resolveCity(String q, String cityParam, List<Spot> spots) {
        if (cityParam != null && !cityParam.isBlank()) {
            return cityParam.trim();
        }
        // 1) 需求里直接出现城市名（上海 / 南京 / 杭州 …）
        for (Spot s : spots) {
            if (s.getCity() != null && !s.getCity().isBlank() && q.contains(s.getCity())) {
                return s.getCity();
            }
        }
        // 2) 需求里出现机位名或机位名里的一个词（如「外滩」「陆家嘴」「玄武湖」）
        for (Spot s : spots) {
            if (nameHit(s.getName(), q)) {
                return s.getCity();
            }
        }
        return null;
    }

    private List<Spot> listSpots() {
        try {
            return spotMapper.selectList(new LambdaQueryWrapper<Spot>()
                    .eq(Spot::getStatus, 1)
                    .isNull(Spot::getDeletedAt)
                    .select(Spot::getCity, Spot::getName));
        } catch (Exception e) {
            log.warn("读取机位城市失败：{}", e.getMessage());
            return List.of();
        }
    }

    /** 把城市名、机位名（含机位名里的词）从 query 里抹掉，剩下的才是「题材关键词」该看的文本 */
    private static String stripPlaces(String q, List<Spot> spots) {
        String s = q;
        for (Spot spot : spots) {
            if (spot.getCity() != null && !spot.getCity().isBlank()) {
                s = s.replace(spot.getCity(), " ");
            }
            if (spot.getName() != null && !spot.getName().isBlank()) {
                s = s.replace(spot.getName(), " ");
                for (String part : spot.getName().split("[·\\-—\\s、,，/|()（）]+")) {
                    if (part.length() >= 2) {
                        s = s.replace(part, " ");
                    }
                }
            }
        }
        return s;
    }

    private static boolean nameHit(String name, String q) {
        if (name == null || name.isBlank()) {
            return false;
        }
        if (q.contains(name)) {
            return true;
        }
        for (String part : name.split("[·\\-—\\s、,，/|()（）]+")) {
            if (part.length() >= 2 && q.contains(part)) {
                return true;
            }
        }
        return false;
    }

    private String matchTheme(String q) {
        for (String[] kw : THEME_KEYWORDS) {
            if (q.contains(kw[0])) {
                return kw[1];
            }
        }
        return null;
    }

    private Integer matchDifficulty(String q) {
        for (String w : EASY_WORDS) {
            if (q.contains(w)) {
                return 2;
            }
        }
        if (q.contains("挑战") || q.contains("走远点") || q.contains("不怕累")) {
            return 5;
        }
        return null;
    }

    private Double matchHours(String q) {
        Matcher m = HOURS.matcher(q);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (q.contains("半天")) {
            return 4.0;
        }
        if (q.contains("一整天") || q.contains("全天") || q.contains("一天")) {
            return 8.0;
        }
        return null;
    }

    private int matchStartHour(String q) {
        if (q.contains("清晨") || q.contains("早上") || q.contains("日出")) {
            return 6;
        }
        if (q.contains("上午")) {
            return 9;
        }
        if (q.contains("中午")) {
            return 12;
        }
        if (q.contains("下午")) {
            return 15;
        }
        if (q.contains("傍晚") || q.contains("黄昏") || q.contains("日落")) {
            return 17;
        }
        if (q.contains("晚上") || q.contains("夜") || q.contains("蓝调")) {
            return 19;
        }
        return 15;
    }

    private String matchDay(String q) {
        for (String d : WEEK_DAYS) {
            if (q.contains(d)) {
                return d;
            }
        }
        if (q.contains("星期六")) {
            return "周六";
        }
        if (q.contains("星期天") || q.contains("星期日")) {
            return "周日";
        }
        if (q.contains("明天")) {
            return "明天";
        }
        return "今天";
    }

    // ---------- 可选：小模型补一次意图 ----------

    private PlanIntent mergeWithSmallModel(String q, PlanIntent rule) {
        try {
            String json = llmClient.classifyIntent(q);
            if (json == null || json.isBlank()) {
                return rule;
            }
            String cleaned = extractJson(json);
            if (cleaned == null) {
                return rule;
            }
            JsonNode n = objectMapper.readTree(cleaned);
            String city = text(n, "city");
            String theme = text(n, "theme");
            Integer diff = n.path("maxDifficulty").isNumber() ? n.path("maxDifficulty").asInt() : null;
            Double hours = n.path("hours").isNumber() ? n.path("hours").asDouble() : null;
            Integer startHour = n.path("startHour").isNumber() ? n.path("startHour").asInt() : null;
            return new PlanIntent(
                    city != null ? city : rule.city(),
                    theme != null ? theme : rule.theme(),
                    diff != null ? diff : rule.maxDifficulty(),
                    hours != null ? hours : rule.hours(),
                    startHour != null ? startHour : rule.startHour(),
                    rule.dayLabel());
        } catch (Exception e) {
            log.warn("小模型意图识别结果不可用，沿用规则结果：{}", e.getMessage());
            return rule;
        }
    }

    private static String text(JsonNode n, String field) {
        JsonNode v = n.path(field);
        if (v.isMissingNode() || v.isNull()) {
            return null;
        }
        String t = v.asText("").trim();
        return t.isEmpty() || "null".equalsIgnoreCase(t) ? null : t;
    }

    private static String extractJson(String content) {
        String s = content.trim();
        int fence = s.indexOf("```");
        if (fence >= 0) {
            int nl = s.indexOf('\n', fence);
            int end = nl < 0 ? -1 : s.indexOf("```", nl);
            if (nl > 0 && end > nl) {
                s = s.substring(nl + 1, end).trim();
            }
        }
        int a = s.indexOf('{');
        int b = s.lastIndexOf('}');
        if (a < 0 || b <= a) {
            return null;
        }
        return s.substring(a, b + 1);
    }
}