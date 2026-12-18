package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.dto.ProfileUpdateReq;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import com.photospot.service.PhotoService;
import com.photospot.service.UserService;
import com.photospot.vo.FollowResultVO;
import com.photospot.vo.MyPhotoVO;
import com.photospot.vo.PhotoCardVO;
import com.photospot.vo.UserMeVO;
import com.photospot.vo.UserProfileVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 用户接口：主页 / 资料 / 关注 / 我的作品 */
@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;
    private final PhotoService photoService;

    public UserController(UserService userService, PhotoService photoService) {
        this.userService = userService;
        this.photoService = photoService;
    }

    @GetMapping("/users/{id}")
    public Result<UserProfileVO> profile(@PathVariable Long id) {
        return Result.ok(userService.profile(id, UserContext.get()));
    }

    @AuthRequired
    @PatchMapping("/users/me")
    public Result<UserMeVO> updateMe(@RequestBody ProfileUpdateReq req) {
        return Result.ok(userService.updateMe(UserContext.require(), req));
    }

    @AuthRequired
    @PostMapping("/users/{id}/follow")
    public Result<FollowResultVO> follow(@PathVariable Long id) {
        return Result.ok(userService.follow(UserContext.require(), id));
    }

    @AuthRequired
    @DeleteMapping("/users/{id}/follow")
    public Result<FollowResultVO> unfollow(@PathVariable Long id) {
        return Result.ok(userService.unfollow(UserContext.require(), id));
    }

    @GetMapping("/users/{id}/photos")
    public Result<List<PhotoCardVO>> userPhotos(@PathVariable Long id,
                                                @RequestParam(defaultValue = "24") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 60));
        return Result.ok(photoService.listByAuthor(id, safeLimit));
    }

    @AuthRequired
    @GetMapping("/me/photos")
    public Result<List<MyPhotoVO>> myPhotos() {
        return Result.ok(photoService.listMine(UserContext.require()));
    }
}
