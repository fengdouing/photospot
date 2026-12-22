package com.photospot.ai;

import java.util.List;

/**
 * 大模型客户端抽象：Agent 主循环只依赖这个接口，
 * 以后想换 DeepSeek / 通义 / 本地模型，只要换掉实现类。
 */
public interface LlmClient {

    /** 是否配置了可用的 API Key（没有 Key 就走规则模式） */
    boolean available();

    /**
     * 调一次 chat/completions。
     *
     * @param messages  完整上下文（system / user / assistant / tool 都可能出现）
     * @param toolsJson 工具清单（OpenAI tools 数组），null 表示这一次不带工具
     * @param timeoutMs 本次调用超时（毫秒）
     */
    LlmReply chat(List<ChatMessage> messages, String toolsJson, int timeoutMs);

    /**
     * 用「便宜的小模型」做意图识别，返回模型给的 JSON 文本；
     * 没有配置 intent-model（或没有 Key）时返回 null，由调用方退回关键词规则。
     */
    String classifyIntent(String query);
}