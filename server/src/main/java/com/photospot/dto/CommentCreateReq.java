package com.photospot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 发表评论请求 */
public record CommentCreateReq(
        @NotBlank(message = "评论内容不能为空")
        @Size(max = 1000, message = "评论不超过 1000 字")
        String content,
        Long parentId
) {
}
