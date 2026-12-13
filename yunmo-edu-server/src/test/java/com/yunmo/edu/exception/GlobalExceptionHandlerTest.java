package com.yunmo.edu.exception;

import com.yunmo.edu.pojo.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * GlobalExceptionHandler 单元测试:唯一键冲突解析、非标准文案不崩、IllegalArgumentException。
 *
 * <p>异常处理器最怕"处理异常时自己再抛异常"(那才是真 500),所以这里重点覆盖
 * message 为 null / 格式不符 / 空串等边界。</p>
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("DuplicateKeyException: 标准 MySQL 文案 -> \"'研发部' 已存在\"")
    void handlesStandardDuplicateKeyMessage() {
        DuplicateKeyException e = new DuplicateKeyException(
                "Duplicate entry '研发部' for key 'dept.uk_dept_name'");

        Result result = handler.handleDuplicateKeyException(e);

        assertAll(
                () -> assertEquals(0, result.getCode(), "失败码为 0"),
                () -> assertEquals("'研发部' 已存在", result.getMsg())
        );
    }

    @Test
    @DisplayName("DuplicateKeyException: 用户名冲突同样能解析出冲突值")
    void handlesDuplicateUsername() {
        Result result = handler.handleDuplicateKeyException(new DuplicateKeyException(
                "\n### Error updating database. Cause: java.sql.SQLIntegrityConstraintViolationException: "
                        + "Duplicate entry 'songjiang' for key 'emp.uk_username'"));

        assertEquals("'songjiang' 已存在", result.getMsg());
    }

    @Test
    @DisplayName("DuplicateKeyException: 非标准文案不能崩,退化为通用提示")
    void handlesNonStandardMessageWithoutCrashing() {
        String[] weirdMessages = {
                null,
                "",
                "   ",
                "something totally unexpected",
                "Duplicate entry '' for key 'x'",
                "Duplicate entry for key 'emp.uk_username'",
                "Duplicate entry '   ' for key 'x'"
        };

        for (String msg : weirdMessages) {
            DuplicateKeyException e = new DuplicateKeyException(msg);
            Result result = assertDoesNotThrow(() -> handler.handleDuplicateKeyException(e),
                    "message=" + msg + " 时不应二次抛异常");
            assertNotNull(result, "message=" + msg + " 时应返回兜底结果");
            assertEquals(0, result.getCode());
            assertNotNull(result.getMsg());
        }
    }

    @Test
    @DisplayName("extractDuplicateValue: 各种边界输入都返回兜底值而绝不抛异常")
    void extractDuplicateValueIsCrashProof() {
        assertAll(
                () -> assertEquals("'研发部'", GlobalExceptionHandler.extractDuplicateValue(
                        "Duplicate entry '研发部' for key 'x'")),
                () -> assertEquals("'a'", GlobalExceptionHandler.extractDuplicateValue(
                        "前缀 Duplicate entry 'a' for key 'x' 后缀")),
                () -> assertEquals("数据", GlobalExceptionHandler.extractDuplicateValue(null)),
                () -> assertEquals("数据", GlobalExceptionHandler.extractDuplicateValue("")),
                () -> assertEquals("数据", GlobalExceptionHandler.extractDuplicateValue("no match here")),
                () -> assertEquals("数据", GlobalExceptionHandler.extractDuplicateValue("Duplicate entry '' for key 'x'"))
        );
    }

    @Test
    @DisplayName("IllegalArgumentException: 返回业务提示语,空 message 退化为通用文案")
    void handlesIllegalArgumentException() {
        assertAll(
                () -> assertEquals("新密码不能为空",
                        handler.handleIllegalArgumentException(new IllegalArgumentException("新密码不能为空")).getMsg()),
                () -> assertEquals("请求参数不合法",
                        handler.handleIllegalArgumentException(new IllegalArgumentException()).getMsg()),
                () -> assertEquals("请求参数不合法",
                        handler.handleIllegalArgumentException(new IllegalArgumentException("  ")).getMsg())
        );
    }

    @Test
    @DisplayName("HttpMessageNotReadableException: 返回可定位的 4xx 提示")
    void handlesUnreadableRequestBody() {
        Result result = handler.handleHttpMessageNotReadableException(
                new HttpMessageNotReadableException("JSON parse error",
                        new MockHttpInputMessage(new byte[0])));

        assertAll(
                () -> assertEquals(0, result.getCode()),
                () -> assertEquals("请求参数格式不正确, 请检查提交的数据", result.getMsg())
        );
    }

    @Test
    @DisplayName("@Valid 校验失败: 返回字段名 + 校验信息")
    void handlesMethodArgumentNotValid() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "emp");
        bindingResult.addError(new FieldError("emp", "username", "不能为空"));

        Method uploadMethod = com.yunmo.edu.controller.UploadController.class
                .getMethod("upload", MultipartFile.class);

        Result result = handler.handleMethodArgumentNotValidException(
                new MethodArgumentNotValidException(new MethodParameter(uploadMethod, 0), bindingResult));

        assertEquals("username 不能为空", result.getMsg());
    }

    @Test
    @DisplayName("兜底 handler: 未知异常不向前端泄露堆栈")
    void handlesUnknownExceptionWithoutLeakingDetails() {
        Result result = handler.handleException(new IllegalStateException("内部数据库连接串 jdbc:mysql://..."));

        assertAll(
                () -> assertEquals(0, result.getCode()),
                () -> assertEquals("出错啦, 请联系管理员~", result.getMsg()),
                () -> assertFalse(result.getMsg().contains("jdbc"), "响应体不得泄露内部细节")
        );
    }
}
