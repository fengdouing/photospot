package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.security.UserContext;
import com.photospot.service.PhotoService;
import com.photospot.vo.PhotoCardVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 信息流：latest（公开最新）/ following（关注的人） */
@RestController
@RequestMapping("/api/v1")
public class FeedController {

    private final PhotoService photoService;

    public FeedController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping("/feed")
    public Result<List<PhotoCardVO>> feed(@RequestParam(defaultValue = "latest") String tab,
                                          @RequestParam(defaultValue = "20") int limit,
                                          @RequestParam(required = false) String q) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        if (q != null && !q.isBlank()) {
            return Result.ok(photoService.search(q, safeLimit));
        }
        if ("following".equalsIgnoreCase(tab)) {
            return Result.ok(photoService.listFollowing(UserContext.require(), safeLimit));
        }
        return Result.ok(photoService.listLatest(safeLimit));
    }
}
