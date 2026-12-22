package com.photospot.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 工具注册表：Spring 启动时把所有 AgentTool 实现（@Component）收集起来，
 * 既能按名字找到并执行，也能导出一份 OpenAI function calling 需要的 tools JSON。
 */
@Component
public class ToolRegistry {

    private final Map<String, AgentTool> tools = new LinkedHashMap<>();
    private final ObjectMapper objectMapper;

    public ToolRegistry(List<AgentTool> toolList, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        for (AgentTool t : toolList) {
            tools.put(t.name(), t);
        }
    }

    /** 按名字取工具，找不到返回 null */
    public AgentTool get(String name) {
        return tools.get(name);
    }

    public List<AgentTool> all() {
        return new ArrayList<>(tools.values());
    }

    public int size() {
        return tools.size();
    }

    /** 导出给 LLM 的 tools 数组（OpenAI function calling 格式） */
    public String toolsJson() {
        ArrayNode arr = objectMapper.createArrayNode();
        for (AgentTool t : tools.values()) {
            ObjectNode fn = arr.addObject().put("type", "function").putObject("function");
            fn.put("name", t.name());
            fn.put("description", t.description());
            try {
                fn.set("parameters", objectMapper.readTree(t.paramsSchema()));
            } catch (Exception e) {
                // schema 写坏了也不能让整个 Agent 挂掉，退化成"无参数对象"
                fn.set("parameters", objectMapper.createObjectNode().put("type", "object"));
            }
        }
        return arr.toString();
    }
}