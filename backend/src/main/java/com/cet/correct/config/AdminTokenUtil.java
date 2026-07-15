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
            if (!JWTUtil.verify(token, signer)) return false;
            JWT jwt = JWT.of(token);
            return jwt.validate(0) && "admin".equals(String.valueOf(jwt.getPayload("role")));
        } catch (Exception e) {
            return false;
        }
    }

    public long getExpireSeconds() {
        return (long) expireHours * 3600;
    }
}
