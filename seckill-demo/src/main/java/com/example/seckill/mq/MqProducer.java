package com.example.seckill.mq;

/**
 * 消息生产者接口。
 *
 * ★ 这体现了「面向接口编程」：上层业务只依赖 MqProducer 接口，
 * 不关心底层是内存队列还是 RabbitMQ / Kafka。
 * 将来要换成 RabbitMQ，只需要新增一个 RabbitMqProducer 实现类，业务代码一行不改。
 * （这也是「开闭原则 OCP」的体现：对扩展开放，对修改关闭。）
 */
public interface MqProducer {

    /**
     * 发送「创建订单」消息。
     * @param message 消息体（通常是 JSON：{userId, goodsId, goodsName, price}）
     * @return true=发送成功，false=失败
     */
    boolean sendOrderMessage(String message);
}
