package com.yunmo.edu.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作日志
 *
 * 【作用】对应 operate_log 表:记录"哪个员工、什么时候、调用了哪个类的哪个方法、参数与返回值是什么、耗时多久"。
 *         由 LogAspect 环绕切面在 Controller 方法执行后自动写入,查询接口是 GET /log/page。
 * 【注意】methodParams/returnValue 是 JSON 字符串,超长会被切面截断到 2000 字符。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
// @TableName: 显式指定表名
@TableName("operate_log")
public class OperateLog {
    private Integer id;
    private Integer operateEmpId; //操作人ID
    private LocalDateTime operateTime; //操作时间
    private String className; //类名
    private String methodName; //方法名
    private String methodParams; //方法参数
    private String returnValue; //返回值
    private Integer costTime; //耗时(ms)

    // @TableField(exist = false): 非数据库字段(联表查出操作人姓名)
    @TableField(exist = false)
    private String operateEmpName; //操作人姓名(联表查询, operate_log 表无此列)
}
