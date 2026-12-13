package com.yunmo.edu.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunmo.edu.mapper.LogMapper;
import com.yunmo.edu.pojo.OperateLog;
import com.yunmo.edu.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * 操作日志切面: 拦截 Controller 方法, 自动记录操作日志
 *
 * 【职责】AOP 环绕通知,对"进入 Controller 的每一次业务操作"自动落一条 operate_log:
 *         操作人(从 token 解析)、时间、类名/方法名、参数 JSON、返回值 JSON、耗时。
 * 【设计原则】日志是旁路:记录失败只打 warn,绝不抛异常影响业务;
 *             insert 由 LogMapper(MP BaseMapper)直接执行,不参与业务事务。
 * 【切点排除】登录接口(无需记录)、日志查询接口(避免递归)、修改密码(避免明文密码入库)。
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    @Autowired
    private LogMapper logMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 敏感字段脱敏正则:把 "password":"xxx" / "oldPwd":"xxx" / "newPwd":"xxx"
     * 这类 JSON 键值中的值替换成 ******,作为"脱敏"的最后一道兜底。
     *
     * 【为什么还需要它】Emp.password 已加 @JsonProperty(WRITE_ONLY) 与 @ToString(exclude),
     *   但 Controller 入参还可能是 Map<String,String>(如 updatePwd 的 oldPwd/newPwd),
     *   或以后新增的别的带密码字段,用正则统一兜住,不依赖逐个实体加注解。
     */
    private static final Pattern SENSITIVE_FIELD = Pattern.compile(
            "(?i)(\"(?:password|oldPwd|newPwd|pwd|confirmPwd|accessKeySecret|accessKeyId)\"\\s*:\\s*)\"[^\"]*\"");

    /** 敏感字段名(小写),用于 Map / 字符串形式的兜底判断 */
    private static final String MASK = "\"******\"";

    /**
     * 环绕通知: 拦截 controller 包下所有方法(排除登录、日志查询、修改密码-避免密码入库)
     */
    @Around("execution(* com.yunmo.edu.controller.*.*(..)) " +
            "&& !execution(* com.yunmo.edu.controller.LoginInfoController.*(..)) " +
            "&& !execution(* com.yunmo.edu.controller.LogController.*(..)) " +
            "&& !execution(* com.yunmo.edu.controller.EmpController.updatePwd(..))")
    public Object recordLog(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录起始时间,用于最后算 costTime(接口耗时,单位 ms)
        long start = System.currentTimeMillis();

        //1. 执行目标方法
        Object result = joinPoint.proceed();

        try {
            //2. 记录操作日志
            // 依次填充:操作人ID(token 解析,取不到为 null)、操作时间、目标类全类名、
            //           目标方法名、入参 JSON、返回值 JSON、耗时
            OperateLog operateLog = new OperateLog();
            operateLog.setOperateEmpId(getOperateEmpId());
            operateLog.setOperateTime(LocalDateTime.now());
            operateLog.setClassName(joinPoint.getTarget().getClass().getName());
            operateLog.setMethodName(joinPoint.getSignature().getName());
            operateLog.setMethodParams(toJson(joinPoint.getArgs()));
            operateLog.setReturnValue(toJson(result));
            operateLog.setCostTime((int) (System.currentTimeMillis() - start));

            logMapper.insert(operateLog);
        } catch (Exception e) {
            //日志记录失败不影响业务
            log.warn("记录操作日志失败: {}", e.getMessage());
        }

        return result;
    }

    /**
     * 从请求头 token 中解析操作人ID; 解析不到返回 null(不阻断请求)
     */
    private Integer getOperateEmpId() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) return null;
            HttpServletRequest request = attributes.getRequest();
            String token = request.getHeader("token");
            if (token == null || token.isEmpty()) return null;
            Claims claims = JwtUtils.parseJWT(token);
            Object id = claims.get("id");
            return id == null ? null : Integer.valueOf(id.toString());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 参数/返回值转 JSON; 失败时退回 toString; 脱敏 + 超长截断
     */
    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            String json = objectMapper.writeValueAsString(obj);
            json = maskSensitive(json);
            return json.length() > 2000 ? json.substring(0, 2000) : json;
        } catch (Exception e) {
            String s = maskSensitive(Arrays.toString(new Object[]{obj}));
            return s.length() > 2000 ? s.substring(0, 2000) : s;
        }
    }

    /**
     * 把 JSON 串重敏感字段的值替换为 ******(密码/密钥永不入库)
     *
     * @param text 原始文本(JSON 或 toString 结果)
     * @return 脱敏后的文本
     */
    static String maskSensitive(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        // 正则里的 "password":"..." 形式(JSON)
        String masked = SENSITIVE_FIELD.matcher(text).replaceAll("$1" + MASK);
        // toString 形式:password=xxx / oldPwd=xxx(直到空格或逗号或括号结束)
        return masked.replaceAll("(?i)((?:password|oldPwd|newPwd|pwd|confirmPwd)=)[^,\\)\\]}\\s]+", "$1******");
    }
}
