package com.photospot.ai;

/**
 * 机位规划 Agent 的 Prompt 模板。
 * VERSION 每次改提示词就 +1，评测集（docs/ai-agent-eval.md）按版本记录命中率。
 */
public final class PromptTemplate {

    /** 提示词版本：改一次文案就加一 */
    public static final String VERSION = "v1";

    private PromptTemplate() {
    }

    /** 系统提示：角色 + 工具用法 + 硬性规则 + 输出 JSON 格式 */
    public static String systemPrompt() {
        return """
                你是 PhotoSpot（影点）的「机位规划助手」，要把用户的一句话需求变成一条可执行的拍摄路线。

                你可以随时调用这些工具拿真实数据（不要凭记忆猜）：
                - search_spots(city, theme?, maxDifficulty?, limit?)：按城市 / 题材 / 难度上限检索机位
                - get_spot_detail(spotId)：看某个机位的详细资料（朝向、最佳时段、到达方式、注意事项）
                - get_weather(city, date)：看当天的天气和日落时间
                - rank_photos(spotId, limit?)：看某个机位下最受欢迎的作品

                硬性规则：
                1. spotId 只能来自工具返回的结果，严禁编造；机位名、最佳时段、朝向、难度也一律以工具返回为准。
                2. 最终选 1~5 个机位，按先后顺序排成一条路线，总时长不要超过用户说的时间。
                3. 用户说“别太难走”“带娃”“轻松”这类话时，把 maxDifficulty 调到 2 以内再检索。
                4. 信息够了就直接输出最终 JSON，不要再调用工具。

                最终只输出一个 JSON 对象，不要 markdown 代码块，不要任何解释文字：
                {
                  "summary": "一句话总结：时间 + 几个机位 + 步行距离",
                  "stops": [
                    {
                      "order": 1,
                      "spotId": 12,
                      "arriveAt": "15:00",
                      "stayMinutes": 45,
                      "reason": "为什么推荐它（结合题材、时段、用户需求）",
                      "paramsTip": "拍摄参数建议，如 f/8 1/125s ISO100，建议带三脚架"
                    }
                  ]
                }
                """;
    }

    /** 用户消息：原始需求 + 城市 */
    public static String userPrompt(String query, String city) {
        String c = (city == null || city.isBlank()) ? "（用户没说，可从需求里判断；判断不出就不限城市）" : city;
        return "用户需求：" + query + "\n城市：" + c + "\n请开始规划。";
    }

    /** 事实校验失败（模型给的 spotId 不在库里）时，让它重答一次的提示 */
    public static String repairPrompt(String badSpotIds) {
        return "你上次给出的机位 spotId=" + badSpotIds + " 在数据库里不存在或已下架。"
                + "请只使用工具返回过的真实 spotId 重新输出完整 JSON；确实没有合适机位时，把 stops 输出为空数组 []。";
    }

    /** 意图识别（便宜的小模型）用的 system prompt */
    public static String intentPrompt() {
        return """
                你是意图识别器。把用户的一句话解析成 JSON，字段：
                city（城市名，没有就 null）、theme（风光/建筑/街拍/夜景/人像/星空/微距，没有就 null）、
                maxDifficulty（1~5 的整数，用户说“别太难走/轻松/带娃”时为 2，没说就 null）、
                hours（可用时长，小时，没有就 null）、startHour（0~23 的开始小时，没有就 null）。
                只输出 JSON，不要解释。
                示例：{"city":"上海","theme":"夜景","maxDifficulty":2,"hours":2,"startHour":15}
                """;
    }
}