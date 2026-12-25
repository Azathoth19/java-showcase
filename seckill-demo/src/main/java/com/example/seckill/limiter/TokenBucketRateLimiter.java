package com.example.seckill.limiter;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 令牌桶限流器。
 *
 * 【问题】秒杀开始瞬间，几十万请求同时涌进来，如果都放行，后面的 Redis / DB 会被打死。
 * 【方案】在入口处限流：每秒只允许固定数量的请求通过，多余的直接拒绝（快速失败）。
 *
 * 令牌桶原理：
 *   - 有一个桶，以固定速率往桶里放「令牌」（token）
 *   - 每个请求要拿到一个令牌才能通过，拿不到就被拒绝
 *   - 桶有容量上限，令牌满了就丢弃，允许一定程度的突发流量
 *
 * 这里用【单例模式】（饿汉式静态内部类）保证整个 JVM 只有一个限流器，
 * 用 synchronized 保证并发下的令牌计算安全。对学习/展示足够，生产可用 Redis + Lua 或 Sentinel 实现。
 */
public class TokenBucketRateLimiter {

    private final int capacity;              // 桶容量（最多存多少令牌）
    private final double refillRatePerMs;    // 每毫秒补充多少个令牌
    private double tokens;                   // 当前令牌数
    private long lastRefillTime;             // 上次补充时间
    private final Deque<Long> queue = new ArrayDeque<>(); // 仅示意，实际可用原子计数

    private TokenBucketRateLimiter(int capacity, double refillPerSecond) {
        this.capacity = capacity;
        this.refillRatePerMs = refillPerSecond / 1000.0;
        this.tokens = capacity;              // 初始令牌满桶
        this.lastRefillTime = System.currentTimeMillis();
    }

    /** 单例：静态内部类懒加载（线程安全 + 需要时才创建）。 */
    private static class Holder {
        // 每秒放 200 个令牌，最多积压 200 个 → 最多允许 200 QPS 通过
        static final TokenBucketRateLimiter INSTANCE = new TokenBucketRateLimiter(200, 200);
    }

    public static TokenBucketRateLimiter getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * 尝试获取一个令牌。
     * @return true=放行；false=限流拒绝
     */
    public synchronized boolean tryAcquire() {
        refill(); // 先按时间补充令牌
        if (tokens >= 1) {
            tokens -= 1;
            return true;
        }
        return false;
    }

    /** 根据流逝的时间补充令牌，但不超过桶容量。 */
    private void refill() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefillTime;
        if (elapsed > 0) {
            tokens = Math.min(capacity, tokens + elapsed * refillRatePerMs);
            lastRefillTime = now;
        }
    }
}
