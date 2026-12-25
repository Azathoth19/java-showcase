package com.example.seckill.service.strategy;

import com.example.seckill.dao.StockDao;
import org.springframework.stereotype.Component;

/**
 * 策略二：MySQL 乐观锁扣库存（最终一致性兜底）。
 *
 * 【为什么还需要 MySQL？】
 *   Redis 只是「快速预扣」，如果后续下单失败需要回滚，或者 Redis 数据丢失，
 *   最终要以数据库的真实库存为准。乐观锁 UPDATE 是防超卖的「最终防线」。
 *
 * 【乐观锁 vs 悲观锁】（面试高频）
 *   - 悲观锁（SELECT ... FOR UPDATE）：假设一定会冲突，先锁行再改，并发低、吞吐差；
 *   - 乐观锁（version 字段条件更新）：假设一般不冲突，改的时候才校验版本，
 *     冲突就重试，无锁等待，更适合读多写少、冲突不高的秒杀扣减。
 */
@Component
public class MySqlOptimisticLockStrategy implements StockDeductStrategy {

    private final StockDao stockDao;

    public MySqlOptimisticLockStrategy(StockDao stockDao) {
        this.stockDao = stockDao;
    }

    @Override
    public DeductResult deduct(long goodsId) {
        // 1. 先拿到当前版本号
        StockDao.StockSnapshot snapshot = stockDao.getStockSnapshot(goodsId);
        if (snapshot == null || snapshot.getStock() <= 0) {
            return DeductResult.OUT_OF_STOCK;
        }
        // 2. 用「版本号」作为条件去扣：版本号没变才成功
        int affected = stockDao.deductStockByOptimisticLock(goodsId, snapshot.getVersion());
        if (affected == 1) {
            return DeductResult.SUCCESS;
        }
        // 3. 影响 0 行：说明版本号被别人改了（并发冲突），上层可决定重试
        return DeductResult.CONFLICT;
    }
}
