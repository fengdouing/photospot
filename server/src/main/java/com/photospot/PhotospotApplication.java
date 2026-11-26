package com.photospot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 整个后端程序的入口。
 *
 * @SpringBootApplication 这一行做了三件事（现在不用记，知道它是一个"总开关"就行）：
 *   1. 标记这是 Spring Boot 应用
 *   2. 自动扫描 com.photospot 包下所有 @RestController / @Service 等类
 *   3. 开启自动配置（根据你引入的依赖，自动帮你装配好 Tomcat、JSON 转换器等）
 *
 * 运行方式：在 IDEA 里点这个类左边的绿色三角，或右键 → Run 'PhotospotApplication'。
 * 启动成功的标志：控制台出现 "Tomcat started on port 8080"。
 */
@SpringBootApplication
public class PhotospotApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhotospotApplication.class, args);
    }
}