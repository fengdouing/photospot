package com.photospot.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 「机位规划 Agent」的配置（对应 application.yml 的 photospot.ai 段）。
 * 所有项都有默认值：不配 AI_API_KEY 时 apiKey 为空，系统自动走规则模式，保证没有 Key 也能演示。
 */
@Component
@ConfigurationProperties(prefix = "photospot.ai")
public class AiProperties {

    /** 总开关：false 时规划接口直接报「功能已关闭」 */
    private boolean enabled = true;

    /** OpenAI 兼容网关地址（DeepSeek 为 https://api.deepseek.com） */
    private String baseUrl = "https://api.deepseek.com";

    /** 模型 API Key；为空 → 走 RulePlanner 规则模式 */
    private String apiKey = "";

    /** 对话模型名 */
    private String model = "deepseek-chat";

    /** 意图识别用的便宜小模型；留空 = 用关键词规则识别（零 token 成本） */
    private String intentModel = "";

    /** 一次规划最多几轮 LLM 往返（防死循环） */
    private int maxSteps = 6;

    /** 单个工具的执行超时（毫秒） */
    private int toolTimeoutMs = 8000;

    /** 整次规划的总超时（毫秒），超时自动降级规则模式 */
    private int totalTimeoutMs = 30000;

    /** 每个用户每天的规划次数上限 */
    private int dailyLimit = 20;

    /** 同城同题材结果缓存时长（分钟），默认 24 小时 */
    private int cacheTtlMinutes = 1440;

    /** 和风天气 Key；为空 → 天气工具直接返回 available=false */
    private String weatherKey = "";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getIntentModel() { return intentModel; }
    public void setIntentModel(String intentModel) { this.intentModel = intentModel; }

    public int getMaxSteps() { return maxSteps; }
    public void setMaxSteps(int maxSteps) { this.maxSteps = maxSteps; }

    public int getToolTimeoutMs() { return toolTimeoutMs; }
    public void setToolTimeoutMs(int toolTimeoutMs) { this.toolTimeoutMs = toolTimeoutMs; }

    public int getTotalTimeoutMs() { return totalTimeoutMs; }
    public void setTotalTimeoutMs(int totalTimeoutMs) { this.totalTimeoutMs = totalTimeoutMs; }

    public int getDailyLimit() { return dailyLimit; }
    public void setDailyLimit(int dailyLimit) { this.dailyLimit = dailyLimit; }

    public int getCacheTtlMinutes() { return cacheTtlMinutes; }
    public void setCacheTtlMinutes(int cacheTtlMinutes) { this.cacheTtlMinutes = cacheTtlMinutes; }

    public String getWeatherKey() { return weatherKey; }
    public void setWeatherKey(String weatherKey) { this.weatherKey = weatherKey; }
}