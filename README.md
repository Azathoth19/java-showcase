# Java 作品集（学习 + 展示 + 简历素材）

> 本文件夹为你（**Java 基础较泛、想系统展示「发现问题 → 理解问题 → 解释问题 → 解决问题」能力**）量身准备的成套素材。
> 每个项目都能**直接打开阅读、能讲给面试官听、能写进简历**。

---

## 一、目录结构（怎么找文件）

```
java-showcase/
├── README.md                      ← 你现在看的这份：总入口
│
├── seckill-demo/                  ← ★ 旗舰项目：高并发秒杀系统（核心代码 + 讲解）
│   ├── README.md                  ← 项目自述：背景 / 架构 / 怎么跑 / 简历对应点
│   ├── pom.xml                    ← Maven 依赖（Spring Boot + MySQL + Redis + MQ）
│   ├── sql/schema.sql             ← 数据库设计（含索引、乐观锁字段）
│   └── src/main/java/com/example/seckill/
│       ├── SeckillApplication.java          # 启动类
│       ├── controller/SeckillController.java# RESTful API 入口
│       ├── service/                         # 核心业务（下单主流程）
│       ├── service/strategy/                # 策略模式（库存扣减的两种方案）
│       ├── dao/                             # MyBatis 数据访问（乐观锁 SQL）
│       ├── cache/RedisService.java          # Redis：预扣库存 / 防击穿
│       ├── lock/RedisDistributedLock.java   # 分布式锁（防超卖兜底）
│       ├── limiter/TokenBucketRateLimiter.java # 令牌桶限流
│       └── mq/                              # 消息队列削峰（内存版，可换 RabbitMQ）
│
├── design-patterns-demo/          ← ★ 设计模式精读（直接对应岗位2“设计模式/面向对象”）
│   └── src/main/java/com/example/patterns/  # 5 个模式，每个一个独立可运行示例
│
├── docs/
│   ├── 项目解读.html               ← ★ 可视化文档：双击用浏览器打开（含架构图+代码讲解）
│   └── 项目解读.md                ← 纯文本版（VS Code / Typora 打开）
│
└── 简历映射与话术.md              ← ★★ 哪些能写进简历 + 怎么写 + 怎么量化产出
```

---

## 二、推荐阅读 / 学习顺序

1. 先双击打开 **`docs/项目解读.html`**，看「问题 → 方案 → 架构图」，建立整体认知（10 分钟）
2. 打开 **`seckill-demo/`**，按 `README → sql/schema.sql → service → dao → cache → mq` 的顺序读代码
3. 打开 **`design-patterns-demo/`**，跑 5 个模式示例（每个都能 `java` 直接运行或塞进 IDE）
4. 最后看 **`简历映射与话术.md`**，把「你看懂了什么、做了什么」翻译成简历语言

---

## 三、我帮你挑的 3 个「最佳」项目方向

| 项目 | 对应岗位要求 | 我的处理 |
|---|---|---|
| ① 高并发秒杀系统 | Redis / MySQL / MQ / RESTful / 高并发（岗位1+2 核心） | ✅ 已生成完整代码 + 讲解 |
| ② 设计模式精读 | 岗位2「熟悉常用设计模式、面向对象」 | ✅ 已生成完整代码 + 讲解 |
| ③ RBAC 权限后台（RuoYi/mall 风格精简版） | 岗位2「熟悉常用开源框架、熟悉主流框架」 | 📋 已给学习路线（见 seckill-demo/README 末尾），可后续再让我生成 |

---

## 四、怎么打开（重要）

- **HTML 可视化文档**：双击 `docs/项目解读.html`，默认浏览器打开即可，无需联网
- **Markdown**：用 VS Code / Typora / 记事本 打开
- **Java 代码**：用 IDEA 打开 `seckill-demo` 文件夹（或直接看文件），代码里注释已经写满「为什么这么设计」
