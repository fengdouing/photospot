package com.photospot.security;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import com.photospot.entity.User;
import com.photospot.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器：
 * 1) 有 token 就解析并写入 UserContext（可选登录，便于判断"我是否点赞过"）；
 * 2) 方法/类上有 @AuthRequired 且未登录 → 抛 401；
 * 3) 方法/类上有 @AdminRequired → 查库校验 user.role 必须是 ADMIN，否则抛 403。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public AuthInterceptor(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            Long uid = jwtUtil.parseUserId(auth.substring(7).trim());
            if (uid != null) {
                UserContext.set(uid);
            }
        }
        if (handler instanceof HandlerMethod hm) {
            boolean needLogin = hm.hasMethodAnnotation(AuthRequired.class)
                    || hm.getBeanType().isAnnotationPresent(AuthRequired.class);
            if (needLogin && UserContext.get() == null) {
                throw new BizException(ErrorCode.UNAUTHORIZED);
            }
            boolean needAdmin = hm.hasMethodAnnotation(AdminRequired.class)
                    || hm.getBeanType().isAnnotationPresent(AdminRequired.class);
            if (needAdmin) {
                Long uid = UserContext.get();
                User u = uid == null ? null : userMapper.selectById(uid);
                if (u == null || !"ADMIN".equals(u.getRole())) {
                    // preHandle 抛异常不会触发 afterCompletion，这里先清掉 ThreadLocal，避免线程复用时串号
                    UserContext.clear();
                    throw new BizException(ErrorCode.FORBIDDEN, "需要管理员权限");
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}