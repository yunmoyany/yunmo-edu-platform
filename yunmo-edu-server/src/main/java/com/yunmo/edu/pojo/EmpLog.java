package com.yunmo.edu.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 员工业务日志实体(对应数据库表 emp_log)
 *
 * 【作用】与 operate_log(AOP 操作日志)不同,这是"业务维度"的日志:
 *         目前由 EmpServiceImpl.save 在 finally 中写入(如"新增员工:xxx"),
 *         写入方法 EmpLogServiceImpl.insertLog 用 REQUIRES_NEW 独立事务 —— 业务回滚,日志也保留。
 * 【说明】类名 EmpLog 驼峰转下划线正好是表名 emp_log,未显式加 @TableName。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmpLog {
    private Integer id; //ID
    private LocalDateTime operateTime; //操作时间
    private String info; //详细信息
}
