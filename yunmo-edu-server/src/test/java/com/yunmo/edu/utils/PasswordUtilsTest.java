package com.yunmo.edu.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PasswordUtils 单元测试:PBKDF2 哈希、随机盐、老明文兼容、非法输入。
 *
 * <p>纯 JDK 静态工具类,不依赖 Spring 容器与 MySQL。</p>
 */
class PasswordUtilsTest {

    @Test
    @DisplayName("encode: 生成 pbkdf2 哈希串,格式为 pbkdf2$sha256$iterations$salt$hash")
    void encodeProducesExpectedFormat() {
        String hash = PasswordUtils.encode("123456");

        assertAll(
                () -> assertTrue(PasswordUtils.isHashed(hash), "应被识别为哈希串"),
                () -> assertTrue(hash.startsWith("pbkdf2$sha256$"), "算法前缀正确"),
                () -> assertEquals(5, hash.split("\\$", -1).length, "共 5 段"),
                () -> assertEquals(String.valueOf(PasswordUtils.DEFAULT_ITERATIONS),
                        hash.split("\\$", -1)[2], "记录迭代次数便于平滑升级")
        );
    }

    @Test
    @DisplayName("encode: 同一密码两次编码结果不同(每次随机盐)")
    void encodeUsesRandomSalt() {
        String h1 = PasswordUtils.encode("123456");
        String h2 = PasswordUtils.encode("123456");

        String salt1 = h1.split("\\$", -1)[3];
        String salt2 = h2.split("\\$", -1)[3];

        assertAll(
                () -> assertNotEquals(h1, h2, "哈希串应不同"),
                () -> assertNotEquals(salt1, salt2, "盐应不同"),
                // 但两者都必须能校验通过同一明文
                () -> assertTrue(PasswordUtils.matches("123456", h1)),
                () -> assertTrue(PasswordUtils.matches("123456", h2))
        );
    }

    @Test
    @DisplayName("encode: 大量编码的盐互不重复")
    void encodeSaltIsUniqueAcrossCalls() {
        Set<String> salts = new HashSet<>();
        for (int i = 0; i < 8; i++) {
            salts.add(PasswordUtils.encode("123456").split("\\$", -1)[3]);
        }
        assertEquals(8, salts.size(), "8 次编码应产生 8 个不同盐");
    }

    @Test
    @DisplayName("matches: 哈希串下正确密码通过、错误密码拒绝")
    void matchesHashedPassword() {
        String hash = PasswordUtils.encode("admin@2026");

        assertAll(
                () -> assertTrue(PasswordUtils.matches("admin@2026", hash)),
                () -> assertFalse(PasswordUtils.matches("admin@2025", hash)),
                () -> assertFalse(PasswordUtils.matches("ADMIN@2026", hash), "大小写敏感")
        );
    }

    @Test
    @DisplayName("matches: 兼容历史明文密码(默认账号 123456 仍可登录)")
    void matchesLegacyPlaintext() {
        assertAll(
                () -> assertTrue(PasswordUtils.matches("123456", "123456")),
                () -> assertFalse(PasswordUtils.matches("654321", "123456")),
                () -> assertTrue(PasswordUtils.needsUpgrade("123456"), "老明文需要升级")
        );
    }

    @Test
    @DisplayName("matches: 空值/损坏哈希串一律返回 false,绝不抛异常")
    void matchesRejectsInvalidInputSafely() {
        String validHash = PasswordUtils.encode("123456");

        assertAll(
                () -> assertFalse(PasswordUtils.matches(null, validHash), "明文为 null"),
                () -> assertFalse(PasswordUtils.matches("123456", null), "存储值为 null"),
                () -> assertFalse(PasswordUtils.matches("123456", ""), "存储值为空串"),
                () -> assertFalse(PasswordUtils.matches("123456", "pbkdf2$sha256$abc$xx$yy"), "迭代次数非数字"),
                () -> assertFalse(PasswordUtils.matches("123456", "pbkdf2$sha256$120000$onlysalt"), "段数不足"),
                () -> assertFalse(PasswordUtils.matches("123456", "pbkdf2$md5$120000$c2FsdA$aGFzaA"), "算法标识不符"),
                () -> assertFalse(PasswordUtils.matches("123456",
                        "pbkdf2$sha256$99999999$c2FsdA$aGFzaA"), "迭代次数越界,防 DoS")
        );
    }

    @Test
    @DisplayName("needsUpgrade: 损坏/低迭代/算法不符均判定为需要升级")
    void needsUpgradeDetectsOutdatedHashes() {
        String current = PasswordUtils.encode("123456");

        assertAll(
                () -> assertFalse(PasswordUtils.needsUpgrade(current), "当前参数无需升级"),
                () -> assertTrue(PasswordUtils.needsUpgrade(null), "null 需升级"),
                () -> assertTrue(PasswordUtils.needsUpgrade("   "), "空白需升级"),
                () -> assertTrue(PasswordUtils.needsUpgrade("123456"), "老明文需升级"),
                () -> assertTrue(PasswordUtils.needsUpgrade("pbkdf2$sha256$1000$c2FsdA$aGFzaA"), "迭代次数偏低"),
                () -> assertTrue(PasswordUtils.needsUpgrade("pbkdf2$sha256$120000$!!!$!!!"), "Base64 损坏")
        );
    }

    @Test
    @DisplayName("encode: 空密码抛 IllegalArgumentException(由全局异常处理器转成 4xx 提示)")
    void encodeRejectsBlankPassword() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> PasswordUtils.encode(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> PasswordUtils.encode("")),
                () -> assertThrows(IllegalArgumentException.class, () -> PasswordUtils.encode("   "))
        );
    }

    @Test
    @DisplayName("encodeOrDefault: 空密码按项目默认初始密码 123456 哈希,登录行为保持不变")
    void encodeOrDefaultFallsBackToDefaultPassword() {
        String fromNull = PasswordUtils.encodeOrDefault(null);
        String fromBlank = PasswordUtils.encodeOrDefault(" ");
        String custom = PasswordUtils.encodeOrDefault("myPwd888");

        assertAll(
                () -> assertTrue(PasswordUtils.isHashed(fromNull), "库里存的是哈希而非明文"),
                () -> assertFalse(fromNull.contains(PasswordUtils.DEFAULT_RAW_PASSWORD), "哈希串不含明文"),
                () -> assertTrue(PasswordUtils.matches("123456", fromNull), "默认密码可登录"),
                () -> assertTrue(PasswordUtils.matches("123456", fromBlank)),
                () -> assertTrue(PasswordUtils.matches("myPwd888", custom)),
                () -> assertFalse(PasswordUtils.matches("123456", custom))
        );
    }
}
