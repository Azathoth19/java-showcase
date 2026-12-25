package com.example.seckill.service.impl;

import com.example.seckill.cache.RedisService;
import com.example.seckill.limiter.TokenBucketRateLimiter;
import com.example.seckill.lock.RedisDistributedLock;
import com.example.seckill.mq.MqProducer;
import com.example.seckill.service.SeckillService;
import com.example.seckill.service.strategy.RedisStockDeductStrategy;
import com.example.seckill.service.strategy.StockDeductStrategy;
import org.springframework.stereotype.Service;

/**
 * 秒杀核心主流程实现。
 *
 * ★★ 这是整个项目的「灵魂」，面试时请务必能完整讲出下面的流程和每一步的「为什么」。
 *
 * 【一个请求进来后，发生了什么】（自上而下 = 从外到内的防线）
 *
 *  1. 令牌桶限流        → 解决「流量洪峰把系统打死」，入口处快速拒绝多余请求
 *  2. 判断是否已秒杀过   → 解决「一人重复抢」，同时减少无效请求
 *  3. Redis 预扣库存(Lua)→ 解决「DB 压力」，用 Redis 扛住大部分流量，原子防超卖
 *  4. 分布式锁（可选兜底）→ 解决「极端并发下的一致性」，锁住关键段（学习演示用）
 *  5. 发消息到 MQ        → 解决「接口慢、请求堆积」，削峰填谷，异步落库
 *  6. 立刻返回「排队中」  → 解决「用户体验」，不用傻等建订单
 *
 *  之后 OrderConsumer 异步建订单，MySQL 乐观锁 + 唯一索引做最终兜底。
 */
@Service
public class SeckillServiceImpl implements SeckillService {

    private final RedisService redisService;
    private final RedisStockDeductStrategy redisDeductStrategy;
    private final MqProducer mqProducer;
    private final RedisDistributedLock distributedLock;

    public SeckillServiceImpl(RedisService redisService,
                              RedisStockDeductStrategy redisDeductStrategy,
                              MqProducer mqProducer,
                              RedisDistributedLock distributedLock) {
        this.redisService = redisService;
        this.redisDeductStrategy = redisDeductStrategy;
        this.mqProducer = mqProducer;
        this.distributedLock = distributedLock;
    }

    @Override
    public SeckillResult seckill(long userId, long goodsId) {

        // ---------- 防线 1：限流（令牌桶） ----------
        if (!TokenBucketRateLimiter.getInstance().tryAcquire()) {
            return SeckillResult.fail("系统繁忙，请稍后再试");
        }

        // ---------- 防线 2：防重复抢（Redis 标记，避免每次都查库） ----------
        // 真实实现：用 Redis SETNX 给 userId+goodsId 打标记，已存在则直接返回。
        // 这里用注释占位，最终兜底在数据库唯一索引 uk_user_goods。

        // ---------- 防线 3：Redis 预扣库存（原子，扛住高并发） ----------
        StockDeductStrategy.DeductResult deductResult = redisDeductStrategy.deduct(goodsId);
        if (deductResult == StockDeductStrategy.DeductResult.OUT_OF_STOCK) {
            return SeckillResult.fail("已售罄");
        }

        // ---------- 防线 4：分布式锁（兜底极端一致性问题，演示用） ----------
        String lockKey = "lock:seckill:" + goodsId;
        String token = distributedLock.tryLock(lockKey, 3000);
        if (token == null) {
            // 拿不到锁说明有别人正在处理，回滚预扣库存，避免少卖
            redisService.rollbackStock(goodsId);
            return SeckillResult.fail("抢购太火爆，请重试");
        }
        try {
            // ---------- 防线 5：发消息，异步下单（削峰） ----------
            // 真实项目：把订单信息序列化成 JSON 发给 RabbitMQ；这里用简单字符串示意
            String message = "{\"userId\":" + userId + ",\"goodsId\":" + goodsId + "}";
            boolean sent = mqProducer.sendOrderMessage(message);
            if (!sent) {
                // 消息没发出去，回滚库存，保证不丢单也不少卖
                redisService.rollbackStock(goodsId);
                return SeckillResult.fail("系统繁忙，请稍后再试");
            }
            // ---------- 防线 6：立即返回，不等建订单 ----------
            return SeckillResult.ok();
        } finally {
            // 无论成功失败都要释放锁（只释放自己的锁，防误删）
            distributedLock.unlock(lockKey, token);
        }
    }
}
