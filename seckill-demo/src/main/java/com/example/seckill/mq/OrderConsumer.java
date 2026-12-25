package com.example.seckill.mq;

import com.example.seckill.dao.OrderDao;
import com.example.seckill.model.SeckillOrder;
import org.springframework.stereotype.Component;

/**
 * 订单消费者：真正「落库建订单」的地方。
 * 被消息队列按固定速率调用，实现对数据库的削峰。
 *
 * ★ 这里展示了「异步下单」的完整闭环：
 *   请求线程（快）：预扣库存 → 发消息 → 返回「排队中」
 *   消费线程（慢）：收消息 → 建订单落库
 */
@Component
public class OrderConsumer {

    private final OrderDao orderDao;

    public OrderConsumer(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    /**
     * 消费下单消息。
     * @param orderJson 订单 JSON（真实项目里用 Jackson 反序列化，这里简化为直接构造）
     */
    public void onMessage(String orderJson, SeckillOrder order) {
        // 数据库唯一索引 uk_user_goods 兜底：同一用户同一商品重复消息只会插入一次，
        // 第二次插入会因为唯一索引冲突而失败，天然幂等。
        orderDao.insertOrder(order);
    }
}
