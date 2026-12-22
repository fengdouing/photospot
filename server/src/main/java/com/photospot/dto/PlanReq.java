package com.photospot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 机位规划请求体：{"query":"周六下午在陆家嘴，有2小时，想拍城市夜景","city":"上海"} */
public class PlanReq {

    /** 用户的一句话需求，2~200 字 */
    @NotBlank(message = "请输入你的拍摄需求")
    @Size(min = 2, max = 200, message = "需求描述需要 2~200 字")
    private String query;

    /** 城市，可空（空了就从需求里自动识别） */
    private String city;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}