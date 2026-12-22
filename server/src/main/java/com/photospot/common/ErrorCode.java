package com.photospot.common;

/**
 * 错误码枚举：分段 10xxx 通用 / 11xxx 用户 / 12xxx 作品 / 13xxx 机位 / 14xxx 上传 / 15xxx 互动 / 16xxx 后台。
 * 规则：码值永不复用。
 */
public enum ErrorCode {

    SUCCESS(0, 200, "ok"),
    BAD_REQUEST(10001, 400, "参数校验失败"),
    RATE_LIMIT(10002, 429, "操作太频繁，请稍后再试"),
    SYSTEM_ERROR(10003, 500, "系统异常，请稍后重试"),
    NOT_FOUND(10004, 404, "资源不存在"),

    UNAUTHORIZED(11001, 401, "未登录或登录已过期"),
    FORBIDDEN(11002, 403, "无权限"),
    USERNAME_EXISTS(11003, 409, "用户名已存在"),
    BAD_CREDENTIALS(11004, 401, "用户名或密码错误"),
    USER_DISABLED(11005, 403, "账号已被禁用"),

    PHOTO_NOT_FOUND(12001, 404, "作品不存在"),
    PHOTO_FORBIDDEN(12002, 403, "非作者不能编辑或删除"),

    SPOT_NOT_FOUND(13001, 404, "机位不存在"),
    SPOT_FORBIDDEN(13002, 403, "非创建者不能删除"),

    UPLOAD_FORMAT(14001, 415, "不支持的图片格式"),
    UPLOAD_SIZE(14002, 413, "图片超过大小限制"),

    // ---------- AI 机位规划（17xxx）----------
    AI_RATE_LIMIT(17001, 429, "今日 AI 规划次数已用完，明天再来"),
    AI_UPSTREAM(17002, 502, "AI 服务暂时不可用"),
    AI_PLAN_FAILED(17003, 500, "规划失败，请稍后重试"),
    AI_DISABLED(17004, 503, "AI 规划功能已关闭"),
    AI_PLAN_NOT_FOUND(17005, 404, "规划记录不存在");

    private final int code;
    private final int httpStatus;
    private final String message;

    ErrorCode(int code, int httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public int getCode() { return code; }
    public int getHttpStatus() { return httpStatus; }
    public String getMessage() { return message; }
}
