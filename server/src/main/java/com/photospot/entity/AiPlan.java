package com.photospot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/** AI 生成的机位规划 ai_plan：plan_json 里存完整的 PlanVO */
@TableName("ai_plan")
public class AiPlan {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属会话 ai_session.id */
    private Long sessionId;
    /** 用户 user.id */
    private Long userId;
    /** 本次规划的城市 */
    private String city;
    /** 完整 PlanVO 的 JSON */
    private String planJson;
    /** 0 未采纳 1 已采纳 */
    private Integer accepted;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPlanJson() { return planJson; }
    public void setPlanJson(String planJson) { this.planJson = planJson; }

    public Integer getAccepted() { return accepted; }
    public void setAccepted(Integer accepted) { this.accepted = accepted; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}