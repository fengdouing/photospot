package com.photospot.service;

import com.photospot.vo.AgentStepVO;
import com.photospot.vo.PlanVO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.function.Consumer;

/** 机位规划 Agent：同步规划 / SSE 流式规划 / 采纳规划 */
public interface AgentService {

    /** 同步规划：返回完整 PlanVO */
    PlanVO plan(Long userId, String query, String city);

    /** 同步规划，并把每一步的进度回调给调用方（SSE 用） */
    PlanVO plan(Long userId, String query, String city, Consumer<AgentStepVO> onStep);

    /** SSE 流式规划：先推 step 事件，最后推 done / error */
    SseEmitter planStream(Long userId, String query, String city);

    /** 采纳某次规划（ai_plan.accepted = 1） */
    void accept(Long userId, Long planId);
}