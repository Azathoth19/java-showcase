-- =====================================================================
-- 秒杀系统数据库设计（MySQL）
-- ★ 这份 SQL 直接体现「数据库设计 + 索引优化 + 并发安全」三大能力
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. 商品表：描述秒杀商品的基本信息
-- ---------------------------------------------------------------------
CREATE TABLE seckill_goods (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    goods_name    VARCHAR(128) NOT NULL               COMMENT '商品名称',
    goods_title   VARCHAR(256)                        COMMENT '商品标题',
    price         DECIMAL(10,2) NOT NULL              COMMENT '秒杀价',
    start_time    DATETIME                            COMMENT '秒杀开始时间',
    end_time      DATETIME                            COMMENT '秒杀结束时间',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀商品表';

-- ---------------------------------------------------------------------
-- 2. 库存表：独立成表，方便「只锁库存这一行」，避免锁商品表
--    version 字段是【乐观锁】的核心：每次扣减 stock-1、version+1
--    只有当 version 等于读取时的值，UPDATE 才会成功，从而防止超卖
-- ---------------------------------------------------------------------
CREATE TABLE seckill_stock (
    goods_id   BIGINT PRIMARY KEY COMMENT '商品ID（与商品表一对一）',
    stock      INT     NOT NULL COMMENT '剩余库存',
    version    INT     NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀库存表';

-- ---------------------------------------------------------------------
-- 3. 订单表：秒杀结果
--    uk_user_goods 唯一索引：同一用户对同一商品只能秒杀一次（防重复下单）
--    idx_goods_id   普通索引：按商品查订单、统计销量时走索引
-- ---------------------------------------------------------------------
CREATE TABLE seckill_order (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    user_id     BIGINT NOT NULL COMMENT '用户ID',
    goods_id    BIGINT NOT NULL COMMENT '商品ID',
    goods_name  VARCHAR(128) COMMENT '商品名称快照（下单时的名字）',
    price       DECIMAL(10,2) COMMENT '成交价快照',
    status      TINYINT NOT NULL DEFAULT 0 COMMENT '0=排队中 1=已下单 2=已支付 3=已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_goods (user_id, goods_id),
    KEY idx_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单表';

-- ---------------------------------------------------------------------
-- ★ 设计说明（面试可讲）：
-- 1) 为什么库存独立成表？→ 减小锁范围，UPDATE 只锁 seckill_stock 一行，
--    不阻塞对 seckill_goods 的读。
-- 2) 为什么用 version 乐观锁而不是 SELECT ... FOR UPDATE？
--    → 悲观锁在事务里持有行锁，高并发下大量连接排队，吞吐低；
--      乐观锁用「条件更新 + 影响行数」判断，无锁等待，更适合读多写少的秒杀扣减。
-- 3) 唯一索引 uk_user_goods 从数据库层兜底「一人只能抢一次」。
-- ---------------------------------------------------------------------
