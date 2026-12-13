package com.yunmo.edu.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunmo.edu.mapper.EmpMapper;
import com.yunmo.edu.pojo.Emp;
import com.yunmo.edu.pojo.LoginInfo;
import com.yunmo.edu.service.EmpExprService;
import com.yunmo.edu.service.EmpLogService;
import com.yunmo.edu.utils.PasswordUtils;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 员工模块安全加固单元测试(纯 Mockito,不连 MySQL)
 *
 * <p>覆盖 4 类安全回归:</p>
 * <ol>
 *   <li>登录:老明文 123456 仍可登录,且登录成功瞬间自动升级为 PBKDF2 哈希;</li>
 *   <li>PUT /emps:即便请求体塞了 password,update 也强制置 null,无法重置他人密码;</li>
 *   <li>PUT /emps/updatePwd:旧密码错误拒绝、成功时写入哈希;</li>
 *   <li>Emp 的 Jackson 序列化永不输出 password(WRITE_ONLY)。</li>
 * </ol>
 */
@ExtendWith(MockitoExtension.class)
class EmpServiceSecurityTest {

    @Mock
    private EmpMapper empMapper;
    @Mock
    private EmpExprService empExprService;
    @Mock
    private EmpLogService empLogService;

    @InjectMocks
    private EmpServiceImpl empService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * MP 的 LambdaUpdateWrapper 依赖 TableInfo / Lambda 列缓存,
     * 这个缓存平时由 Spring 容器启动时扫描 Mapper 填充;纯 Mockito 测试没有容器,
     * 需手动初始化一次,否则 wrapper 构造期抛 "can not find lambda cache"。
     */
    @BeforeAll
    static void initMybatisPlusLambdaCache() {
        if (TableInfoHelper.getTableInfo(Emp.class) == null) {
            TableInfoHelper.initTableInfo(
                    new MapperBuilderAssistant(new MybatisConfiguration(), "test"), Emp.class);
        }
    }

    @BeforeEach
    void injectBaseMapper() {
        // ServiceImpl 的 save/updateById/update(wrapper) 都走 getBaseMapper(),
        // 该字段由 MP 在容器里注入,单元测试中用反射塞入 mock。
        ReflectionTestUtils.setField(empService, "baseMapper", empMapper);
    }

    // ==================== 1. 登录 ====================

    @Test
    @DisplayName("登录: 老明文 123456 通过校验,并自动升级为 PBKDF2 哈希")
    void loginWithLegacyPlaintextUpgradesToHash() {
        Emp stored = new Emp();
        stored.setId(1);
        stored.setUsername("songjiang");
        stored.setName("宋江");
        stored.setPassword("123456"); // 历史数据:明文
        when(empMapper.selectByUsername("songjiang")).thenReturn(stored);

        Emp input = new Emp();
        input.setUsername("songjiang");
        input.setPassword("123456");

        LoginInfo info = empService.login(input);

        assertAll(
                () -> assertNotNull(info, "老明文密码必须仍可登录"),
                () -> assertEquals("宋江", info.getName()),
                () -> assertNotNull(info.getToken(), "签发 token"),
                () -> assertFalse(info.getToken().isBlank(), "token 非空")
        );

        // 升级写库:UPDATE emp SET password=哈希 WHERE id=1
        ArgumentCaptor<Wrapper<Emp>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(empMapper, times(1)).update(isNull(), captor.capture());
        String hashedValue = findHashedValue(captor.getValue());
        assertAll(
                () -> assertNotNull(hashedValue, "升级语句里应写入哈希值"),
                () -> assertTrue(hashedValue.startsWith("pbkdf2$sha256$"), "必须是 PBKDF2 哈希"),
                () -> assertFalse(hashedValue.contains("123456"), "库里不得出现明文"),
                () -> assertTrue(PasswordUtils.matches("123456", hashedValue), "哈希能用原密码校验回来")
        );
    }

    @Test
    @DisplayName("登录: 已是 PBKDF2 哈希时正常登录,且不再重复升级写库")
    void loginWithHashedPasswordDoesNotUpgradeAgain() {
        Emp stored = new Emp();
        stored.setId(2);
        stored.setUsername("wuyong");
        stored.setName("吴用");
        stored.setPassword(PasswordUtils.encode("123456"));
        when(empMapper.selectByUsername("wuyong")).thenReturn(stored);

        Emp input = new Emp();
        input.setUsername("wuyong");
        input.setPassword("123456");

        LoginInfo info = empService.login(input);

        assertAll(
                () -> assertNotNull(info),
                () -> assertEquals(2, info.getId())
        );
        verify(empMapper, never()).update(any(), any());
    }

    @Test
    @DisplayName("登录: 密码错误 / 用户不存在 一律返回 null(不泄露具体哪项错)")
    void loginFailsWithWrongPasswordOrUnknownUser() {
        Emp stored = new Emp();
        stored.setId(3);
        stored.setUsername("lujunyi");
        stored.setPassword(PasswordUtils.encode("rightPwd"));
        when(empMapper.selectByUsername("lujunyi")).thenReturn(stored);
        when(empMapper.selectByUsername("nobody")).thenReturn(null);

        Emp wrongPwd = new Emp();
        wrongPwd.setUsername("lujunyi");
        wrongPwd.setPassword("wrongPwd");

        Emp unknownUser = new Emp();
        unknownUser.setUsername("nobody");
        unknownUser.setPassword("123456");

        assertAll(
                () -> assertNull(empService.login(wrongPwd), "密码错误返回 null"),
                () -> assertNull(empService.login(unknownUser), "用户不存在返回 null")
        );
        verify(empMapper, never()).update(any(), any());
    }

    @Test
    @DisplayName("登录: 用户名/密码为空直接失败,不打库")
    void loginRejectsBlankCredentialsWithoutHittingDatabase() {
        Emp nullEmp = null;
        Emp blankUsername = new Emp();
        blankUsername.setUsername("  ");
        blankUsername.setPassword("123456");
        Emp nullPassword = new Emp();
        nullPassword.setUsername("songjiang");
        nullPassword.setPassword(null);
        Emp emptyPassword = new Emp();
        emptyPassword.setUsername("songjiang");
        emptyPassword.setPassword("");

        assertAll(
                () -> assertNull(empService.login(nullEmp)),
                () -> assertNull(empService.login(blankUsername)),
                () -> assertNull(empService.login(nullPassword)),
                () -> assertNull(empService.login(emptyPassword))
        );
        verifyNoInteractions(empMapper);
    }

    // ==================== 2. 修改员工不得改密码 ====================

    @Test
    @DisplayName("PUT /emps: 请求体带 password 也会被强制置 null,updateById 不含密码")
    void updateForcesPasswordToNull() {
        Emp payload = new Emp();
        payload.setId(9);
        payload.setName("花荣");
        payload.setPassword("hacked-new-pwd"); // 越权尝试

        empService.update(payload);

        ArgumentCaptor<Emp> captor = ArgumentCaptor.forClass(Emp.class);
        verify(empMapper, times(1)).updateById(captor.capture());
        Emp persisted = captor.getValue();

        assertAll(
                () -> assertNull(persisted.getPassword(), "密码必须被清空,MP 只更新非 null 字段"),
                () -> assertEquals(9, persisted.getId()),
                () -> assertEquals("花荣", persisted.getName()),
                () -> assertNotNull(persisted.getUpdateTime(), "自动补 update_time")
        );
        verify(empExprService, times(1)).deleteByEmpIds(List.of(9));
    }

    // ==================== 3. 修改密码 ====================

    @Test
    @DisplayName("updatePwd: 旧密码错误返回 0,且不写库")
    void updatePwdRejectsWrongOldPassword() {
        Emp stored = new Emp();
        stored.setId(4);
        stored.setPassword(PasswordUtils.encode("oldPwd123"));
        when(empMapper.getById(4)).thenReturn(stored);

        int code = empService.updatePwd(4, "wrongOldPwd", "newPwd123");

        assertEquals(0, code, "0 表示旧密码错误");
        verify(empMapper, never()).update(any(), any());
    }

    @Test
    @DisplayName("updatePwd: 员工不存在返回 -1")
    void updatePwdReportsMissingEmployee() {
        when(empMapper.getById(404)).thenReturn(null);

        assertEquals(-1, empService.updatePwd(404, "123456", "newPwd123"));
        verify(empMapper, never()).update(any(), any());
    }

    @Test
    @DisplayName("updatePwd: 旧密码正确时写入 PBKDF2 哈希(非明文)")
    void updatePwdStoresHashOnSuccess() {
        Emp stored = new Emp();
        stored.setId(5);
        stored.setPassword("123456"); // 老明文也能改密码
        when(empMapper.getById(5)).thenReturn(stored);

        int code = empService.updatePwd(5, "123456", "newPwd888");

        assertEquals(1, code, "1 表示成功");

        ArgumentCaptor<Wrapper<Emp>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(empMapper, times(1)).update(isNull(), captor.capture());
        String hashed = findHashedValue(captor.getValue());

        assertAll(
                () -> assertNotNull(hashed, "SET 子句里应有哈希值"),
                () -> assertTrue(hashed.startsWith("pbkdf2$sha256$"), "写入的必须是 PBKDF2 哈希"),
                () -> assertFalse(hashed.contains("newPwd888"), "绝不写明文"),
                () -> assertTrue(PasswordUtils.matches("newPwd888", hashed), "新密码可校验"),
                () -> assertFalse(PasswordUtils.matches("123456", hashed), "旧密码已失效")
        );
    }

    @Test
    @DisplayName("updatePwd: 新密码为空抛 IllegalArgumentException(交给全局异常处理器)")
    void updatePwdRejectsBlankNewPassword() {
        Emp stored = new Emp();
        stored.setId(6);
        stored.setPassword(PasswordUtils.encode("123456"));
        when(empMapper.getById(6)).thenReturn(stored);

        assertAll(
                () -> org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                        () -> empService.updatePwd(6, "123456", null)),
                () -> org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                        () -> empService.updatePwd(6, "123456", "   "))
        );
        verify(empMapper, never()).update(any(), any());
    }

    // ==================== 4. 新增员工 ====================

    @Test
    @DisplayName("save: 未传密码按默认 123456 哈希入库,库里不出现明文")
    void saveHashesDefaultPassword() {
        Emp emp = new Emp();
        emp.setUsername("daiyu");
        emp.setName("戴宗");
        when(empMapper.insert(any(Emp.class))).thenReturn(1);

        assertTrue(empService.save(emp), "save 返回 true");

        ArgumentCaptor<Emp> captor = ArgumentCaptor.forClass(Emp.class);
        verify(empMapper, times(1)).insert(captor.capture());
        String stored = captor.getValue().getPassword();

        assertAll(
                () -> assertNotNull(stored, "必须写入密码"),
                () -> assertTrue(stored.startsWith("pbkdf2$sha256$"), "写入哈希"),
                () -> assertFalse(stored.contains("123456"), "库里无明文"),
                () -> assertTrue(PasswordUtils.matches("123456", stored), "默认密码仍可登录"),
                () -> assertNotNull(captor.getValue().getCreateTime())
        );
        verify(empLogService, times(1)).insertLog(any());
    }

    // ==================== 5. Jackson 序列化脱敏 ====================

    @Test
    @DisplayName("Jackson: Emp 序列化不输出 password,反序列化仍能接收 password")
    void empSerializationHidesPasswordButDeserializationAcceptsIt() throws Exception {
        Emp emp = new Emp();
        emp.setId(1);
        emp.setUsername("admin");
        emp.setName("系统管理员");
        emp.setPassword("pbkdf2$sha256$120000$c2FsdA$aGFzaA");

        String json = objectMapper.writeValueAsString(emp);
        String listJson = objectMapper.writeValueAsString(List.of(emp));

        assertAll(
                () -> assertFalse(json.contains("password"), "单对象响应不得含 password, 实际: " + json),
                () -> assertFalse(json.contains("pbkdf2"), "不得泄露哈希串"),
                () -> assertFalse(listJson.contains("password"), "列表响应不得含 password"),
                () -> assertTrue(json.contains("\"username\":\"admin\""), "其它字段正常输出")
        );

        // WRITE_ONLY 只影响序列化方向:前端仍可提交 password(登录/新增依赖它)
        Emp parsed = objectMapper.readValue(
                "{\"id\":1,\"username\":\"admin\",\"password\":\"123456\"}", Emp.class);
        assertAll(
                () -> assertEquals("admin", parsed.getUsername()),
                () -> assertEquals("123456", parsed.getPassword(), "反序列化必须能读到密码")
        );
    }

    @Test
    @DisplayName("Emp.toString: 不包含 password(日志脱敏)")
    void empToStringExcludesPassword() {
        Emp emp = new Emp();
        emp.setUsername("admin");
        emp.setPassword("super-secret-pwd");

        String text = emp.toString();

        assertAll(
                () -> assertTrue(text.contains("admin")),
                () -> assertFalse(text.contains("super-secret-pwd"), "toString 不得带出密码")
        );
        assertDoesNotThrow(emp::toString);
    }

    // ==================== 工具方法 ====================

    /**
     * 从 MP 的 UpdateWrapper 参数表里找出"以 pbkdf2$ 开头"的值
     */
    private static String findHashedValue(Wrapper<Emp> wrapper) {
        assertNotNull(wrapper, "update 的 wrapper 不应为 null");
        assertTrue(wrapper instanceof com.baomidou.mybatisplus.core.conditions.AbstractWrapper,
                "应为 AbstractWrapper 实现");
        Collection<Object> values =
                ((com.baomidou.mybatisplus.core.conditions.AbstractWrapper<?, ?, ?>) wrapper)
                        .getParamNameValuePairs()
                        .values();
        return values.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(v -> v.startsWith(PasswordUtils.HASH_PREFIX + "$"))
                .findFirst()
                .orElse(null);
    }
}
