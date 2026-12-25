package com.example.patterns;

/**
 * 工厂模式（Factory Pattern）
 *
 * 【我发现的问题】
 *   业务里到处写 new WeChatPay()、new Alipay()，一旦创建逻辑变复杂
 *   （比如要初始化配置、要按环境选择），这些 new 就散落在各处，改一处要改几十处。
 *
 * 【我的方案】
 *   把「创建对象」的逻辑收敛到一个工厂类里，调用方只跟工厂打交道，不关心具体怎么创建。
 *
 * 【好处】
 *   - 解耦：调用方不依赖具体实现类，只依赖接口
 *   - 集中管理：创建逻辑变了只改工厂一处
 */
public class FactoryDemo {

    // 1. 抽象产品：支付渠道
    interface PayChannel {
        void pay(int amount);
    }

    // 2. 具体产品
    static class WeChatPay implements PayChannel {
        public void pay(int amount) {
            System.out.println("微信支付 " + amount + " 元");
        }
    }

    static class Alipay implements PayChannel {
        public void pay(int amount) {
            System.out.println("支付宝支付 " + amount + " 元");
        }
    }

    // 3. 工厂：根据参数创建对应的支付渠道
    static class PayFactory {
        public static PayChannel create(String channel) {
            switch (channel) {
                case "wechat":  return new WeChatPay();
                case "alipay":  return new Alipay();
                default:        throw new IllegalArgumentException("不支持的支付渠道: " + channel);
            }
        }
    }

    public static void main(String[] args) {
        // 调用方只认识 PayChannel 接口 + 工厂，不关心内部是微信还是支付宝
        PayChannel channel = PayFactory.create("wechat");
        channel.pay(100);
    }
}
