package com.photospot.security;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器：
 * 1) 有 token 就解析并写入 UserContext（可选登录，便于判断"我是否点赞过"）；
 * 2) 方法/类上有 @AuthRequired 且未登录 → 抛 401。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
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
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
