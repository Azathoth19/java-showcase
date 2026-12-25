package com.example.seckill.service.strategy;

import com.example.seckill.cache.RedisService;
import org.springframework.stereotype.Component;

/**
 * 策略一：Redis 预扣库存。
 *
 * 【为什么先用 Redis？】
 *   秒杀流量极高，如果每个请求都直接 UPDATE 数据库，数据库连接会被瞬间打满。
 *   Redis 单机可扛 10 万 QPS 级别，用 Lua 脚本原子扣减，把绝大部分流量挡在数据库之外。
 *
 * 【定位】
 *   Redis 预扣是「第一道闸门」，快速过滤掉 99% 的无效请求；
 *   真正可靠的最终一致性由 MySQL 乐观锁兜底（见 MySqlOptimisticLockStrategy）。
 */
@Component
public class RedisStockDeductStrategy implements StockDeductStrategy {

    private final RedisService redisService;

    public RedisStockDeductStrategy(RedisService redisService) {
        this.redisService = redisService;
    }

    @Override
    public DeductResult deduct(long goodsId) {
        boolean ok = redisService.deductStock(goodsId);
        return ok ? DeductResult.SUCCESS : DeductResult.OUT_OF_STOCK;
    }
}
