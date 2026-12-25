package com.example.seckill;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 秒杀系统启动类。
 *
 * 说明：本项目的重点是「核心业务逻辑 + 并发安全的实现思路」，
 * 所以这里保持 Spring Boot 最朴素的结构，方便你把注意力放在
 * service / dao / cache / mq 这些真正体现能力的地方。
 */
@SpringBootApplication
public class SeckillApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeckillApplication.class, args);
    }
}
