package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.mapper.AiPlanMapper;
import com.photospot.mapper.AiSessionMapper;
import com.photospot.mapper.PhotoMapper;
import com.photospot.mapper.SpotMapper;
import com.photospot.mapper.UserMapper;
import com.photospot.security.AdminRequired;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** 管理接口：目前只有总览统计，整类都要求 @AuthRequired + @AdminRequired */
@RestController
@RequestMapping("/api/v1/admin")
@AuthRequired
@AdminRequired
public class AdminController {

    private final UserMapper userMapper;
    private final PhotoMapper photoMapper;
    private final SpotMapper spotMapper;
    private final AiSessionMapper aiSessionMapper;
    private final AiPlanMapper aiPlanMapper;

    public AdminController(UserMapper userMapper, PhotoMapper photoMapper, SpotMapper spotMapper,
                           AiSessionMapper aiSessionMapper, AiPlanMapper aiPlanMapper) {
        this.userMapper = userMapper;
        this.photoMapper = photoMapper;
        this.spotMapper = spotMapper;
        this.aiSessionMapper = aiSessionMapper;
        this.aiPlanMapper = aiPlanMapper;
    }

    /** 总览：各表数量 + 当前管理员 id（用来验证管理员权限是否生效） */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("users", toInt(userMapper.selectCount(null)));
        m.put("photos", toInt(photoMapper.selectCount(null)));
        m.put("spots", toInt(spotMapper.selectCount(null)));
        m.put("aiSessions", toInt(aiSessionMapper.selectCount(null)));
        m.put("aiPlans", toInt(aiPlanMapper.selectCount(null)));
        m.put("adminId", UserContext.get());
        return Result.ok(m);
    }

    private static int toInt(Long v) {
        return v == null ? 0 : (int) (long) v;
    }
}