package com.example.seckill.service.strategy;

/**
 * 库存扣减策略接口。
 *
 * ★ 这体现了【策略模式（Strategy Pattern）】：
 *   扣库存有不同方案（Redis 预扣、MySQL 乐观锁、悲观锁……），
 *   把每种方案封装成一个策略类，业务层通过接口调用，需要时随时切换/组合。
 *
 * 好处（面试可讲）：
 *   1) 消除大量 if-else：不用在业务里写「if 用Redis else 用MySQL」
 *   2) 符合开闭原则：新增一种扣减方案，只需新增一个实现类
 */
public interface StockDeductStrategy {

    /**
     * 扣减库存。
     * @param goodsId 商品ID
     * @return 扣减结果（SUCCESS=成功 / OUT_OF_STOCK=库存不足 / CONFLICT=并发冲突需重试）
     */
    DeductResult deduct(long goodsId);

    /** 扣减结果枚举。 */
    enum DeductResult {
        SUCCESS,      // 扣减成功
        OUT_OF_STOCK, // 库存不足
        CONFLICT      // 并发冲突（乐观锁版本号不一致）
    }
}
