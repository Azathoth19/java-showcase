package com.example.rbac.controller;

import com.example.rbac.common.Result;
import com.example.rbac.mapper.UserMapper;
import com.example.rbac.model.User;
import com.example.rbac.util.JwtUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录接口（RESTful：POST /api/auth/login）。
 * 登录成功后签发 JWT，前端后续请求带上这个 token。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserMapper userMapper;

    public AuthController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody LoginRequest req) {
        User user = userMapper.findByUsername(req.getUsername());
        // 生产环境：密码用 BCryptPasswordEncoder 校验，这里演示用明文比对
        if (user == null || !user.getPassword().equals(req.getPassword())) {
            return Result.fail(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            return Result.fail(403, "账号已停用");
        }
        String token = JwtUtil.generate(user.getId(), user.getUsername());
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.ok(data);
    }

    /** 登录请求体。 */
    static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}
