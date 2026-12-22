package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.dto.PlanReq;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import com.photospot.service.AgentService;
import com.photospot.vo.PlanVO;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** 机位规划 Agent 接口：同步规划 / SSE 流式规划 / 采纳规划 */
@RestController
@RequestMapping("/api/v1/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    /** 同步规划：一次返回完整 PlanVO */
    @AuthRequired
    @PostMapping("/plan")
    public Result<PlanVO> plan(@Valid @RequestBody PlanReq req) {
        return Result.ok(agentService.plan(UserContext.require(), req.getQuery(), req.getCity()));
    }

    /** SSE 流式规划：先一条条推 step，最后推 done（完整 PlanVO） */
    @AuthRequired
    @GetMapping(value = "/plan/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter planStream(@RequestParam("q") String q,
                                 @RequestParam(value = "city", required = false) String city) {
        return agentService.planStream(UserContext.require(), q, city);
    }

    /** 采纳某次规划：ai_plan.accepted = 1 */
    @AuthRequired
    @PostMapping("/plan/{id}/accept")
    public Result<Void> accept(@PathVariable Long id) {
        agentService.accept(UserContext.require(), id);
        return Result.ok();
    }
}