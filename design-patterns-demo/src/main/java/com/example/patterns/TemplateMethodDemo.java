package com.example.patterns;

/**
 * 模板方法模式（Template Method Pattern）
 *
 * 【我发现的问题】
 *   微信支付、支付宝支付的流程几乎一样：校验参数 → 扣款 → 回调通知，
 *   但「扣款」这一步各家实现不同。如果各写各的，重复代码一大堆。
 *
 * 【我的方案】
 *   父类定义「固定的流程骨架」（模板方法，final 防止被改），
 *   把「不同的步骤」抽象成方法留给子类实现。骨架复用，差异填空。
 *
 * 【好处】
 *   - 复用：公共流程只写一遍
 *   - 约束：子类不能打乱流程顺序（模板方法用 final 锁死）
 */
public class TemplateMethodDemo {

    // 抽象父类：定义支付流程骨架
    static abstract class AbstractPayment {
        // 模板方法：整个流程的固定顺序（final = 不允许子类改）
        public final void pay() {
            validate();   // 1. 校验参数（公共步骤）
            deduct();     // 2. 扣款（各渠道不同，留给子类）
            notifyCallback(); // 3. 回调通知（公共步骤）
        }

        private void validate() { System.out.println("校验支付参数"); }
        private void notifyCallback() { System.out.println("回调通知商户\n"); }

        // 抽象方法：子类各自实现「怎么扣款」
        protected abstract void deduct();
    }

    static class WeChatPayment extends AbstractPayment {
        protected void deduct() { System.out.println("走微信渠道扣款"); }
    }

    static class AlipayPayment extends AbstractPayment {
        protected void deduct() { System.out.println("走支付宝渠道扣款"); }
    }

    public static void main(String[] args) {
        new WeChatPayment().pay();
        new AlipayPayment().pay();
    }
}
