package com.photospot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/** AI 工具调用记录 ai_tool_call：每次工具调用的入参、出参、耗时、成败 */
@TableName("ai_tool_call")
public class AiToolCall {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属 assistant 消息 ai_message.id */
    private Long messageId;
    /** 工具名，如 search_spots */
    private String toolName;
    /** 工具入参（JSON 文本） */
    private String argsJson;
    /** 工具返回（JSON 文本） */
    private String resultJson;
    /** 1 成功 0 失败 */
    private Integer status;
    /** 失败原因 */
    private String error;
    /** 本次工具耗时（毫秒） */
    private Integer costMs;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMessageId() { return messageId; }
    public void setMessageId(Long messageId) { this.messageId = messageId; }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public String getArgsJson() { return argsJson; }
    public void setArgsJson(String argsJson) { this.argsJson = argsJson; }

    public String getResultJson() { return resultJson; }
    public void setResultJson(String resultJson) { this.resultJson = resultJson; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public Integer getCostMs() { return costMs; }
    public void setCostMs(Integer costMs) { this.costMs = costMs; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}