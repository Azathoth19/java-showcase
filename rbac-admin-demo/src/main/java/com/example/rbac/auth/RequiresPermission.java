package com.example.rbac.auth;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口权限注解。
 *
 * 用法：在 Controller 方法上标注需要的权限标识，例如
 *   @RequiresPermission("system:user:list")
 * 拦截器会校验当前登录用户是否拥有该权限，没有则返回 403。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermission {

    /** 权限标识，如 system:user:list。 */
    String value();
}
