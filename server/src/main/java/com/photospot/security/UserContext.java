package com.photospot.security;

import com.photospot.common.BizException;
import com.photospot.common.ErrorCode;

/**
 * 当前请求的用户上下文（ThreadLocal），由 AuthInterceptor 写入、请求结束清理。
 */
public final class UserContext {

    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Long userId) {
        HOLDER.set(userId);
    }

    public static Long get() {
        return HOLDER.get();
    }

    /** 未登录直接抛 401 业务异常 */
    public static Long require() {
        Long id = HOLDER.get();
        if (id == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return id;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
