package com.photospot.ai;

import java.util.ArrayList;
import java.util.List;

/** 一次 LLM 调用的返回：文本内容 + 工具调用请求 + token 用量 */
public class LlmReply {

    /** 助手文本（可能为 null，比如纯工具调用时） */
    private String content;
    /** 模型要求调用的工具（为空表示这一轮它直接给答案） */
    private List<ToolCall> toolCalls = new ArrayList<>();
    /** 输入 token 数（成本核算用） */
    private int tokensIn;
    /** 输出 token 数 */
    private int tokensOut;

    public boolean hasToolCalls() {
        return toolCalls != null && !toolCalls.isEmpty();
    }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public List<ToolCall> getToolCalls() { return toolCalls; }
    public void setToolCalls(List<ToolCall> toolCalls) { this.toolCalls = toolCalls; }

    public int getTokensIn() { return tokensIn; }
    public void setTokensIn(int tokensIn) { this.tokensIn = tokensIn; }

    public int getTokensOut() { return tokensOut; }
    public void setTokensOut(int tokensOut) { this.tokensOut = tokensOut; }
}