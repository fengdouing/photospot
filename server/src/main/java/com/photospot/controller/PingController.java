package com.photospot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第 1 天的目标：让浏览器能通过 HTTP 拿到一段 JSON。
 *
 * 三个注解的作用（这是 Spring Boot 写接口的全部基础，一共就三个）：
 *   @RestController  = 这个类负责接收 HTTP 请求，返回值自动转成 JSON
 *   @RequestMapping  = 这个类下所有接口的公共路径前缀
 *   @GetMapping      = 这个方法处理 GET 请求，完整路径 = 类前缀 + 方法路径
 *
 * 所以下面这个方法的完整地址是：
 *   http://localhost:8080/api/v1/ping
 *
 * 返回值会被 Spring 自动转成 JSON：
 *   {"code":0,"message":"ok","data":{"app":"PhotoSpot","time":"2026-11-25T18:00:00"}}
 */
@RestController
@RequestMapping("/api/v1")
public class PingController {

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        // 用 LinkedHashMap 是为了让输出的字段顺序固定，方便你看
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("app", "PhotoSpot");
        data.put("version", "0.0.1");
        data.put("time", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 0);
        result.put("message", "ok");
        result.put("data", data);
        return result;
    }
}