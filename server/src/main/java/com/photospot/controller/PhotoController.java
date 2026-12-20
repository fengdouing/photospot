package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.dto.CommentCreateReq;
import com.photospot.dto.PhotoCreateReq;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import com.photospot.service.PhotoService;
import com.photospot.vo.CommentVO;
import com.photospot.vo.LikeResultVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.PhotoDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 作品接口：列表 / 详情 / 发布 / 删除 / 点赞 / 评论 */
@RestController
@RequestMapping("/api/v1")
public class PhotoController {

    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping("/photos")
    public Result<List<PhotoCardVO>> list(@RequestParam(defaultValue = "20") int limit,
                                          @RequestParam(required = false) String q) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        if (q != null && !q.isBlank()) {
            return Result.ok(photoService.search(q, safeLimit));
        }
        return Result.ok(photoService.listLatest(safeLimit));
    }

    @GetMapping("/photos/{id}")
    public Result<PhotoDetailVO> detail(@PathVariable Long id) {
        return Result.ok(photoService.detail(id, UserContext.get()));
    }

    @AuthRequired
    @PostMapping("/photos")
    public Result<Long> create(@Valid @RequestBody PhotoCreateReq req) {
        return Result.ok(photoService.create(UserContext.require(), req));
    }

    @AuthRequired
    @DeleteMapping("/photos/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        photoService.delete(UserContext.require(), id);
        return Result.ok();
    }

    @AuthRequired
    @PostMapping("/photos/{id}/like")
    public Result<LikeResultVO> like(@PathVariable Long id) {
        return Result.ok(photoService.like(UserContext.require(), id));
    }

    @AuthRequired
    @DeleteMapping("/photos/{id}/like")
    public Result<LikeResultVO> unlike(@PathVariable Long id) {
        return Result.ok(photoService.unlike(UserContext.require(), id));
    }

    @GetMapping("/photos/{id}/comments")
    public Result<List<CommentVO>> comments(@PathVariable Long id,
                                            @RequestParam(defaultValue = "50") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return Result.ok(photoService.listComments(id, safeLimit));
    }

    @AuthRequired
    @PostMapping("/photos/{id}/comments")
    public Result<Long> addComment(@PathVariable Long id, @Valid @RequestBody CommentCreateReq req) {
        return Result.ok(photoService.addComment(UserContext.require(), id, req));
    }
}
