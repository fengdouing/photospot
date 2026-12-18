package com.photospot.service;

import com.photospot.dto.LoginReq;
import com.photospot.dto.RegisterReq;
import com.photospot.vo.LoginVO;
import com.photospot.vo.UserMeVO;

/** 认证：注册 / 登录 / 当前用户 */
public interface AuthService {

    UserMeVO register(RegisterReq req);

    LoginVO login(LoginReq req);

    UserMeVO me(Long userId);
}
