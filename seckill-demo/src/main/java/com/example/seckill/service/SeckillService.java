package com.example.seckill.service;

import com.example.seckill.model.SeckillOrder;
import com.example.seckill.service.strategy.StockDeductStrategy;

/**
 * 秒杀业务接口。
 */
public interface SeckillService {

    /**
     * 执行秒杀（核心主流程）。
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 秒杀结果
     */
    SeckillResult seckill(long userId, long goodsId);

    /** 秒杀结果封装：给前端的明确返回。 */
    class SeckillResult {
        private final boolean success;
        private final String message;

        private SeckillResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static SeckillResult ok() {
            return new SeckillResult(true, "秒杀成功，订单处理中");
        }

        public static SeckillResult fail(String message) {
            return new SeckillResult(false, message);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }
}
