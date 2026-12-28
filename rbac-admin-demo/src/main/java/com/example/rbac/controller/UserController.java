package com.example.rbac.controller;

import com.example.rbac.auth.RequiresPermission;
import com.example.rbac.common.Result;
import com.example.rbac.mapper.UserMapper;
import com.example.rbac.model.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理接口。
 *
 * ★ 演示「接口级权限校验」：
 *   方法上标 @RequiresPermission("system:user:list")，
 *   只有拥有该权限的用户（如管理员）才能访问，否则拦截器返回 403。
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping("/list")
    @RequiresPermission("system:user:list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        int offset = (page - 1) * size;
        List<User> users = userMapper.selectPage(offset, size);
        long total = userMapper.count();

        Map<String, Object> data = new HashMap<>();
        data.put("list", users);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);
        return Result.ok(data);
    }
}
