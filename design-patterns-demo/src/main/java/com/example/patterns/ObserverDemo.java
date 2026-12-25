package com.example.patterns;

import java.util.ArrayList;
import java.util.List;

/**
 * 观察者模式（Observer Pattern）
 *
 * 【我发现的问题】
 *   用户下单后，要「发短信、发邮件、减库存、记日志」，
 *   如果把这些都写死在订单服务里，每加一个动作就要改订单服务，职责越来越重。
 *
 * 【我的方案】
 *   订单服务只负责「通知」，具体谁收到通知做什么由观察者自己决定。
 *   订单服务（被观察者）与各动作（观察者）解耦。
 *
 * 【现实应用】
 *   Spring 的事件机制（ApplicationEvent）、消息队列的发布订阅，都是这个思想。
 */
public class ObserverDemo {

    // 观察者接口：所有「订阅者」都要实现它
    interface OrderListener {
        void onOrderCreated(String orderNo);
    }

    // 被观察者：订单服务
    static class OrderService {
        private final List<OrderListener> listeners = new ArrayList<>();

        // 注册观察者
        void addListener(OrderListener listener) { listeners.add(listener); }

        // 下单成功 → 通知所有观察者
        void createOrder(String orderNo) {
            System.out.println("订单 " + orderNo + " 创建成功，开始通知订阅者...");
            for (OrderListener l : listeners) {
                l.onOrderCreated(orderNo);
            }
        }
    }

    public static void main(String[] args) {
        OrderService orderService = new OrderService();

        // 三个不同的观察者，各自干各自的事，互不影响
        orderService.addListener(orderNo -> System.out.println("[短信] 给用户发下单成功短信：" + orderNo));
        orderService.addListener(orderNo -> System.out.println("[库存] 扣减库存"));
        orderService.addListener(orderNo -> System.out.println("[日志] 记录下单日志"));

        orderService.createOrder("SO20240101001");
    }
}
