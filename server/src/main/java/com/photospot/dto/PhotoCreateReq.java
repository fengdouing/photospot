package com.photospot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 发布作品请求 */
public record PhotoCreateReq(
        @NotBlank(message = "标题不能为空")
        @Size(max = 80, message = "标题不超过 80 字")
        String title,

        @Size(max = 2000, message = "描述不超过 2000 字")
        String caption,

        String theme,
        String city,
        Long spotId,
        Long coverAssetId,
        List<Long> assetIds,
        Integer privacy,
        LocalDateTime shotAt,
        Integer focalLen,
        BigDecimal aperture,
        String shutter,
        Integer iso,
        Boolean screenshot
) {
}
