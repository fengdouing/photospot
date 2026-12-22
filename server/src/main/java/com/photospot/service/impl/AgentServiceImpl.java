package com.photospot.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.photospot.ai.AgentTool;
import com.photospot.ai.AiProperties;
import com.photospot.ai.ChatMessage;
import com.photospot.ai.IntentParser;
import com.photospot.ai.LlmClient;
import com.photospot.ai.LlmReply;
import com.photospot.ai.PromptTemplate;
import com.photospot.ai.RulePlanner;
import com.photospot.ai.ToolCall;
import com.photospot.ai.ToolRegistry;
import com.photospot.ai.agent.tool.WeatherTool;
import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.entity.AiMessage;
import com.photospot.entity.AiPlan;
import com.photospot.entity.AiSession;
import com.photospot.entity.AiToolCall;
import com.photospot.entity.Spot;
import com.photospot.mapper.AiMessageMapper;
import com.photospot.mapper.AiPlanMapper;
import com.photospot.mapper.AiSessionMapper;
import com.photospot.mapper.AiToolCallMapper;
import com.photospot.mapper.PhotoMapper;
import com.photospot.mapper.SpotMapper;
import com.photospot.service.AgentCache;
import com.photospot.service.AgentService;
import com.photospot.service.RateLimiter;
import com.photospot.vo.AgentStepVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.PhotoRefVO;
import com.photospot.vo.PlanStopVO;
import com.photospot.vo.PlanVO;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/**
 * 机位规划 Agent 的核心编排（手写主循环，不用框架）：
 *   限流 → 缓存 → 建会话 → [无 Key 走规则模式] → 多轮「LLM ↔ 工具」→ 事实校验（失败重答 1 次）
 *   → 用数据库字段补齐展示信息 → 落 ai_plan → 返回。
 * 任何一轮失败（超时、上游报错、事实校验不过）都会降级到 RulePlanner，保证接口不空白。
 */
@Service
public class AgentServiceImpl implements AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentServiceImpl.class);

    private static final String SCENE_PLAN = "plan";

    private final AiProperties props;
    private final LlmClient llmClient;
    private final ToolRegistry toolRegistry;
    private final RulePlanner rulePlanner;
    private final IntentParser intentParser;
    private final AgentCache cache;
    private final RateLimiter rateLimiter;
    private final AiSessionMapper sessionMapper;
    private final AiMessageMapper messageMapper;
    private final AiToolCallMapper toolCallMapper;
    private final AiPlanMapper planMapper;
    private final SpotMapper spotMapper;
    private final PhotoMapper photoMapper;
    private final WeatherTool weatherTool;
    private final ObjectMapper objectMapper;

    /** SSE 用：流式请求丢到独立线程跑，不占 Tomcat 请求线程 */
    private final ExecutorService streamPool = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "agent-sse");
        t.setDaemon(true);
        return t;
    });

    /** 单个工具的超时控制：提交到线程池后 Future.get(timeout) */
    private final ExecutorService toolPool = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "agent-tool");
        t.setDaemon(true);
        return t;
    });

    public AgentServiceImpl(AiProperties props, LlmClient llmClient, ToolRegistry toolRegistry,
                            RulePlanner rulePlanner, IntentParser intentParser, AgentCache cache,
                            RateLimiter rateLimiter, AiSessionMapper sessionMapper, AiMessageMapper messageMapper,
                            AiToolCallMapper toolCallMapper, AiPlanMapper planMapper, SpotMapper spotMapper,
                            PhotoMapper photoMapper, WeatherTool weatherTool, ObjectMapper objectMapper) {
        this.props = props;
        this.llmClient = llmClient;
        this.toolRegistry = toolRegistry;
        this.rulePlanner = rulePlanner;
        this.intentParser = intentParser;
        this.cache = cache;
        this.rateLimiter = rateLimiter;
        this.sessionMapper = sessionMapper;
        this.messageMapper = messageMapper;
        this.toolCallMapper = toolCallMapper;
        this.planMapper = planMapper;
        this.spotMapper = spotMapper;
        this.photoMapper = photoMapper;
        this.weatherTool = weatherTool;
        this.objectMapper = objectMapper;
    }

    @PreDestroy
    public void shutdown() {
        streamPool.shutdownNow();
        toolPool.shutdownNow();
    }

    // ==================== 对外入口 ====================

    @Override
    public PlanVO plan(Long userId, String query, String city) {
        return plan(userId, query, city, null);
    }

    @Override
    public PlanVO plan(Long userId, String query, String city, Consumer<AgentStepVO> onStep) {
        long startMs = System.currentTimeMillis();
        String q = query == null ? "" : query.trim();
        if (q.length() < 2 || q.length() > 200) {
            throw new BizException(ErrorCode.BAD_REQUEST, "需求描述需要 2~200 字");
        }
        if (!props.isEnabled()) {
            throw new BizException(ErrorCode.AI_DISABLED);
        }
        // 1) 限流：每用户每天 N 次（默认 20）
        if (!rateLimiter.tryAcquire(userId, props.getDailyLimit())) {
            throw new BizException(ErrorCode.AI_RATE_LIMIT);
        }

        // 2) 意图识别（关键词规则；配置了 intent-model 时再补一次小模型）
        IntentParser.PlanIntent intent = intentParser.parse(q, city);
        String cityName = intent.city();

        // 3) 24 小时缓存：同城同题材直接复用，不再花 LLM 的钱
        String cacheKey = AgentCache.key(cityName, q);
        PlanVO cached = cache.get(cacheKey);
        if (cached != null) {
            emit(onStep, new AgentStepVO(1, "cache", "ok", "命中 24 小时缓存，直接复用上次的规划"));
            Long sessionId = createSession(userId);
            PlanVO copy = objectMapper.convertValue(cached, PlanVO.class);
            copy.setCostMs((int) (System.currentTimeMillis() - startMs));
            savePlan(sessionId, userId, cityName, copy);
            updateSession(sessionId, 2);
            return copy;
        }

        Long sessionId = createSession(userId);
        saveUserMessage(sessionId, q);

        PlanVO plan;
        boolean fallback;
        if (!llmClient.available()) {
            // 4) 没有 API Key：直接规则模式，保证没有 Key 也能演示全流程
            emit(onStep, new AgentStepVO(1, "intent", "ok", "未配置模型 Key，使用规则模式（按收藏数 + 题材匹配）"));
            plan = rulePlanner.plan(q, cityName, intent, onStep);
            fallback = true;
        } else {
            try {
                plan = llmPlan(sessionId, q, cityName, intent, startMs, onStep);
                fallback = false;
            } catch (Exception e) {
                log.warn("LLM 规划失败，降级为规则模式：{}", e.getMessage());
                emit(onStep, new AgentStepVO(0, "fallback", "fail", "AI 规划失败，已切换规则模式"));
                plan = rulePlanner.plan(q, cityName, intent, onStep);
                fallback = true;
            }
        }

        plan.setFallback(fallback);
        plan.setCostMs((int) (System.currentTimeMillis() - startMs));
        savePlan(sessionId, userId, cityName, plan);
        updateSession(sessionId, 2);

        // 5) 只有真的调了大模型才写缓存（规则模式本来就是免费的）
        if (!fallback) {
            cache.put(cacheKey, plan);
        }
        return plan;
    }

    @Override
    public SseEmitter planStream(Long userId, String query, String city) {
        SseEmitter emitter = new SseEmitter((long) props.getTotalTimeoutMs() + 8000L);
        streamPool.execute(() -> {
            try {
                PlanVO vo = plan(userId, query, city, step -> sendEvent(emitter, "step", step));
                sendEvent(emitter, "done", vo);
                emitter.complete();
            } catch (BizException e) {
                sendEvent(emitter, "error", errorBody(e.getCode(), e.getMessage()));
                emitter.complete();
            } catch (Exception e) {
                log.error("SSE 规划异常", e);
                sendEvent(emitter, "error", errorBody(ErrorCode.AI_PLAN_FAILED.getCode(),
                        ErrorCode.AI_PLAN_FAILED.getMessage()));
                emitter.complete();
            }
        });
        return emitter;
    }

    @Override
    public void accept(Long userId, Long planId) {
        AiPlan p = planId == null ? null : planMapper.selectById(planId);
        if (p == null || !userId.equals(p.getUserId())) {
            throw new BizException(ErrorCode.AI_PLAN_NOT_FOUND);
        }
        planMapper.markAccepted(planId, userId);
    }

    // ==================== Agent 主循环（LLM + 工具） ====================

    private PlanVO llmPlan(Long sessionId, String q, String city, IntentParser.PlanIntent intent,
                           long startMs, Consumer<AgentStepVO> onStep) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(ChatMessage.system(PromptTemplate.systemPrompt()));
        messages.add(ChatMessage.user(PromptTemplate.userPrompt(q, city)));

        String toolsJson = toolRegistry.toolsJson();
        int step = 0;
        int repairUsed = 0;

        while (step < props.getMaxSteps()) {
            if (System.currentTimeMillis() - startMs > props.getTotalTimeoutMs()) {
                throw new BizException(ErrorCode.AI_PLAN_FAILED, "规划超时（超过 " + props.getTotalTimeoutMs() + "ms）");
            }
            step++;
            int remain = (int) Math.max(2000, props.getTotalTimeoutMs() - (System.currentTimeMillis() - startMs));
            long t0 = System.currentTimeMillis();
            LlmReply reply = llmClient.chat(messages, toolsJson, Math.min(remain, 20000));
            int latency = (int) (System.currentTimeMillis() - t0);
            Long assistantMsgId = saveAssistantMessage(sessionId, reply, latency);

            if (reply.hasToolCalls()) {
                // 模型这一轮想调工具：逐个执行，把结果以 role=tool 塞回上下文，继续下一轮
                messages.add(ChatMessage.assistant(reply.getContent(), reply.getToolCalls()));
                for (ToolCall tc : reply.getToolCalls()) {
                    emit(onStep, new AgentStepVO(step, tc.getName(), "running", runningText(tc.getName())));
                    ToolOutcome outcome = runTool(assistantMsgId, tc);
                    emit(onStep, new AgentStepVO(step, tc.getName(), outcome.ok ? "ok" : "fail", outcome.text));
                    messages.add(ChatMessage.tool(tc.getId(), outcome.resultJson));
                }
                continue;
            }

            // 模型直接给了最终答案 → 解析 + 事实校验
            String content = reply.getContent();
            List<PlanStopVO> raw = parseStops(content);
            List<PlanStopVO> valid = validateAndFill(raw);

            if (!valid.isEmpty()) {
                emit(onStep, new AgentStepVO(step, "fact_check", "ok",
                        "事实校验通过：" + valid.size() + " 个机位都能在库里查到"));
                return buildPlan(content, valid, city, intent, onStep);
            }

            // 事实校验没过：只给 1 次重答机会，还不行就抛出去降级
            if (repairUsed >= 1) {
                throw new BizException(ErrorCode.AI_PLAN_FAILED, "模型给出的机位在库里都不存在");
            }
            repairUsed++;
            emit(onStep, new AgentStepVO(step, "fact_check", "fail", "模型给出的机位不存在，让它重答一次"));
            messages.add(ChatMessage.assistant(content, null));
            messages.add(ChatMessage.user(PromptTemplate.repairPrompt(badIds(raw))));
        }
        throw new BizException(ErrorCode.AI_PLAN_FAILED, "超过最大步数 " + props.getMaxSteps() + " 仍未得到有效规划");
    }

    // ==================== 工具执行（带单步超时 + 落库） ====================

    private static final class ToolOutcome {
        final boolean ok;
        final String resultJson;
        final String text;

        ToolOutcome(boolean ok, String resultJson, String text) {
            this.ok = ok;
            this.resultJson = resultJson;
            this.text = text;
        }
    }

    private ToolOutcome runTool(Long messageId, ToolCall tc) {
        long t0 = System.currentTimeMillis();
        String argsJson = (tc.getArgumentsJson() == null || tc.getArgumentsJson().isBlank())
                ? "{}" : tc.getArgumentsJson();
        AgentTool tool = toolRegistry.get(tc.getName());

        if (tool == null) {
            String err = "未知工具：" + tc.getName();
            recordToolCall(messageId, tc.getName(), argsJson, null, 0, err, 0);
            return new ToolOutcome(false, "{\"error\":\"unknown tool\"}", err);
        }

        String resultJson;
        boolean ok = true;
        String error = null;
        try {
            Future<String> future = toolPool.submit(() -> tool.execute(argsJson));
            resultJson = future.get(Math.max(1000, props.getToolTimeoutMs()), TimeUnit.MILLISECONDS);
            if (resultJson == null) {
                resultJson = "null";
            }
        } catch (TimeoutException te) {
            ok = false;
            error = "工具执行超时（>" + props.getToolTimeoutMs() + "ms）";
            resultJson = "{\"error\":\"timeout\"}";
        } catch (Exception e) {
            ok = false;
            error = brief(e.getMessage());
            resultJson = "{\"error\":\"tool failed\"}";
        }

        int costMs = (int) (System.currentTimeMillis() - t0);
        recordToolCall(messageId, tc.getName(), argsJson, resultJson, ok ? 1 : 0, error, costMs);
        return new ToolOutcome(ok, resultJson, summarizeTool(tc.getName(), resultJson, ok));
    }

    private void recordToolCall(Long messageId, String toolName, String argsJson, String resultJson,
                                int status, String error, int costMs) {
        try {
            AiToolCall rec = new AiToolCall();
            rec.setMessageId(messageId);
            rec.setToolName(toolName);
            rec.setArgsJson(validJson(argsJson));
            rec.setResultJson(resultJson);
            rec.setStatus(status);
            rec.setError(error == null ? null : brief(error));
            rec.setCostMs(costMs);
            toolCallMapper.insert(rec);
        } catch (Exception e) {
            log.warn("写 ai_tool_call 失败：{}", e.getMessage());
        }
    }

    /** args_json 是 JSON 列，必须是合法 JSON；坏的包一层，不能因为脏入参把记录写失败 */
    private String validJson(String s) {
        try {
            objectMapper.readTree(s);
            return s;
        } catch (Exception e) {
            ObjectNode n = objectMapper.createObjectNode();
            n.put("raw", s);
            return n.toString();
        }
    }

    /** 给前端步骤时间线用的一句中文 */
    private static String runningText(String toolName) {
        return switch (toolName) {
            case "search_spots" -> "正在检索机位…";
            case "get_spot_detail" -> "正在查看机位详情…";
            case "get_weather" -> "正在查询天气…";
            case "rank_photos" -> "正在挑选参考作品…";
            default -> "正在调用 " + toolName + " …";
        };
    }

    private String summarizeTool(String name, String resultJson, boolean ok) {
        if (!ok) {
            return name + " 调用失败";
        }
        try {
            JsonNode n = objectMapper.readTree(resultJson);
            if (n.isArray()) {
                return name + " 返回 " + n.size() + " 条结果";
            }
            if ("get_weather".equals(name)) {
                return n.path("available").asBoolean(false)
                        ? "天气：" + n.path("text").asText("")
                        : "天气暂不可用";
            }
            if (n.has("name")) {
                return "机位详情：" + n.path("name").asText("");
            }
            return name + " 调用完成";
        } catch (Exception e) {
            return name + " 调用完成";
        }
    }

    // ==================== 事实校验 / 字段补齐 ====================

    /** 事实校验：spotId 必须在 spot 表里且 status=1；展示字段一律以数据库为准 */
    private List<PlanStopVO> validateAndFill(List<PlanStopVO> raw) {
        List<PlanStopVO> ok = new ArrayList<>();
        for (PlanStopVO s : raw) {
            if (s == null || s.getSpotId() == null) {
                continue;
            }
            Spot spot = spotMapper.selectById(s.getSpotId());
            if (spot == null || spot.getStatus() == null || spot.getStatus() != 1 || spot.getDeletedAt() != null) {
                continue;
            }
            s.setSpotName(spot.getName());
            s.setBestTime(spot.getBestTime());
            s.setOrientation(spot.getOrientation());
            s.setDifficulty(spot.getDifficulty());
            if (s.getStayMinutes() == null || s.getStayMinutes() <= 0) {
                s.setStayMinutes(45);
            }
            if (s.getReason() == null || s.getReason().isBlank()) {
                s.setReason("题材「" + spot.getTheme() + "」，最佳时段：" + safe(spot.getBestTime()));
            }
            if (s.getParamsTip() == null || s.getParamsTip().isBlank()) {
                s.setParamsTip(defaultParamsTip(spot.getTheme()));
            }
            ok.add(s);
        }
        // 去重（模型可能把同一个机位说两遍）+ 重新编号
        LinkedHashMap<Long, PlanStopVO> uniq = new LinkedHashMap<>();
        for (PlanStopVO s : ok) {
            uniq.putIfAbsent(s.getSpotId(), s);
        }
        List<PlanStopVO> list = new ArrayList<>(uniq.values());
        list.sort(Comparator.comparingInt(s -> s.getOrder() == null ? Integer.MAX_VALUE : s.getOrder()));
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setOrder(i + 1);
        }
        return list;
    }

    private PlanVO buildPlan(String content, List<PlanStopVO> stops, String city,
                             IntentParser.PlanIntent intent, Consumer<AgentStepVO> onStep) {
        PlanVO vo = new PlanVO();
        vo.setStops(stops);
        vo.setSummary(parseSummary(content, stops, intent));
        vo.setWeather(weatherTool.query(city, LocalDate.now().toString()));
        fillArriveTimes(stops, intent);
        for (PlanStopVO s : stops) {
            s.setRefPhotos(refPhotos(s.getSpotId(), 2));
        }
        emit(onStep, new AgentStepVO(0, "plan", "ok", "已生成 " + stops.size() + " 个机位的路线"));
        return vo;
    }

    /** 模型没给到达时间时，按意图里的开始时间 + 停留 + 转场推算 */
    private void fillArriveTimes(List<PlanStopVO> stops, IntentParser.PlanIntent intent) {
        int cursor = -1;
        for (PlanStopVO s : stops) {
            int stay = s.getStayMinutes() == null ? 45 : s.getStayMinutes();
            if (s.getArriveAt() != null && !s.getArriveAt().isBlank()) {
                Integer m = parseHHmm(s.getArriveAt());
                cursor = m == null ? cursor : m + stay + 15;
                continue;
            }
            if (cursor < 0) {
                cursor = intent.startHour() * 60;
            }
            s.setArriveAt(fmt(cursor));
            cursor += stay + 15;
        }
    }

    private String parseSummary(String content, List<PlanStopVO> stops, IntentParser.PlanIntent intent) {
        String json = extractJson(content);
        if (json != null) {
            try {
                JsonNode n = objectMapper.readTree(json);
                String sum = n.path("summary").asText("");
                if (!sum.isBlank()) {
                    return sum.trim();
                }
            } catch (Exception ignored) {
                // 解析不了就用兜底文案
            }
        }
        int total = 0;
        for (PlanStopVO s : stops) {
            total += s.getStayMinutes() == null ? 45 : s.getStayMinutes();
        }
        return String.format("%s，%d 个机位，共约 %d 分钟", intent.dayLabel(), stops.size(), total);
    }

    /** 解析模型输出里的 stops（容忍 markdown 代码块 / 前后废话） */
    private List<PlanStopVO> parseStops(String content) {
        List<PlanStopVO> list = new ArrayList<>();
        String json = extractJson(content);
        if (json == null) {
            return list;
        }
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode arr = root.isArray() ? root : root.path("stops");
            if (!arr.isArray()) {
                return list;
            }
            for (JsonNode n : arr) {
                PlanStopVO s = new PlanStopVO();
                s.setOrder(n.path("order").isNumber() ? n.path("order").asInt() : null);
                JsonNode idNode = n.path("spotId");
                if (idNode.isNumber()) {
                    s.setSpotId(idNode.asLong());
                } else if (idNode.isTextual() && !idNode.asText().isBlank()) {
                    try {
                        s.setSpotId(Long.parseLong(idNode.asText().trim()));
                    } catch (NumberFormatException ignored) {
                        // 非数字的 spotId 直接当非法值，交给事实校验丢弃
                    }
                }
                s.setArriveAt(textOrNull(n, "arriveAt"));
                s.setStayMinutes(n.path("stayMinutes").isNumber() ? n.path("stayMinutes").asInt() : null);
                s.setReason(textOrNull(n, "reason"));
                s.setParamsTip(textOrNull(n, "paramsTip"));
                list.add(s);
            }
        } catch (Exception e) {
            log.warn("解析模型输出的 stops 失败：{}", e.getMessage());
        }
        return list;
    }

    private static String badIds(List<PlanStopVO> raw) {
        StringBuilder sb = new StringBuilder();
        for (PlanStopVO s : raw) {
            if (s.getSpotId() != null) {
                if (sb.length() > 0) {
                    sb.append("、");
                }
                sb.append(s.getSpotId());
            }
        }
        return sb.length() == 0 ? "（空）" : sb.toString();
    }

    private static String extractJson(String content) {
        if (content == null) {
            return null;
        }
        String s = content.trim();
        int fence = s.indexOf("```");
        if (fence >= 0) {
            int nl = s.indexOf('\n', fence);
            int end = nl < 0 ? -1 : s.indexOf("```", nl);
            if (nl > 0 && end > nl) {
                s = s.substring(nl + 1, end).trim();
            }
        }
        int objStart = s.indexOf('{');
        int arrStart = s.indexOf('[');
        int start;
        if (objStart < 0) {
            start = arrStart;
        } else if (arrStart < 0) {
            start = objStart;
        } else {
            start = Math.min(objStart, arrStart);
        }
        if (start < 0) {
            return null;
        }
        char close = s.charAt(start) == '{' ? '}' : ']';
        int end = s.lastIndexOf(close);
        if (end <= start) {
            return null;
        }
        return s.substring(start, end + 1);
    }

    private static String textOrNull(JsonNode n, String field) {
        JsonNode v = n.path(field);
        if (v.isMissingNode() || v.isNull()) {
            return null;
        }
        String t = v.asText("").trim();
        return t.isEmpty() ? null : t;
    }

    private static String defaultParamsTip(String theme) {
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

    private List<PhotoRefVO> refPhotos(Long spotId, int limit) {
        List<PhotoRefVO> refs = new ArrayList<>();
        try {
            List<PhotoCardVO> list = new ArrayList<>(photoMapper.selectBySpot(spotId, 20));
            list.sort(Comparator.comparingInt((PhotoCardVO c) -> c.getLikeCount() == null ? 0 : c.getLikeCount()).reversed());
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
        } catch (Exception e) {
            log.warn("取参考作品失败：{}", e.getMessage());
        }
        return refs;
    }

    private static String toUrl(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return (key.startsWith("http") || key.startsWith("/")) ? key : "/" + key;
    }

    // ==================== 落库 & 小工具 ====================

    private Long createSession(Long userId) {
        AiSession s = new AiSession();
        s.setUserId(userId);
        s.setScene(SCENE_PLAN);
        s.setStatus(1);
        sessionMapper.insert(s);
        return s.getId();
    }

    private void updateSession(Long sessionId, int status) {
        try {
            AiSession s = new AiSession();
            s.setId(sessionId);
            s.setStatus(status);
            sessionMapper.updateById(s);
        } catch (Exception e) {
            log.warn("更新 ai_session 状态失败：{}", e.getMessage());
        }
    }

    private void saveUserMessage(Long sessionId, String query) {
        AiMessage m = new AiMessage();
        m.setSessionId(sessionId);
        m.setMsgRole("user");
        m.setContent(query);
        messageMapper.insert(m);
    }

    private Long saveAssistantMessage(Long sessionId, LlmReply reply, int latencyMs) {
        AiMessage m = new AiMessage();
        m.setSessionId(sessionId);
        m.setMsgRole("assistant");
        m.setContent(reply.getContent() != null ? reply.getContent() : "（本轮为工具调用）");
        m.setTokensIn(reply.getTokensIn());
        m.setTokensOut(reply.getTokensOut());
        m.setLatencyMs(latencyMs);
        messageMapper.insert(m);
        return m.getId();
    }

    private void savePlan(Long sessionId, Long userId, String city, PlanVO plan) {
        AiPlan p = new AiPlan();
        p.setSessionId(sessionId);
        p.setUserId(userId);
        p.setCity(city);
        p.setAccepted(0);
        try {
            p.setPlanJson(objectMapper.writeValueAsString(plan));
        } catch (Exception e) {
            p.setPlanJson("{}");
        }
        planMapper.insert(p);

        // 回填 planId 后再存一次，保证 plan_json 与返回体一致
        plan.setPlanId(p.getId());
        try {
            AiPlan upd = new AiPlan();
            upd.setId(p.getId());
            upd.setPlanJson(objectMapper.writeValueAsString(plan));
            planMapper.updateById(upd);
        } catch (Exception e) {
            log.warn("回填 ai_plan.plan_json 失败：{}", e.getMessage());
        }
    }

    private void sendEvent(SseEmitter emitter, String event, Object data) {
        try {
            emitter.send(SseEmitter.event().name(event).data(objectMapper.writeValueAsString(data)));
        } catch (Exception e) {
            log.debug("SSE 发送失败（客户端可能已断开）：{}", e.getMessage());
        }
    }

    private static Map<String, Object> errorBody(int code, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", code);
        m.put("message", message == null ? ErrorCode.AI_PLAN_FAILED.getMessage() : message);
        return m;
    }

    private static void emit(Consumer<AgentStepVO> onStep, AgentStepVO step) {
        if (onStep != null) {
            onStep.accept(step);
        }
    }

    private static String brief(String s) {
        if (s == null) {
            return "unknown";
        }
        return s.length() > 200 ? s.substring(0, 200) : s;
    }

    private static String safe(String s) {
        return s == null || s.isBlank() ? "未标注" : s;
    }

    private static Integer parseHHmm(String s) {
        try {
            String[] parts = s.trim().split(":");
            if (parts.length < 2) {
                return null;
            }
            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            return h * 60 + m;
        } catch (Exception e) {
            return null;
        }
    }

    private static String fmt(int minutes) {
        int m = ((minutes % 1440) + 1440) % 1440;
        return String.format("%02d:%02d", m / 60, m % 60);
    }
}