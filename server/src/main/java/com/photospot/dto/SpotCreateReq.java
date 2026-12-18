package com.photospot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 新建机位请求 */
public record SpotCreateReq(
        @NotBlank(message = "机位名不能为空")
        @Size(max = 80, message = "机位名不超过 80 字")
        String name,

        @NotBlank(message = "城市不能为空")
        String city,

        String province,

        @NotNull(message = "纬度不能为空")
        Double lat,

        @NotNull(message = "经度不能为空")
        Double lng,

        String theme,
        Integer privacy,
        String bestTime,
        String bestSeason,
        String orientation,
        Integer difficulty,
        String access,
        String tips,
        Long coverAssetId
) {
}
