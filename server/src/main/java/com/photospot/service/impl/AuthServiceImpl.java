package com.photospot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.dto.LoginReq;
import com.photospot.dto.RegisterReq;
import com.photospot.entity.User;
import com.photospot.mapper.UserMapper;
import com.photospot.security.JwtUtil;
import com.photospot.service.AuthService;
import com.photospot.vo.LoginVO;
import com.photospot.vo.UserMeVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** 认证实现：BCrypt 密码 + JWT 单 token（7 天） */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public UserMeVO register(RegisterReq req) {
        String username = req.username().trim();
        User exist = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .isNull(User::getDeletedAt)
                .last("LIMIT 1"));
        if (exist != null) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }
        User u = new User();
        u.setUsername(username);
        String nick = req.nickname() == null || req.nickname().isBlank() ? username : req.nickname().trim();
        u.setNickname(nick);
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setEmail(req.email() == null || req.email().isBlank() ? null : req.email().trim());
        u.setRole("USER");
        u.setStatus(1);
        u.setReputation(0);
        u.setFollowerCount(0);
        u.setFollowingCount(0);
        u.setPhotoCount(0);
        userMapper.insert(u);
        return toMeVO(u);
    }

    @Override
    public LoginVO login(LoginReq req) {
        User u = userMapper.findByUsername(req.username().trim());
        if (u == null || !passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            throw new BizException(ErrorCode.BAD_CREDENTIALS);
        }
        if (u.getStatus() != null && u.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }
        String token = jwtUtil.createToken(u.getId());
        return new LoginVO(token, "Bearer", jwtUtil.getExpireSeconds(), toMeVO(u));
    }

    @Override
    public UserMeVO me(Long userId) {
        User u = userMapper.selectById(userId);
        if (u == null || u.getDeletedAt() != null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return toMeVO(u);
    }

    private UserMeVO toMeVO(User u) {
        UserMeVO vo = new UserMeVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setNickname(u.getNickname());
        vo.setAvatarUrl(u.getAvatarUrl());
        vo.setBio(u.getBio());
        vo.setCity(u.getCity());
        vo.setRole(u.getRole());
        vo.setFollowerCount(u.getFollowerCount());
        vo.setFollowingCount(u.getFollowingCount());
        vo.setPhotoCount(u.getPhotoCount());
        return vo;
    }
}
