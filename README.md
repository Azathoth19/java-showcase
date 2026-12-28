# Java 作品集（学习 + 展示 + 简历素材）

> 本文件夹为你（**Java 基础较泛、想系统展示「发现问题 → 理解问题 → 解释问题 → 解决问题」能力**）量身准备的成套素材。
> 每个项目都能**直接打开阅读、能讲给面试官听、能写进简历**。

---

## 一、目录结构（怎么找文件）

```
java-showcase/
├── README.md                      ← 你现在看的这份：总入口
│
├── seckill-demo/                  ← ★ 项目一：高并发秒杀系统（核心代码 + Docker + CI/CD）
│   ├── README.md                  ← 背景 / 架构 / 怎么跑 / 简历对应点
│   ├── pom.xml                    ← Maven 依赖（Spring Boot + MySQL + Redis + RabbitMQ）
│   ├── Dockerfile                 ← 多阶段构建镜像
│   ├── docker-compose.yml         ← 一键启动 MySQL+Redis+RabbitMQ+App
│   ├── sql/schema.sql             ← 数据库设计（含索引、乐观锁字段）
│   ├── src/main/resources/application.yml  ← 环境变量驱动的配置
│   └── src/main/java/com/example/seckill/  # 控制器/业务/DAO/缓存/锁/限流/MQ
│
├── rbac-admin-demo/               ← ★ 项目二：RBAC 权限后台（RuoYi/mall 风格精简版）
│   ├── README.md                  ← RBAC 模型 / JWT 鉴权 / 怎么验证
│   ├── pom.xml
│   ├── sql/schema.sql             ← RBAC 5 张表 + 种子数据
│   └── src/main/java/com/example/rbac/     # 登录/拦截器/JWT/分页/异常处理
│
├── design-patterns-demo/          ← ★ 项目三：设计模式精读（对应岗位2“设计模式/面向对象”）
│   └── src/main/java/com/example/patterns/  # 单例/工厂/策略/观察者/模板方法
│
├── docs/
│   ├── 项目解读.html               ← ★ 可视化文档：双击浏览器打开（架构图+代码讲解）
│   └── 项目解读.md                 ← 纯文本版
│
├── _config.yml                    ← ★ 博客站点配置（GitHub Pages + Jekyll）
├── index.md                       ← ★ 博客首页（自动列出文章）
├── _posts/                        ← ★ 3 篇博客文章（Jekyll 格式，自动生成博客网站）
│   ├── 2024-01-01-乐观锁与悲观锁.md
│   ├── 2024-01-02-缓存穿透击穿雪崩.md
│   └── 2024-01-03-消息队列削峰.md
│
├── .github/workflows/ci.yml       ← GitHub Actions 持续集成
│
└── （以下 3 个文件仅存本机，已排除、不会上传到 GitHub）
    ├── 简历映射与话术.md           ← 哪些能写进简历 + 怎么写（求职材料）
    ├── 简历模板.docx               ← 简历 Word 模板（含照片位）
    └── build-resume.ps1            ← 简历 docx 的生成脚本
```

---

## 二、推荐阅读 / 学习顺序

1. 双击打开 **`docs/项目解读.html`**，看「问题 → 方案 → 架构图」，建立整体认知
2. 读 **`seckill-demo/`**：`README → sql/schema.sql → service/impl → dao → cache → mq`
3. 读 **`rbac-admin-demo/`**：`README → sql/schema.sql → mapper/MenuMapper → auth/AuthInterceptor`
4. 跑 **`design-patterns-demo/`** 的 5 个模式示例
5. 读 **`_posts/`** 3 篇博客，作为「技术文档沉淀」的产出
6. 看 **`简历映射与话术.md`**，把「看懂 + 做过的」翻译成简历语言

---

## 三、三个项目（全部已生成代码）

| 项目 | 对应岗位要求 | 形态 |
|---|---|---|
| ① 高并发秒杀系统 | Redis / MySQL / MQ / RESTful / 高并发 / Docker / CI-CD | ✅ 代码 + Docker + CI/CD |
| ② RBAC 权限后台 | 岗位2「熟悉主流框架、熟悉开源框架」 | ✅ 代码（RuoYi/mall 风格精简版） |
| ③ 设计模式精读 | 岗位2「设计模式、面向对象」 | ✅ 代码（5 个可运行示例） |

---

## 四、怎么打开（重要）

- **简历 Word**：桌面的 `简历模板.docx`（或本目录同名文件），双击用 Word 打开，右侧有照片框，点击后可直接插入你的照片（此文件不随仓库上传）
- **HTML 可视化文档**：双击 `docs/项目解读.html`，浏览器打开，无需联网
- **Markdown**：VS Code / Typora / 记事本
- **Java 代码**：用 IDEA 打开对应项目文件夹，代码注释写满「为什么这么设计」

---

## 五、怎么上传 GitHub

本目录已 `git init` 并完成首次提交。推送到 GitHub 只需：

```bash
git config user.name "Azathoth19"
git config user.email "aza.c.1819@gmail.com"
git branch -M main
git remote add origin https://github.com/Azathoth19/java-showcase.git
git push -u origin main
```

> 注意：`简历模板.docx` 和 `build-resume.ps1` 已被 `.gitignore` 排除（含个人信息/本机绝对路径），不会上传。

推送后，开启博客网站（GitHub Pages）：

1. 打开 GitHub 仓库 → **Settings → Pages**；
2. **Source** 选 `main` 分支、目录选 `/ (root)`，保存；
3. 等 1-2 分钟，访问 `https://Azathoth19.github.io/java-showcase/` 就是你的博客了。

以后写新文章：在 `_posts/` 下新建 `日期-英文标题.md`，开头照抄现有文章的 `---` 头（改 title/date/tags）即可。
