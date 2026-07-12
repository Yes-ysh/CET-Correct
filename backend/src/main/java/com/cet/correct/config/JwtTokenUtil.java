package com.cet.correct.config;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenUtil {

    @Value("${jwt.secret:cet-correct-secret-key-2026-strong-enough-32bytes!!}")
    private String secret;

    private static final long EXPIRE_MS = 7L * 24 * 60 * 60 * 1000;

    public String generateToken(Long userId) {
        JWTSigner signer = JWTSignerUtil.hs256(secret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date exp = new Date(now.getTime() + EXPIRE_MS);
        return JWT.create()
                .setPayload("uid", userId)
                .setIssuedAt(now)
                .setExpiresAt(exp)
                .sign(signer);
    }

    public Long parseUserId(String token) {
        try {
            if (token == null || token.isEmpty()) return null;
            JWTSigner signer = JWTSignerUtil.hs256(secret.getBytes(StandardCharsets.UTF_8));
            if (!JWTUtil.verify(token, signer)) return null;
            JWT jwt = JWT.of(token);
            if (jwt.validate(0)) {
                Object uid = jwt.getPayload("uid");
                if (uid != null) {
                    if (uid instanceof Number) return ((Number) uid).longValue();
                    return Long.valueOf(uid.toString());
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public long getExpireSeconds() {
        return EXPIRE_MS / 1000;
    }
}
