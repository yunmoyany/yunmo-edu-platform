package com.yunmo.edu.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码工具类(纯 JDK 实现,不引入任何外部依赖)
 *
 * 【算法】PBKDF2WithHmacSHA256 + 每个密码独立的随机盐(16 字节),迭代 120000 次,派生 256 位密钥。
 * 【存储格式】{@code pbkdf2$sha256$<iterations>$<saltBase64Url>$<hashBase64Url>}
 *         例如 {@code pbkdf2$sha256$120000$QmFzZTY0U2FsdA$aGFzaEJhc2U2NA}
 *         —— 用 $ 分隔便于直接存进单个 VARCHAR 列,字段自带算法与迭代次数,
 *         以后要升级迭代次数/算法时,老数据仍能按自身参数完成校验(平滑迁移)。
 * 【老数据兼容】历史库里存的是明文(默认账号密码 123456),{@link #matches(String, String)} 采用
 *         "常量时间比较"直接比对明文,{@link #needsUpgrade(String)} 返回 true,
 *         登录成功时由 EmpServiceImpl 自动替换成 PBKDF2 哈希(用户完全无感知)。
 * 【安全细节】
 *   1. 每次 encode 都生成新的随机盐,同一个密码两次编码结果不同(防彩虹表);
 *   2. 比较使用 {@link MessageDigest#isEqual(byte[], byte[])} 常量时间比较,防时序侧信道;
 *   3. 库里数据被截断/被篡改时 matches 返回 false 而不是抛异常,避免登录接口 500。
 */
public final class PasswordUtils {

    /** 哈希串统一前缀,用于识别"是否已经是 PBKDF2 哈希" */
    public static final String HASH_PREFIX = "pbkdf2";
    /** 摘要算法标识(写进哈希串,便于未来平滑切换算法) */
    private static final String ALGORITHM_TAG = "sha256";
    /** JDK 提供的 PBKDF2 算法名 */
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    /** 默认迭代次数(OWASP 2023 对 PBKDF2-HMAC-SHA256 的推荐下限为 600k,教学环境取 120k 兼顾响应速度) */
    public static final int DEFAULT_ITERATIONS = 120_000;
    /** 盐字节长度 */
    private static final int SALT_BYTES = 16;
    /** 派生密钥字节长度(256 位) */
    private static final int KEY_BYTES = 32;
    /** 分隔符 */
    private static final char SEPARATOR = '$';
    /** 迭代次数上界:防止被篡改的哈希串触发天量计算(DoS) */
    private static final int MAX_ITERATIONS = 5_000_000;
    /** 默认初始密码(与数据库 emp.password 的 DEFAULT '123456'、前端默认账号保持一致) */
    public static final String DEFAULT_RAW_PASSWORD = "123456";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private PasswordUtils() {
        // 工具类禁止实例化
    }

    /**
     * 对明文密码做 PBKDF2 哈希(每次调用都会生成新的随机盐)
     *
     * @param rawPassword 明文密码,不能为 null / 空白
     * @return 形如 {@code pbkdf2$sha256$120000$salt$hash} 的哈希串
     * @throws IllegalArgumentException 明文密码为 null 或空白时抛出
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, DEFAULT_ITERATIONS, KEY_BYTES);
        return HASH_PREFIX + SEPARATOR + ALGORITHM_TAG + SEPARATOR + DEFAULT_ITERATIONS
                + SEPARATOR + ENCODER.encodeToString(salt)
                + SEPARATOR + ENCODER.encodeToString(hash);
    }

    /**
     * 空值安全的编码:传入空密码时按项目默认初始密码 123456 哈希
     *
     * <p>用于新增员工场景:前端表单不填密码时,库里存的仍是"默认密码的哈希",
     * 而不是明文 123456,登录时用 123456 依然可以登录(与老版本行为一致)。</p>
     *
     * @param password 明文密码,允许为 null / 空白
     * @return PBKDF2 哈希串
     */
    public static String encodeOrDefault(String password) {
        return encode((password == null || password.isBlank()) ? DEFAULT_RAW_PASSWORD : password);
    }

    /**
     * 校验明文密码与"库中存储值"是否匹配
     *
     * <p>同时支持两种存储值:PBKDF2 哈希串(新数据)与明文(历史数据,如默认密码 123456)。</p>
     *
     * @param rawPassword    用户本次输入的明文密码
     * @param storedPassword 数据库里的密码列(哈希串或老明文)
     * @return 匹配返回 true;任一为空、哈希串损坏、密码不符均返回 false(绝不抛异常)
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null || storedPassword.isEmpty()) {
            return false;
        }
        if (isHashed(storedPassword)) {
            return matchesHashed(rawPassword, storedPassword);
        }
        // 老数据:明文直接比对(常量时间比较,避免逐字符短路带来的时序差异)
        return MessageDigest.isEqual(
                rawPassword.getBytes(StandardCharsets.UTF_8),
                storedPassword.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 判断存储值是否已是 PBKDF2 哈希串
     */
    public static boolean isHashed(String storedPassword) {
        return storedPassword != null
                && storedPassword.startsWith(HASH_PREFIX + SEPARATOR)
                && storedPassword.indexOf(SEPARATOR) > 0;
    }

    /**
     * 判断存储值是否需要"升级/重算"(登录成功后由业务层写入新哈希)
     *
     * <p>需要升级的场景:没有密码、老明文密码、哈希串损坏、迭代次数低于当前默认值。</p>
     *
     * @param storedPassword 数据库里的密码列
     * @return true 表示建议在登录成功后重新编码写入
     */
    public static boolean needsUpgrade(String storedPassword) {
        if (storedPassword == null || storedPassword.isBlank()) {
            return true;
        }
        if (!isHashed(storedPassword)) {
            return true; // 老明文数据
        }
        String[] parts = storedPassword.split("\\" + SEPARATOR, -1);
        if (parts.length != 5 || !ALGORITHM_TAG.equals(parts[1])) {
            return true;
        }
        try {
            int iterations = Integer.parseInt(parts[2]);
            if (iterations < DEFAULT_ITERATIONS) {
                return true; // 迭代次数偏低,顺便升级
            }
            if (DECODER.decode(parts[3]).length == 0 || DECODER.decode(parts[4]).length == 0) {
                return true; // 盐或哈希为空
            }
        } catch (RuntimeException e) {
            return true; // 数字/Base64 解析失败:哈希串损坏
        }
        return false;
    }

    /**
     * PBKDF2 哈希串比对:解析参数 -> 重算 -> 常量时间比较
     */
    private static boolean matchesHashed(String rawPassword, String storedPassword) {
        String[] parts = storedPassword.split("\\" + SEPARATOR, -1);
        if (parts.length != 5 || !ALGORITHM_TAG.equals(parts[1])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[2]);
            if (iterations < 1 || iterations > MAX_ITERATIONS) {
                return false;
            }
            byte[] salt = DECODER.decode(parts[3]);
            byte[] expected = DECODER.decode(parts[4]);
            if (salt.length == 0 || expected.length == 0) {
                return false;
            }
            byte[] actual = pbkdf2(rawPassword.toCharArray(), salt, iterations, expected.length * 8);
            return MessageDigest.isEqual(expected, actual);
        } catch (RuntimeException e) {
            // Base64 解码失败 / 数字格式错误 / 哈希串被截断:一律视为不匹配
            return false;
        }
    }

    /**
     * 执行 PBKDF2 派生
     */
    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
        try {
            return SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).getEncoded();
        } catch (Exception e) {
            // JDK 一定支持 PBKDF2WithHmacSHA256;走到这里说明运行环境异常
            throw new IllegalStateException("密码哈希计算失败", e);
        } finally {
            spec.clearPassword();
        }
    }
}
