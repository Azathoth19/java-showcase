package com.example.seckill.lock;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;

/**
 * Redis 分布式锁。
 *
 * 【问题】单机环境下 synchronized / ReentrantLock 只能锁住当前 JVM 的线程；
 * 但秒杀系统部署了多台机器，需要用「所有机器共享的 Redis」来实现分布式锁。
 *
 * 【方案】SET key value NX EX seconds
 *   - NX：只有当 key 不存在才能设置成功 → 谁设置成功谁拿到锁
 *   - EX：设置过期时间 → 防止拿到锁的进程崩溃后锁永不释放（死锁）
 *
 * 【关键细节：为什么释放锁要带 value（UUID）判断？】
 *   线程A 拿到锁，业务执行超过过期时间，锁自动过期；
 *   线程B 此时拿到锁；线程A 执行完去删锁，如果不判断 value，会把 B 的锁误删。
 *   所以 value 存一个唯一标识，删锁前用 Lua 脚本「先比较再删除」，保证只删自己的锁。
 */
@Component
public class RedisDistributedLock {

    private final StringRedisTemplate redisTemplate;

    public RedisDistributedLock(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /** 释放锁的 Lua 脚本：只有 value 匹配才删除，保证原子性。 */
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('del', KEYS[1]); " +
            "else " +
            "    return 0; " +
            "end",
            Long.class
    );

    /**
     * 尝试加锁。
     * @param lockKey      锁名（如 lock:seckill:1001）
     * @param expireMillis 过期时间（毫秒）
     * @return 返回一个「锁令牌」，加锁失败返回 null
     */
    public String tryLock(String lockKey, long expireMillis) {
        String token = UUID.randomUUID().toString();
        Boolean ok = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, token, java.time.Duration.ofMillis(expireMillis));
        return Boolean.TRUE.equals(ok) ? token : null;
    }

    /**
     * 释放锁：先比较 value 是否是自己，是自己才删除。
     */
    public void unlock(String lockKey, String token) {
        if (token != null) {
            redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(lockKey), token);
        }
    }
}
