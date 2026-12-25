package com.example.seckill.mq;

import org.springframework.stereotype.Component;

/**
 * 内存队列实现（学习/演示版）。
 * 生产环境替换为 RabbitMQ / Kafka，接口不变。
 */
@Component
public class SimpleMqProducer implements MqProducer {

    private final SimpleMessageQueue queue;

    public SimpleMqProducer(SimpleMessageQueue queue) {
        this.queue = queue;
    }

    @Override
    public boolean sendOrderMessage(String message) {
        return queue.publish(message);
    }
}
