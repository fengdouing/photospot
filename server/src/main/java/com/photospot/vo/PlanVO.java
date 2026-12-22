package com.photospot.vo;

import java.util.ArrayList;
import java.util.List;

/** 机位规划结果（POST /api/v1/agent/plan 与 SSE done 事件的 data） */
public class PlanVO {

    /** 本次规划落库 ai_plan.id（Long 会被序列化成字符串，防前端精度丢失） */
    private Long planId;
    /** 一句话总结，如「周六 15:00-17:30，3 个机位，总步行约 2.1km」 */
    private String summary;
    /** 天气信息，拿不到时 available=false */
    private WeatherVO weather;
    /** 按先后顺序排好的机位 */
    private List<PlanStopVO> stops = new ArrayList<>();
    /** true = 没走大模型，是规则模式（降级）算出来的 */
    private boolean fallback;
    /** 本次规划总耗时（毫秒） */
    private int costMs;

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public WeatherVO getWeather() { return weather; }
    public void setWeather(WeatherVO weather) { this.weather = weather; }

    public List<PlanStopVO> getStops() { return stops; }
    public void setStops(List<PlanStopVO> stops) { this.stops = stops; }

    public boolean isFallback() { return fallback; }
    public void setFallback(boolean fallback) { this.fallback = fallback; }

    public int getCostMs() { return costMs; }
    public void setCostMs(int costMs) { this.costMs = costMs; }
}