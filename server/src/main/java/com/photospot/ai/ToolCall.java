package com.photospot.ai;

/** 模型发起的一次工具调用请求：id 用于回填 tool 消息，argumentsJson 是入参 JSON 字符串 */
public class ToolCall {

    /** 模型生成的调用 id，回传 tool 结果时要带上 */
    private String id;
    /** 工具名，必须和 AgentTool.name() 一致 */
    private String name;
    /** 入参 JSON 字符串（模型偶尔给空串，按 {} 处理） */
    private String argumentsJson;

    public ToolCall() {
    }

    public ToolCall(String id, String name, String argumentsJson) {
        this.id = id;
        this.name = name;
        this.argumentsJson = argumentsJson;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArgumentsJson() { return argumentsJson; }
    public void setArgumentsJson(String argumentsJson) { this.argumentsJson = argumentsJson; }
}