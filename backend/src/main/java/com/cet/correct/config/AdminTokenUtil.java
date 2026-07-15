package com.cet.correct.config;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * 管理端 Token 工具
 */
@Component
public class AdminTokenUtil {

    @Value("${admin.token-secret:cet-admin-token-secret-2026-strong!!}")
    private String secret;

    @Value("${admin.token-expire-hours:8}")
    private int expireHours;

    public String generateToken() {
        JWTSigner signer = JWTSignerUtil.hs256(secret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date exp = new Date(now.getTime() + (long) expireHours * 3600 * 1000);
        return JWT.create()
                .setPayload("role", "admin")
                .setIssuedAt(now)
                .setExpiresAt(exp)
                .sign(signer);
    }

    public boolean verify(String token) {
        try {
            if (token == null || token.isEmpty()) return false;
            JWTSigner signer = JWTSignerUtil.hs256(secret.getBytes(StandardCharsets.UTF_8));
            if (!JWTUtil.verify(token, signer)) {
                System.err.println("JWT 签名验证失败！可能是 Secret 密钥不一致。当前使用的 secret 为: " + secret);
                return false;
            }
            JWT jwt = JWT.of(token).setSigner(signer);

            // 允许 120 秒的时间偏差
            if (!jwt.validate(120)) {
                System.err.println("JWT 时间校验失效！当前时间：" + new Date() + "，Token 签发时间：" + jwt.getPayload("iat") + "，过期时间：" + jwt.getPayload("exp"));
                return false;
            }

            return "admin".equals(String.valueOf(jwt.getPayload("role")));
        } catch (Exception e) {
            e.printStackTrace(); // 这行非常关键！把异常打印出来，控制台就不会一片死寂了
            return false;
        }
    }

    public long getExpireSeconds() {
        return (long) expireHours * 3600;
    }
}
