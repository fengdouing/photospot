package com.photospot.ai;

/**
 * Agent 可调用的工具：name / description / paramsSchema 给模型看，
 * execute 真正去查库或调外部接口。
 */
public interface AgentTool {

    /** 工具名（必须和 PromptTemplate、接口文档里写的一致） */
    String name();

    /** 给模型看的用途说明 */
    String description();

    /** 入参的 JSON Schema（字符串） */
    String paramsSchema();

    /** 执行工具：入参是模型给的 JSON 字符串，返回 JSON 字符串 */
    String execute(String argsJson) throws Exception;
}