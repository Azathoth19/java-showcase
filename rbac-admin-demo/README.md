# RBAC 权限后台（精简版）

> 一个用于「学习 + 面试展示」的 Java 项目，聚焦 **RBAC 权限模型、JWT 鉴权、接口级权限校验** 三大核心点，RuoYi / mall 风格。

---

## 一、这个项目解决什么问题

后台系统里，不同用户能看的菜单、能做的操作不一样。如果给每个用户写一堆 `if(user==admin)` 判断，权限一变就要改代码，无法维护。

**解决方案：RBAC（基于角色的访问控制）** —— 把权限挂在角色上，再把角色分给用户：
```
用户 ──多对多──> 角色 ──多对多──> 菜单/权限
```

## 二、核心链路

```
① 登录：POST /api/auth/login → 校验账号密码 → 签发 JWT
② 请求：携带 Authorization: Bearer <token>
③ 拦截器：校验 JWT（签名 + 过期）→ 解析 userId
④ 权限校验：查该用户的权限标识集合 → 比对 @RequiresPermission 要求的权限
⑤ 通过 → 进入 Controller；失败 → 401 / 403
```

## 三、代码目录（按阅读顺序）

| 顺序 | 文件 | 讲什么 |
|---|---|---|
| 1 | `sql/schema.sql` | RBAC 5 张表设计 + 种子数据 |
| 2 | `mapper/MenuMapper.java` | 三表 JOIN 查权限标识（RBAC 核心 SQL） |
| 3 | `auth/AuthInterceptor.java` | 鉴权 + 接口权限校验 |
| 4 | `util/JwtUtil.java` | 手写 JWT（原理讲解） |
| 5 | `controller/AuthController.java` | 登录签发 token |
| 6 | `controller/UserController.java` | 分页 + @RequiresPermission 演示 |
| 7 | `common/` | 统一返回结构 + 全局异常处理 |

## 四、怎么验证

1. 执行 `sql/schema.sql` 建表 + 灌种子数据（admin / 123456）
2. `POST /api/auth/login` 登录，拿到 token
3. `GET /api/user/list` 带 token → 200 成功
4. 去掉 token 再请求 → 401；换一个没有 `system:user:list` 权限的用户 → 403

## 五、面试可讲的点

- **RBAC 模型**：为什么用 5 张表（用户/角色/菜单 + 两张关联表），多对多如何拆解
- **JWT 原理**：三段式结构、HMAC 签名防篡改、过期时间控制
- **接口权限**：注解 + 拦截器实现「方法级权限控制」，而不是在每个方法里写 if
- **分页**：LIMIT 分页的写法、深分页的优化思路
- **密码安全**：生产环境用 BCrypt 而非明文存储
