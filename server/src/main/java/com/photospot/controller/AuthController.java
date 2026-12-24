package com.photospot.controller;

import com.photospot.common.Result;
import com.photospot.dto.LoginReq;
import com.photospot.dto.RegisterReq;
import com.photospot.security.AuthRequired;
import com.photospot.security.UserContext;
import com.photospot.service.AuthService;
import com.photospot.vo.LoginVO;
import com.photospot.vo.UserMeVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 认证接口：注册 / 登录 / 当前用户 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Result<UserMeVO> register(@Valid @RequestBody RegisterReq req) {
        return Result.ok(authService.register(req));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginReq req) {

        return Result.ok(authService.login(req));
    }

    @AuthRequired
    @GetMapping("/me")
    public Result<UserMeVO> me() {
        return Result.ok(authService.me(UserContext.require()));
    }
}
