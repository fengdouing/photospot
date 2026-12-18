package com.photospot.dto;

/** 修改个人资料请求（只传要改的字段） */
public record ProfileUpdateReq(
        String nickname,
        String bio,
        String city,
        String avatarUrl
) {
}
