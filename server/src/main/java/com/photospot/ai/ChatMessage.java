package com.photospot.ai;

import java.util.List;

/** 一条对话消息：支持 system / user / assistant(可带 toolCalls) / tool(带 toolCallId) 四种角色 */
public class ChatMessage {

    private String role;
    private String content;
    /** role=tool 时对应哪次工具调用 */
    private String toolCallId;
    /** role=assistant 时，模型这轮要求调用的工具 */
    private List<ToolCall> toolCalls;

    public static ChatMessage system(String content) {
        ChatMessage m = new ChatMessage();
        m.role = "system";
        m.content = content;
        return m;
    }

    public static ChatMessage user(String content) {
        ChatMessage m = new ChatMessage();
        m.role = "user";
        m.content = content;
        return m;
    }

    public static ChatMessage assistant(String content, List<ToolCall> toolCalls) {
        ChatMessage m = new ChatMessage();
        m.role = "assistant";
        m.content = content;
        m.toolCalls = toolCalls;
        return m;
    }

    public static ChatMessage tool(String toolCallId, String content) {
        ChatMessage m = new ChatMessage();
        m.role = "tool";
        m.toolCallId = toolCallId;
        m.content = content;
        return m;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getToolCallId() { return toolCallId; }
    public void setToolCallId(String toolCallId) { this.toolCallId = toolCallId; }

    public List<ToolCall> getToolCalls() { return toolCalls; }
    public void setToolCalls(List<ToolCall> toolCalls) { this.toolCalls = toolCalls; }
}