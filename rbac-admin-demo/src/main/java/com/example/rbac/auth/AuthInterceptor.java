package com.example.rbac.auth;

import com.example.rbac.mapper.MenuMapper;
import com.example.rbac.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 登录鉴权 + 接口权限校验拦截器。
 *
 * 请求进来后，依次做三件事（体现「发现问题 → 解决」）：
 *   1. 从请求头取 token，没有 → 401 未登录
 *   2. 校验并解析 JWT，非法/过期 → 401
 *   3. 如果目标方法标了 @RequiresPermission，查用户权限并比对，没有 → 403 无权限
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final MenuMapper menuMapper;

    public AuthInterceptor(MenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 非 Controller 方法（如静态资源）直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 1. 取 token（规范：Authorization: Bearer <token>）
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            reject(response, 401, "未登录或缺少 token");
            return false;
        }

        // 2. 校验并解析 JWT
        long userId;
        try {
            userId = JwtUtil.parseUserId(auth.substring("Bearer ".length()));
        } catch (Exception e) {
            reject(response, 401, e.getMessage());
            return false;
        }

        // 3. 接口级权限校验（只有标了 @RequiresPermission 才校验）
        HandlerMethod method = (HandlerMethod) handler;
        RequiresPermission requires = method.getMethodAnnotation(RequiresPermission.class);
        if (requires != null) {
            List<String> perms = menuMapper.selectPermsByUserId(userId);
            if (!perms.contains(requires.value())) {
                reject(response, 403, "无权限访问该接口");
                return false;
            }
        }
        return true;
    }

    /** 直接向响应写出 JSON 错误信息。 */
    private void reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        String body = "{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}";
        response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
    }
}
