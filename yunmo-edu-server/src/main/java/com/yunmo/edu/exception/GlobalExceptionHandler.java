package com.yunmo.edu.exception;

import com.yunmo.edu.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 全局异常处理器
 *
 * 【职责】@RestControllerAdvice 统一兜住 Controller 抛出的异常,转成统一的 Result JSON:
 *         前端拿到的永远是 {code:0, msg:...},而不是 Spring 默认的 500 错误页 + 堆栈。
 * 【匹配规则】@ExceptionHandler 不写 value 时,按方法"参数类型"匹配要处理的异常类型;
 *            匹配最具体的父类/子类关系由 Spring 自行选择(子类优先)。
 * 【日志】异常堆栈依然完整打进日志(log.error / log.warn),只是响应体做了友好化。
 * 【加固点】
 *   1. 唯一键冲突解析改用正则提取,不再靠 indexOf + split 下标 ——
 *      原写法遇到 message 为 null 或格式变化时会在异常处理器里二次抛异常(StringIndexOutOfBounds /
 *      ArrayIndexOutOfBounds / NPE),那才是真正的 500;
 *   2. 补充 IllegalArgumentException(参数非法)、HttpMessageNotReadableException(请求体 JSON
 *      解析失败)、MethodArgumentNotValidException(@Valid 校验失败)三类常见 4xx 语义异常,
 *      避免前端只收到"出错啦, 请联系管理员~"这种无法定位的提示。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * MySQL 唯一键冲突报错里的值,例如:Duplicate entry '研发部' for key 'dept.uk_dept_name'
     * 用正则精确提取,匹配不到时退化为通用提示(绝不因解析失败再抛异常)
     */
    private static final Pattern DUPLICATE_ENTRY_PATTERN =
            Pattern.compile("Duplicate entry '([^']+)'");

    /**
     * 兜底处理:所有未被更具体 handler 命中的异常
     *
     * @param e 运行时抛出的异常
     * @return 统一的失败结果(不向前端暴露堆栈信息)
     */
    @ExceptionHandler
    public Result handleException(Exception e) {
        log.error("程序出错啦~", e);
        return Result.error("出错啦, 请联系管理员~");
    }

    /**
     * 唯一键冲突异常处理(如用户名/手机号/部门名重复):把 MySQL 的报错翻译成"xx 已存在"
     *
     * @param e Spring 对 MySQL 唯一约束冲突(SQLIntegrityConstraintViolationException)的封装
     * @return 友好提示,如 "Duplicate entry '研发部' for key ..." -> "'研发部' 已存在"
     */
    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e) {
        log.warn("唯一键冲突: {}", e.getMessage());
        return Result.error(extractDuplicateValue(e.getMessage()) + " 已存在");
    }

    /**
     * 从异常信息中安全提取冲突值
     *
     * <p>解析策略:正则 {@code Duplicate entry '([^']+)'} 取第一组;message 为 null、
     * 无匹配、匹配到空白值等任何异常情况都返回通用占位文本,保证本方法永不抛异常。</p>
     *
     * @param message 异常信息(可能为 null)
     * @return 带单引号的冲突值(如 {@code '研发部'}),解析失败返回 {@code 数据}
     */
    static String extractDuplicateValue(String message) {
        if (message == null || message.isEmpty()) {
            return "数据";
        }
        try {
            Matcher matcher = DUPLICATE_ENTRY_PATTERN.matcher(message);
            if (matcher.find()) {
                String value = matcher.group(1);
                if (value != null && !value.isBlank()) {
                    return "'" + value.trim() + "'";
                }
            }
        } catch (RuntimeException ex) {
            // 正则引擎本身理论上不会抛异常,这里兜底保证异常处理器不二次崩溃
            log.warn("解析唯一键冲突信息失败: {}", ex.getMessage());
        }
        return "数据";
    }

    /**
     * 参数非法(业务校验主动抛出的 IllegalArgumentException)
     */
    @ExceptionHandler
    public Result handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("参数校验失败: {}", e.getMessage());
        String msg = e.getMessage();
        return Result.error(msg == null || msg.isBlank() ? "请求参数不合法" : msg);
    }

    /**
     * 请求体无法解析(JSON 格式错误、字段类型不匹配等)
     */
    @ExceptionHandler
    public Result handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败: {}", e.getMessage());
        return Result.error("请求参数格式不正确, 请检查提交的数据");
    }

    /**
     * @Valid 校验失败(实体字段约束不满足),把第一条字段错误返回给前端
     */
    @ExceptionHandler
    public Result handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError == null
                ? "请求参数校验未通过"
                : fieldError.getField() + " " + fieldError.getDefaultMessage();
        log.warn("参数校验未通过: {}", msg);
        return Result.error(msg);
    }
}
