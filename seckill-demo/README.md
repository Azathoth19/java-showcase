# 高并发秒杀系统（核心模块）

> 一个用于「学习 + 面试展示」的 Java 项目，聚焦**高并发场景下的库存扣减、缓存、消息队列**三大核心难点。

---

## 一、这个项目解决什么问题

秒杀场景（例：1000 件库存、10 万人同时抢）会暴露三类典型问题：

| # | 问题 | 现象 | 我的解决方案（对应代码） |
|---|---|---|---|
| 1 | **超卖** | 库存 1000，却卖出 1005 件 | MySQL 乐观锁（`StockDao`）+ Redis Lua 原子扣减（`RedisService`） |
| 2 | **数据库被打挂** | 瞬时请求直击 DB，连接耗尽 | Redis 预扣库存挡流量 + 令牌桶限流（`RedisService` / `TokenBucketRateLimiter`） |
| 3 | **接口慢、请求堆积** | 同步建订单导致响应极慢 | 消息队列削峰，异步下单（`SimpleMessageQueue` / `MqProducer`） |

## 二、架构与请求链路

```
用户请求
   │
   ▼
[令牌桶限流]  → 拒绝多余流量，快速失败
   │
   ▼
[Redis 预扣库存]（Lua 原子）→ 库存不足直接返回"已售罄"
   │
   ▼
[分布式锁兜底]（可选）
   │
   ▼
[发消息到 MQ]  → 立刻返回"排队中"
   │
   ▼
[消费者异步落库建订单]（MySQL 乐观锁 + 唯一索引兜底）
```

## 三、代码目录（按阅读顺序）

| 顺序 | 文件 | 讲什么 |
|---|---|---|
| 1 | `sql/schema.sql` | 数据库设计、索引、乐观锁字段 |
| 2 | `service/impl/SeckillServiceImpl.java` | **核心主流程**（先读这个，读懂整体） |
| 3 | `cache/RedisService.java` | Lua 原子扣库存、防击穿 |
| 4 | `dao/StockDao.java` | 乐观锁 SQL（防超卖的关键） |
| 5 | `lock/RedisDistributedLock.java` | 分布式锁 |
| 6 | `limiter/TokenBucketRateLimiter.java` | 令牌桶限流 + 单例模式 |
| 7 | `mq/` | 消息队列削峰、面向接口编程 |
| 8 | `service/strategy/` | 策略模式（两种扣库存方案） |
| 9 | `controller/SeckillController.java` | RESTful API 设计 |

## 四、用到的设计模式（对应岗位2）

- **策略模式**：`StockDeductStrategy`（Redis 预扣 / MySQL 乐观锁两种扣减方案）
- **单例模式**：`TokenBucketRateLimiter`（静态内部类懒加载）
- **面向接口编程 / 开闭原则**：`MqProducer`（内存队列可无缝换成 RabbitMQ/Kafka）

## 五、怎么跑 / 怎么验证

1. 用 IDEA 打开本目录，配置好 MySQL 和 Redis 连接
2. 执行 `sql/schema.sql` 建表，往 `seckill_stock` 插一行库存（如 stock=1000, version=0）
3. 启动项目，用 JMeter / Postman 并发调用 `POST /api/seckill/{goodsId}`
4. **验证点**：并发 1000 个请求抢 100 件库存，最终 `seckill_order` 表恰好 100 条，库存归 0，无超卖

> 面试可讲的「产出」：并发压测下库存扣减**无超卖**、接口 P99 延迟从同步方案下降 XX%（用你实测数据填）。

## 六、项目③（RBAC 权限后台）学习路线

岗位2 还要求「熟悉常用开源框架、熟悉主流框架」。建议精读 [RuoYi-Vue-Plus](https://github.com/dromara/RuoYi-Vue-Plus) 或 [macrozheng/mall](https://github.com/macrozheng/mall)，重点看：登录鉴权（JWT）、RBAC 权限模型（用户-角色-菜单）、MyBatis 分页插件、异常统一处理。需要我帮你生成一个「精简版 RBAC 后台」代码，随时说。
