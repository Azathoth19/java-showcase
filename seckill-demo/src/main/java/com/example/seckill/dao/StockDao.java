package com.example.seckill.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 库存数据访问层。
 *
 * ★ 这里是「防超卖」最底层、最可靠的一道防线 —— MySQL 乐观锁。
 * 面试可讲的点全在 deductStockByOptimisticLock 的 SQL 上。
 */
@Mapper
public interface StockDao {

    /**
     * 【乐观锁扣库存】
     *
     * SQL 关键点：
     *   1) stock = stock - 1        原子自减
     *   2) WHERE stock > 0          兜底：库存不足时影响行数 = 0
     *   3) WHERE version = #{version} 乐观锁：只有版本号没被别人改过才更新
     *
     * 返回「影响的行数」：
     *   - 返回 1  → 扣减成功
     *   - 返回 0  → 要么库存没了，要么版本号被别人改了（并发冲突），需要重试或失败
     *
     * 为什么这样能防超卖？
     *   假设库存只剩 1，两个线程同时读到 stock=1、version=1。
     *   线程A 先执行：stock 变 0，version 变 2（影响 1 行，成功）。
     *   线程B 再执行：WHERE version=1 已经不满足（现在 version=2），影响 0 行，失败。
     *   结果：只卖出 1 件，没有超卖。
     */
    @Update("UPDATE seckill_stock " +
            "SET stock = stock - 1, version = version + 1 " +
            "WHERE goods_id = #{goodsId} AND stock > 0 AND version = #{version}")
    int deductStockByOptimisticLock(@Param("goodsId") long goodsId,
                                    @Param("version") int version);

    /**
     * 查询库存和版本号（乐观锁需要先拿到 version 才能去扣）。
     */
    @Select("SELECT stock, version FROM seckill_stock WHERE goods_id = #{goodsId}")
    StockSnapshot getStockSnapshot(@Param("goodsId") long goodsId);

    /** 库存快照：把 stock 和 version 一起返回，避免多次查询。 */
    class StockSnapshot {
        private int stock;
        private int version;

        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }

        public int getVersion() { return version; }
        public void setVersion(int version) { this.version = version; }
    }
}
