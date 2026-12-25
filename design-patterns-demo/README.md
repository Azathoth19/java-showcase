# 设计模式精读（Java）

> 直接对应岗位 2「熟悉常用设计模式，了解面向对象编程」。
> 每个模式一个独立文件，自带 `main` 方法可直接运行，注释里写清了「问题 → 模式 → 代码 → 为什么」。

## 五个模式速览

| 模式 | 文件 | 一句话作用 | 现实场景 |
|---|---|---|---|
| 单例 | `SingletonDemo.java` | 全局只有一个实例 | 限流器、连接池、配置类 |
| 工厂 | `FactoryDemo.java` | 把「创建对象」封装起来 | 支付渠道、消息队列创建 |
| 策略 | `StrategyDemo.java` | 算法/方案可替换 | 折扣、扣库存方案（呼应秒杀项目） |
| 观察者 | `ObserverDemo.java` | 一对多通知 | 下单后发短信/邮件/减库存 |
| 模板方法 | `TemplateMethodDemo.java` | 固定流程骨架、子类填空 | 支付流程（校验→扣款→回调） |

## 怎么运行

用 IDEA 打开任意文件，直接运行 `main` 方法即可；或命令行：
```bash
javac -d out src/main/java/com/example/patterns/*.java
java -cp out com.example.patterns.SingletonDemo
```

## 面试怎么讲

每个文件的注释都按「**我发现的问题 → 我为什么这么设计 → 这样设计的好处**」组织，
照着念即可复述给面试官。重点讲：**单例的双重检查锁 + volatile**、**策略模式消除 if-else**、**模板方法复用骨架**。
