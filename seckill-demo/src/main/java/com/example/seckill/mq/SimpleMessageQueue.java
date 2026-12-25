package com.example.seckill.mq;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

/**
 * 消息队列（内存版，用于削峰）。
 *
 * 【问题】秒杀请求如果同步处理「扣库存 + 建订单 + 支付」，接口会非常慢，
 * 大量请求堆积，线程资源耗尽，甚至拖垮整个服务。
 *
 * 【方案】削峰填谷：
 *   1) 秒杀请求先「预扣库存」，成功后把「下单任务」扔进消息队列，立刻返回「排队中」；
 *   2) 后端消费者按自己能承受的速度，从队列里取任务、慢慢落库建订单。
 *   这样瞬时高峰被「队列」缓冲，DB 压力被摊平到一段时间里。
 *
 * 【生产环境怎么做】
 *   这里用 JVM 内的 LinkedBlockingQueue + 线程池实现，方便你【没有装 RabbitMQ 也能跑通看懂】。
 *   生产环境应替换为 RabbitMQ / Kafka（保证消息不丢、可重试、可水平扩展），
 *   项目里已通过「接口抽象」留好替换口，见 MqProducer / OrderConsumer。
 */
public class SimpleMessageQueue {

    private final LinkedBlockingQueue<String> queue = new LinkedBlockingQueue<>(10000); // 队列容量 1 万
    private final ExecutorService consumerPool = Executors.newFixedThreadPool(4);       // 4 个消费者线程

    private volatile Consumer<String> handler; // 消费者回调：真正「建订单」的逻辑

    /** 生产者：把消息放入队列。队列满时抛异常，避免无限堆积拖垮内存。 */
    public boolean publish(String message) {
        return queue.offer(message); // offer 不阻塞，满了返回 false
    }

    /** 启动消费者：注册处理函数并开始消费。 */
    public void start(Consumer<String> handler) {
        this.handler = handler;
        for (int i = 0; i < 4; i++) {
            consumerPool.submit(() -> {
                while (true) {
                    try {
                        String message = queue.take(); // 阻塞等待消息
                        if (this.handler != null) {
                            this.handler.accept(message); // 交给订单服务处理
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception e) {
                        // 生产环境：消息处理失败要进入重试/死信队列，这里只记录
                        e.printStackTrace();
                    }
                }
            });
        }
    }
}
