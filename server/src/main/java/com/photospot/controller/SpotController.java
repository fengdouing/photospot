package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.dto.SpotCreateReq;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import com.photospot.service.SpotService;
import com.photospot.vo.SpotCardVO;
import com.photospot.vo.SpotDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 机位接口：列表 / 详情 / 新建 / 删除 */
@RestController
@RequestMapping("/api/v1/spots")
public class SpotController {

    private final SpotService spotService;

    public SpotController(SpotService spotService) {
        this.spotService = spotService;
    }

    @GetMapping
    public Result<List<SpotCardVO>> list(@RequestParam(required = false) String city,
                                         @RequestParam(required = false) String theme,
                                         @RequestParam(defaultValue = "200") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return Result.ok(spotService.list(city, theme, safeLimit));
    }

    @GetMapping("/{id}")
    public Result<SpotDetailVO> detail(@PathVariable Long id) {
        return Result.ok(spotService.detail(id));
    }

    @AuthRequired
    @PostMapping
    public Result<Long> create(@Valid @RequestBody SpotCreateReq req) {
        return Result.ok(spotService.create(UserContext.require(), req));
    }

    @AuthRequired
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        spotService.delete(UserContext.require(), id);
        return Result.ok();
    }
}
