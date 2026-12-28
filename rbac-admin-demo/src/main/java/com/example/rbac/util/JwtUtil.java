package com.example.rbac.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * JWT 工具（手写实现，展示对 JWT 原理的理解）。
 *
 * 【JWT 是什么】三段式字符串：header.payload.signature，用「.」分隔。
 *   - header：算法信息（HS256）
 *   - payload：业务数据（userId、过期时间 exp）
 *   - signature：用密钥对前两段做 HMAC-SHA256 签名，防止被篡改
 *
 * 【为什么能防伪造】客户端可以解出 payload 看到内容，但改不了——
 *   一旦改了 payload，signature 就对不上，服务端校验会失败。
 *
 * 说明：生产环境建议用成熟库（如 jjwt / java-jwt），这里手写是为了讲清原理。
 */
public class JwtUtil {

    /** 签名密钥（生产环境必须放配置中心/环境变量，不能写死）。 */
    private static final String SECRET = "rbac-demo-secret-change-in-production";
    /** 有效期 30 分钟。 */
    private static final long EXPIRE_MS = 30 * 60 * 1000L;

    /** 生成 token。 */
    public static String generate(long userId, String username) {
        long exp = System.currentTimeMillis() + EXPIRE_MS;
        String header = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = b64("{\"userId\":" + userId + ",\"username\":\"" + username + "\",\"exp\":" + exp + "}");
        String signature = b64(hmac(header + "." + payload, SECRET));
        return header + "." + payload + "." + signature;
    }

    /**
     * 校验并解析出 userId（校验签名 + 校验过期时间）。
     * 不合法会抛异常，由调用方捕获后返回 401。
     */
    public static long parseUserId(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("JWT 格式错误");
        }
        // 1. 校验签名：用同样的密钥重算，比对是否一致
        String expected = b64(hmac(parts[0] + "." + parts[1], SECRET));
        if (!expected.equals(parts[2])) {
            throw new IllegalArgumentException("JWT 签名校验失败");
        }
        // 2. 解码 payload 并校验过期时间
        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = Long.parseLong(extract(payloadJson, "exp"));
        if (System.currentTimeMillis() > exp) {
            throw new IllegalArgumentException("JWT 已过期");
        }
        return Long.parseLong(extract(payloadJson, "userId"));
    }

    /** 简易地从 JSON 里提取字段值（演示用；生产用 Jackson 反序列化）。 */
    private static String extract(String json, String key) {
        int i = json.indexOf("\"" + key + "\"");
        int colon = json.indexOf(':', i);
        int start = colon + 1;
        int end = json.indexOf(',', start);
        if (end < 0) { end = json.indexOf('}', start); }
        String v = json.substring(start, end).trim();
        if (v.startsWith("\"")) { v = v.substring(1, v.length() - 1); }
        return v;
    }

    /** Base64 URL 编码（无 padding，符合 JWT 规范）。 */
    private static String b64(String s) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    /** HMAC-SHA256 签名。 */
    private static byte[] hmac(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException("HMAC 计算失败", e);
        }
    }
}
