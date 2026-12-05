package com.yunmo.edu.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

/**
 * JWT 令牌工具类（基于 HS256 无状态签发与验签）
 */
public class JwtUtils {

    private static final String DEFAULT_SIGN_KEY = "WXVuTW9FZHVQbGF0Zm9ybVNlY3JldEtleTIwMjY=";
    private static final String SIGN_KEY = System.getenv().getOrDefault("YUNMO_JWT_SECRET", DEFAULT_SIGN_KEY);
    private static final Long EXPIRE_MS = 43200000L; // 12 小时

    /**
     * 生成 JWT 令牌
     */
    public static String generateJwt(Map<String, Object> claims) {
        return Jwts.builder()
                .addClaims(claims)
                .signWith(SignatureAlgorithm.HS256, SIGN_KEY)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_MS))
                .compact();
    }

    /**
     * 解析并校验 JWT 令牌
     */
    public static Claims parseJWT(String jwt) {
        return Jwts.parser()
                .setSigningKey(SIGN_KEY)
                .parseClaimsJws(jwt)
                .getBody();
    }
}
