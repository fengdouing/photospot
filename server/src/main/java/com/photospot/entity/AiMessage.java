package com.photospot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/** AI 消息流水 ai_message：用户提问、模型回答各存一条，用于回放和算成本 */
@TableName("ai_message")
public class AiMessage {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属会话 ai_session.id */
    private Long sessionId;
    /** 角色：user / assistant / tool（字段名避开 MySQL 保留字 role） */
    private String msgRole;
    /** 消息内容 */
    private String content;
    /** 输入 token 数 */
    private Integer tokensIn;
    /** 输出 token 数 */
    private Integer tokensOut;
    /** 本次 LLM 调用耗时（毫秒） */
    private Integer latencyMs;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getMsgRole() { return msgRole; }
    public void setMsgRole(String msgRole) { this.msgRole = msgRole; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getTokensIn() { return tokensIn; }
    public void setTokensIn(Integer tokensIn) { this.tokensIn = tokensIn; }

    public Integer getTokensOut() { return tokensOut; }
    public void setTokensOut(Integer tokensOut) { this.tokensOut = tokensOut; }

    public Integer getLatencyMs() { return latencyMs; }
    public void setLatencyMs(Integer latencyMs) { this.latencyMs = latencyMs; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}