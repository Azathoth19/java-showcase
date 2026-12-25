package com.example.seckill.controller;

import com.example.seckill.service.SeckillService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 秒杀接口（RESTful API 设计）。
 *
 * ★ 这里展示「RESTful API 设计能力」：
 *   - 用 HTTP 方法表达动作：POST 表示「创建/执行秒杀」
 *   - 用路径参数表达资源：/seckill/{goodsId}
 *   - 用状态码 + 统一 JSON 结构返回结果
 *   - 用户身份从请求头拿（真实项目里是登录 token 解析出的 userId）
 */
@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    private final SeckillService seckillService;

    public SeckillController(SeckillService seckillService) {
        this.seckillService = seckillService;
    }

    /**
     * 秒杀接口。
     * 调用示例：POST /api/seckill/1001   （Header: X-User-Id: 8888）
     *
     * @param goodsId 商品ID（路径参数）
     * @param userId  用户ID（从请求头取，真实项目来自 token）
     * @return 统一 JSON 结果
     */
    @PostMapping("/{goodsId}")
    public Map<String, Object> seckill(@PathVariable long goodsId,
                                       @RequestHeader(value = "X-User-Id", defaultValue = "0") long userId) {
        SeckillService.SeckillResult result = seckillService.seckill(userId, goodsId);

        // 统一返回结构：code + message + data，方便前端判断
        Map<String, Object> body = new HashMap<>();
        body.put("code", result.isSuccess() ? 200 : 429);
        body.put("message", result.getMessage());
        body.put("data", null);
        return body;
    }
}
