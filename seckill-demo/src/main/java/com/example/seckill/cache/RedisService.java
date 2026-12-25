package com.example.seckill.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * Redis 封装：秒杀系统里 Redis 承担了三个职责，每个都对应一个「问题 → 方案」：
 *
 *  ① 预扣库存（解决：请求打到数据库的压力）
 *     → 用户请求先到 Redis，用 Lua 脚本原子地「判断 + 扣减」，扛住绝大部分流量。
 *  ② 缓存热点商品（解决：数据库被反复读同一行数据）
 *     → 商品信息是热点，先查缓存，缓存没有再查库。
 *  ③ 防缓存击穿（解决：热点 key 过期瞬间，大量请求同时打到数据库）
 *     → 用互斥锁，只有一个线程去重建缓存，其余线程等待。
 */
@Component
public class RedisService {

    private final StringRedisTemplate redisTemplate;

    public RedisService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /** 库存 key 前缀，例如 seckill:stock:1001 */
    private static final String STOCK_KEY_PREFIX = "seckill:stock:";
    /** 商品 key 前缀，例如 seckill:goods:1001 */
    private static final String GOODS_KEY_PREFIX = "seckill:goods:";
    /** 互斥锁 key（防缓存击穿） */
    private static final String LOCK_KEY_PREFIX = "seckill:mutex:";

    /**
     * 【预扣库存】用 Lua 脚本保证原子性。
     *
     * 为什么用 Lua 而不是先 get 再 decr？
     *   因为「先判断再扣减」是两步操作，两个线程可能同时判断 stock>0 都通过，
     *   然后都去 decr，导致扣成负数。Lua 脚本在 Redis 里是单线程原子执行的，
     *   判断 + 扣减一次完成，杜绝并发问题。
     *
     * 脚本逻辑：如果库存 > 0，就扣 1 并返回 1；否则返回 0。
     */
    private static final DefaultRedisScript<Long> DEDUCT_STOCK_SCRIPT = new DefaultRedisScript<>(
            "local stock = redis.call('get', KEYS[1]); " +
            "if stock and tonumber(stock) > 0 then " +
            "    redis.call('decr', KEYS[1]); " +
            "    return 1; " +
            "end; " +
            "return 0;",
            Long.class
    );

    /** 预扣库存，返回 true=扣减成功，false=库存不足。 */
    public boolean deductStock(long goodsId) {
        Long result = redisTemplate.execute(
                DEDUCT_STOCK_SCRIPT,
                Collections.singletonList(STOCK_KEY_PREFIX + goodsId)
        );
        return result != null && result == 1L;
    }

    /** 初始化 Redis 库存（秒杀开始前预热，同时把库存放进 Redis）。 */
    public void initStock(long goodsId, int stock) {
        redisTemplate.opsForValue().set(STOCK_KEY_PREFIX + goodsId, String.valueOf(stock));
    }

    /** 回滚库存：下单失败时把预扣的库存加回来（保证最终一致）。 */
    public void rollbackStock(long goodsId) {
        redisTemplate.opsForValue().increment(STOCK_KEY_PREFIX + goodsId, 1);
    }

    /** 查询 Redis 中的剩余库存。 */
    public int getStock(long goodsId) {
        String v = redisTemplate.opsForValue().get(STOCK_KEY_PREFIX + goodsId);
        return v == null ? 0 : Integer.parseInt(v);
    }

    // ------------------------------------------------------------------
    // 下面两个方法演示「缓存热点 + 防击穿」，实际可再接数据库
    // ------------------------------------------------------------------

    /** 获取商品缓存；拿不到返回 null（由调用方决定是否回源查库）。 */
    public String getGoodsCache(long goodsId) {
        return redisTemplate.opsForValue().get(GOODS_KEY_PREFIX + goodsId);
    }

    /**
     * 【防缓存击穿的互斥锁】
     * setIfAbsent = SETNX：只有当 key 不存在时才设置成功，返回 true，天然是「互斥」的。
     * 加上 10 秒过期时间，防止拿到锁的线程挂掉导致死锁。
     * 拿到锁的线程去查库重建缓存，其余线程稍后重试读缓存。
     */
    public boolean tryLock(String key, long expireSeconds) {
        Boolean ok = redisTemplate.opsForValue()
                .setIfAbsent(LOCK_KEY_PREFIX + key, "1", java.time.Duration.ofSeconds(expireSeconds));
        return Boolean.TRUE.equals(ok);
    }

    public void unlock(String key) {
        redisTemplate.delete(LOCK_KEY_PREFIX + key);
    }
}
