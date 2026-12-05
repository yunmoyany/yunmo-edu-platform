package com.yunmo.edu.exception;

import com.yunmo.edu.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 *
 * 【职责】@RestControllerAdvice 统一兜住 Controller 抛出的异常,转成统一的 Result JSON:
 *         前端拿到的永远是 {code:0, msg:...},而不是 Spring 默认的 500 错误页 + 堆栈。
 * 【匹配规则】@ExceptionHandler 不写 value 时,按方法"参数类型"匹配要处理的异常类型。
 * 【日志】异常堆栈依然完整打进日志(log.error),只是响应体做了友好化。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 兜底处理:所有未被更具体 handler 命中的异常
     *
     * @param e 运行时抛出的异常
     * @return 统一的失败结果(不向前端暴露堆栈信息)
     */
    @ExceptionHandler
    public Result handleException(Exception e){
        log.error("程序出错啦~", e);
        return Result.error("出错啦, 请联系管理员~");
    }

    /**
     * 唯一键冲突异常处理(如部门名重复):把 MySQL 的报错翻译成"xx 已存在"
     *
     * @param e Spring 对 MySQL 唯一约束冲突(SQLIntegrityConstraintViolationException)的封装
     * @return 友好提示,如 "Duplicate entry '研发部' for key ..." -> "'研发部' 已存在"
     */
    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e){
        log.error("程序出错啦~", e);
        String message = e.getMessage();
        // 从完整报错信息里截出 "Duplicate entry 'xxx' for key 'yyy'" 这一段
        int i = message.indexOf("Duplicate entry");
        String errMsg = message.substring(i);
        // 按空格切分后 arr[2] 就是冲突的值(带单引号),拼成友好提示
        String[] arr = errMsg.split(" ");
        return Result.error( arr[2] + " 已存在");
    }

}
