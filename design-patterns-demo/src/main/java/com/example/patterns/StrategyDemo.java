package com.example.patterns;

/**
 * 策略模式（Strategy Pattern）
 *
 * 【我发现的问题】
 *   算折扣时写满 if-else：if(vip)打8折 else if(superVip)打7折 else ...
 *   每加一种会员等级，就要改这段 if-else，违反「开闭原则」，代码越来越难维护。
 *
 * 【我的方案】
 *   把「不同的折扣算法」各自封装成策略类，通过一个上下文按需选择。
 *   新增一种折扣 = 新增一个策略类，不动原有代码。
 *
 * 【这个模式和秒杀项目的关系】
 *   秒杀项目里「扣库存」也有两种策略：Redis 预扣 / MySQL 乐观锁，
 *   就是用它来消除 if-else 的，面试时可以一起讲，体现「学以致用」。
 */
public class StrategyDemo {

    // 1. 策略接口
    interface DiscountStrategy {
        double discount(double price);
    }

    // 2. 具体策略
    static class NormalStrategy implements DiscountStrategy {
        public double discount(double price) { return price; }               // 不打折
    }

    static class VipStrategy implements DiscountStrategy {
        public double discount(double price) { return price * 0.8; }         // 8 折
    }

    static class SuperVipStrategy implements DiscountStrategy {
        public double discount(double price) { return price * 0.7; }         // 7 折
    }

    // 3. 上下文：持有一个策略，调用时执行
    static class PriceCalculator {
        private final DiscountStrategy strategy;
        PriceCalculator(DiscountStrategy strategy) { this.strategy = strategy; }
        double calc(double price) { return strategy.discount(price); }
    }

    public static void main(String[] args) {
        double price = 100;
        System.out.println("普通用户：" + new PriceCalculator(new NormalStrategy()).calc(price));
        System.out.println("VIP用户： " + new PriceCalculator(new VipStrategy()).calc(price));
        System.out.println("超级VIP： " + new PriceCalculator(new SuperVipStrategy()).calc(price));
        // 以后加「黑金会员」只需新增一个类，不动已有代码
    }
}
