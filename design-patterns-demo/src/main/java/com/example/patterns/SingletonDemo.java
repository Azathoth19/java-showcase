package com.example.patterns;

/**
 * 单例模式（Singleton Pattern）
 *
 * 【我发现的问题】
 *   限流器、数据库连接池、配置对象这类「全局只需要一个」的东西，
 *   如果每次 new 一个，会浪费资源，而且状态不一致。
 *
 * 【我的方案】
 *   让类自己保证「全局只有一个实例」，对外提供一个获取实例的入口。
 *
 * 【关键知识点（面试必问）：双重检查锁 + volatile】
 *   - volatile：禁止 JVM 指令重排。否则可能出现「instance 已非 null，
 *     但对象还没初始化完」就被别的线程拿到，导致空指针。
 *   - 双重检查：第一次判空避免每次都加锁（性能），第二次判空避免重复创建（正确性）。
 *   - synchronized：只锁住创建实例那段临界区。
 */
public class SingletonDemo {

    // volatile：保证多线程下 instance 的可见性和有序性
    private static volatile SingletonDemo instance;

    // 构造方法私有化：不让外面 new
    private SingletonDemo() {
        System.out.println("创建了一个限流器实例（这里只应该打印一次）");
    }

    // 对外唯一的获取入口（双重检查锁）
    public static SingletonDemo getInstance() {
        if (instance == null) {              // 第一次检查：已经有实例就直接返回，不用加锁
            synchronized (SingletonDemo.class) {
                if (instance == null) {      // 第二次检查：防止两个线程同时过了第一层
                    instance = new SingletonDemo();
                }
            }
        }
        return instance;
    }

    public void doSomething() {
        System.out.println("限流器工作：放行一个请求");
    }

    public static void main(String[] args) {
        // 模拟 5 个线程同时拿实例：构造函数只会执行一次
        for (int i = 0; i < 5; i++) {
            new Thread(() -> SingletonDemo.getInstance().doSomething()).start();
        }
    }
}
