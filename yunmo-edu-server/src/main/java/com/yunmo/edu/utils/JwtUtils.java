package com.yunmo.edu.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.Map;

/**
 * JWT 令牌工具类(基于 HS256 无状态签发与验签)
 *
 * 【职责】登录成功时签发 token({@link #generateJwt(Map)}),每次请求由 TokenInterceptor 调
 *         {@link #parseJWT(String)} 验签并解析出操作人信息。
 * 【加固点】
 *   1. 签发时写入 issuer = {@code yunmo-edu}({@link #ISSUER}),验签时用 requireIssuer 强制校验;
 *      —— 防止把"其它系统用同一密钥签发的令牌"拿来冒用本平台(令牌混淆/重放跨系统);
 *   2. 密钥优先取环境变量 YUNMO_JWT_SECRET;未配置时退回开发默认密钥并打 WARN 告警,
 *      提醒生产环境必须注入独立密钥(否则任何人都能按公开源码里的默认值伪造 token);
 *   3. 同时校验过期时间(jjwt 内置),过期令牌直接抛异常 → 拦截器返回 401。
 */
public class JwtUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);

    /** 令牌签发者标识:签发时写入,验签时强制校验 */
    public static final String ISSUER = "yunmo-edu";

    /** 开发环境默认密钥(公开仓库可见,仅用于本地调试) */
    private static final String DEFAULT_SIGN_KEY = "WXVuTW9FZHVQbGF0Zm9ybVNlY3JldEtleTIwMjY=";
    /** 环境变量名:生产环境应通过它注入真实密钥 */
    private static final String SECRET_ENV_NAME = "YUNMO_JWT_SECRET";
    /** token 有效期:12 小时 */
    private static final Long EXPIRE_MS = 43200000L;

    private static final String SIGN_KEY = resolveSignKey();

    /**
     * 解析签名密钥:环境变量优先,缺省用开发默认值并告警
     */
    private static String resolveSignKey() {
        String env = System.getenv(SECRET_ENV_NAME);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        log.warn("未配置环境变量 {}，正在使用开发默认 JWT 密钥（仅限本地调试，生产环境必须注入独立密钥）",
                SECRET_ENV_NAME);
        return DEFAULT_SIGN_KEY;
    }

    /**
     * 仅供同包单元测试构造"非法/过期令牌"反例使用,业务代码请勿调用
     */
    static String signKey() {
        return SIGN_KEY;
    }

    /**
     * 生成 JWT 令牌
     *
     * @param claims 业务载荷(本合同项目使用 id / username / name)
     * @return 已签名(HS256)、带 issuer 与过期时间的 JWT 字符串
     */
    public static String generateJwt(Map<String, Object> claims) {
        Date now = new Date();
        return Jwts.builder()
                // 载荷
                .addClaims(claims)
                // 签发者:验签时强制比对,防止跨系统令牌混用
                .setIssuer(ISSUER)
                // 签发时间 / 过期时间
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + EXPIRE_MS))
                .signWith(SignatureAlgorithm.HS256, SIGN_KEY)
                .compact();
    }

    /**
     * 解析并校验 JWT 令牌
     *
     * 【校验项】签名正确 + 未过期 + issuer 必须是 yunmo-edu(缺 issuer 或 issuer 不符都会抛异常)
     *
     * @param jwt 请求头 token 里的令牌
     * @return 载荷 Claims
     * @throws io.jsonwebtoken.JwtException 签名/过期/issuer 任一校验失败
     */
    public static Claims parseJWT(String jwt) {
        return Jwts.parser()
                .requireIssuer(ISSUER)
                .setSigningKey(SIGN_KEY)
                .parseClaimsJws(jwt)
                .getBody();
    }
}
