package com.example.rbac;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * RBAC 权限后台启动类。
 *
 * 本项目的重点是讲清「用户-角色-菜单」权限模型 + JWT 登录鉴权 + 接口级权限校验，
 * 因此保持最小依赖（Spring Boot + MyBatis + MySQL），JWT 用手写实现，便于理解原理。
 */
@SpringBootApplication
public class RbacApplication {

    public static void main(String[] args) {
        SpringApplication.run(RbacApplication.class, args);
    }
}
