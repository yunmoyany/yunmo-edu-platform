package com.yunmo.edu.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.IncorrectClaimException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MissingClaimException;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * JwtUtils 单元测试:合法签发/解析、篡改签名拒绝、错误 issuer 拒绝、过期拒绝。
 *
 * <p>放在 {@code com.yunmo.edu.utils} 包下,以便使用包级可见的 {@link JwtUtils#signKey()}
 * 构造"同密钥但 issuer/时间非法"的反例令牌(模拟其它系统或攻击者伪造)。</p>
 */
class JwtUtilsTest {

    private static Map<String, Object> claims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 7);
        claims.put("username", "songjiang");
        claims.put("name", "宋江");
        return claims;
    }

    @Test
    @DisplayName("generateJwt -> parseJWT: 载荷与 issuer 均正确往返")
    void generateAndParseRoundTrip() {
        String token = JwtUtils.generateJwt(claims());
        assertNotNull(token);

        Claims parsed = JwtUtils.parseJWT(token);
        assertAll(
                () -> assertEquals(JwtUtils.ISSUER, parsed.getIssuer(), "issuer 必须是 yunmo-edu"),
                () -> assertEquals(7, parsed.get("id", Integer.class)),
                () -> assertEquals("songjiang", parsed.get("username", String.class)),
                () -> assertEquals("宋江", parsed.get("name", String.class)),
                () -> assertNotNull(parsed.getExpiration(), "必须带过期时间"),
                () -> assertNotNull(parsed.getIssuedAt(), "必须带签发时间")
        );
    }

    @Test
    @DisplayName("parseJWT: 签名被篡改的令牌必须被拒绝")
    void rejectsTamperedSignature() {
        String token = JwtUtils.generateJwt(claims());
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length, "JWT 应为 header.payload.signature 三段");

        // 篡改签名段最后一个字符(保持长度,只破坏签名值)
        char last = parts[2].charAt(parts[2].length() - 1);
        String tampered = parts[0] + "." + parts[1] + "." + parts[2].substring(0, parts[2].length() - 1)
                + (last == 'A' ? 'B' : 'A');

        assertThrows(JwtException.class, () -> JwtUtils.parseJWT(tampered));
    }

    @Test
    @DisplayName("parseJWT: 篡改载荷(id 被改)必须被拒绝")
    void rejectsTamperedPayload() {
        String token = JwtUtils.generateJwt(claims());
        String[] parts = token.split("\\.");

        // 换掉 payload 段(旧 header + 伪造 payload + 旧签名) -> 签名校验失败
        String forgedPayload = Jwts.builder()
                .addClaims(Map.of("id", 1, "username", "admin", "name", "系统管理员"))
                .setIssuer(JwtUtils.ISSUER)
                .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(SignatureAlgorithm.HS256, JwtUtils.signKey())
                .compact()
                .split("\\.")[1];

        String forged = parts[0] + "." + forgedPayload + "." + parts[2];
        assertThrows(JwtException.class, () -> JwtUtils.parseJWT(forged));
    }

    @Test
    @DisplayName("parseJWT: issuer 不匹配的令牌必须被拒绝(防跨系统令牌冒用)")
    void rejectsWrongIssuer() {
        String foreign = Jwts.builder()
                .addClaims(claims())
                .setIssuer("other-system")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(SignatureAlgorithm.HS256, JwtUtils.signKey())
                .compact();

        assertThrows(IncorrectClaimException.class, () -> JwtUtils.parseJWT(foreign));
    }

    @Test
    @DisplayName("parseJWT: 缺失 issuer 的令牌必须被拒绝")
    void rejectsMissingIssuer() {
        String noIssuer = Jwts.builder()
                .addClaims(claims())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(SignatureAlgorithm.HS256, JwtUtils.signKey())
                .compact();

        assertThrows(MissingClaimException.class, () -> JwtUtils.parseJWT(noIssuer));
    }

    @Test
    @DisplayName("parseJWT: 已过期令牌必须被拒绝")
    void rejectsExpiredToken() {
        String expired = Jwts.builder()
                .addClaims(claims())
                .setIssuer(JwtUtils.ISSUER)
                .setIssuedAt(new Date(System.currentTimeMillis() - 7_200_000L))
                .setExpiration(new Date(System.currentTimeMillis() - 3_600_000L))
                .signWith(SignatureAlgorithm.HS256, JwtUtils.signKey())
                .compact();

        assertThrows(ExpiredJwtException.class, () -> JwtUtils.parseJWT(expired));
    }

    @Test
    @DisplayName("parseJWT: 空串/非 JWT 文本必须抛异常而不是 NPE")
    void rejectsMalformedToken() {
        // jjwt 0.9.1: 空串 -> IllegalArgumentException(MalformedJwtException 的父类路径不同),
        // 非 JWT 文本 -> MalformedJwtException,两者都是 RuntimeException,
        // 调用方(TokenInterceptor)统一 catch 后返回 401。
        assertAll(
                () -> assertThrows(RuntimeException.class, () -> JwtUtils.parseJWT("")),
                () -> assertThrows(JwtException.class, () -> JwtUtils.parseJWT("not-a-jwt")),
                () -> assertThrows(RuntimeException.class, () -> JwtUtils.parseJWT(null))
        );
    }
}
