package com.photospot.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/**
 * OpenAI 兼容协议的 LLM 客户端（DeepSeek / OpenAI / 各类中转都走 /v1/chat/completions）。
 * 只用 Spring 自带的 RestClient + Jackson，不引第三方 SDK。
 * 任何失败都抛 BizException(AI_UPSTREAM)，由 AgentServiceImpl 捕获后降级为规则模式。
 */
@Component
public class OpenAiCompatClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatClient.class);

    private final AiProperties props;
    private final ObjectMapper objectMapper;

    public OpenAiCompatClient(AiProperties props, ObjectMapper objectMapper) {
        this.props = props;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean available() {
        return props.isEnabled() && props.getApiKey() != null && !props.getApiKey().isBlank();
    }

    @Override
    public LlmReply chat(List<ChatMessage> messages, String toolsJson, int timeoutMs) {
        return chatWithModel(props.getModel(), messages, toolsJson, timeoutMs);
    }

    @Override
    public String classifyIntent(String query) {
        String intentModel = props.getIntentModel();
        if (intentModel == null || intentModel.isBlank() || !available()) {
            return null;
        }
        try {
            List<ChatMessage> messages = new ArrayList<>();
            messages.add(ChatMessage.system(PromptTemplate.intentPrompt()));
            messages.add(ChatMessage.user(query));
            LlmReply reply = chatWithModel(intentModel, messages, null, 6000);
            return reply.getContent();
        } catch (Exception e) {
            log.warn("小模型意图识别失败，退回关键词规则：{}", e.getMessage());
            return null;
        }
    }

    /** 真正发 HTTP 的地方 */
    private LlmReply chatWithModel(String model, List<ChatMessage> messages, String toolsJson, int timeoutMs) {
        if (!available()) {
            throw new BizException(ErrorCode.AI_UPSTREAM, "未配置 AI_API_KEY");
        }
        String url = chatUrl();
        String body = buildBody(model, messages, toolsJson);

        int readTimeout = Math.max(1000, timeoutMs);
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(readTimeout);

        long start = System.currentTimeMillis();
        String respBody;
        try {
            respBody = RestClient.builder()
                    .requestFactory(factory)
                    .build()
                    .post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + props.getApiKey().trim())
                    .body(body)
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            log.warn("LLM 调用失败 url={} err={}", url, e.getMessage());
            throw new BizException(ErrorCode.AI_UPSTREAM, "AI 服务调用失败：" + brief(e.getMessage()));
        }
        log.debug("LLM 调用完成 model={} cost={}ms", model, System.currentTimeMillis() - start);
        return parse(respBody);
    }

    /** base-url 末尾可能带 /v1 也可能不带，这里统一拼成 .../v1/chat/completions */
    private String chatUrl() {
        String base = props.getBaseUrl() == null ? "" : props.getBaseUrl().trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.endsWith("/v1")) {
            return base + "/chat/completions";
        }
        return base + "/v1/chat/completions";
    }

    private String buildBody(String model, List<ChatMessage> messages, String toolsJson) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", model);
        root.put("stream", false);
        root.put("temperature", 0.2);

        ArrayNode arr = root.putArray("messages");
        for (ChatMessage m : messages) {
            ObjectNode node = arr.addObject();
            node.put("role", m.getRole());
            if (m.getContent() != null) {
                node.put("content", m.getContent());
            }
            if (m.getToolCallId() != null) {
                node.put("tool_call_id", m.getToolCallId());
            }
            if (m.getToolCalls() != null && !m.getToolCalls().isEmpty()) {
                ArrayNode tcs = node.putArray("tool_calls");
                for (ToolCall tc : m.getToolCalls()) {
                    ObjectNode t = tcs.addObject();
                    t.put("id", tc.getId());
                    t.put("type", "function");
                    ObjectNode fn = t.putObject("function");
                    fn.put("name", tc.getName());
                    fn.put("arguments", tc.getArgumentsJson() == null ? "{}" : tc.getArgumentsJson());
                }
            }
        }
        if (toolsJson != null && !toolsJson.isBlank()) {
            try {
                root.set("tools", objectMapper.readTree(toolsJson));
                root.put("tool_choice", "auto");
            } catch (Exception e) {
                log.warn("toolsJson 解析失败，本次不携带工具：{}", e.getMessage());
            }
        }
        return root.toString();
    }

    /** 解析 OpenAI 兼容响应：choices[0].message + usage */
    private LlmReply parse(String respBody) {
        try {
            JsonNode root = objectMapper.readTree(respBody);
            JsonNode msg = root.path("choices").path(0).path("message");

            LlmReply reply = new LlmReply();
            reply.setContent(msg.path("content").isTextual() ? msg.path("content").asText() : null);

            JsonNode tcs = msg.path("tool_calls");
            if (tcs.isArray()) {
                List<ToolCall> list = new ArrayList<>();
                for (JsonNode tc : tcs) {
                    String id = tc.path("id").asText("");
                    String name = tc.path("function").path("name").asText("");
                    JsonNode args = tc.path("function").path("arguments");
                    String argsJson = args.isTextual() ? args.asText()
                            : (args.isMissingNode() || args.isNull() ? "{}" : args.toString());
                    if (!name.isEmpty()) {
                        list.add(new ToolCall(id, name, argsJson));
                    }
                }
                reply.setToolCalls(list);
            }

            JsonNode usage = root.path("usage");
            reply.setTokensIn(usage.path("prompt_tokens").asInt(0));
            reply.setTokensOut(usage.path("completion_tokens").asInt(0));

            if (reply.getContent() == null && !reply.hasToolCalls()) {
                throw new BizException(ErrorCode.AI_UPSTREAM, "AI 返回内容为空");
            }
            return reply;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.warn("解析 LLM 响应失败：{}", e.getMessage());
            throw new BizException(ErrorCode.AI_UPSTREAM, "AI 返回解析失败");
        }
    }

    private static String brief(String s) {
        if (s == null) {
            return "";
        }
        return s.length() > 200 ? s.substring(0, 200) : s;
    }
}