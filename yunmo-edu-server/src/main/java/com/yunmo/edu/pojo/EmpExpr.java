package com.yunmo.edu.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 工作经历
 *
 * 【职责】emp_expr 表的实体:一个员工对应多条工作经历(一对多),
 *         在 Emp.exprList(联表查询结果)和"新增/修改员工"的入参中使用。
 */
@Data
// @TableName: 指定实体对应的数据库表名(不加也可,MP 默认按类名驼峰转下划线
// 这里显式声明,教学清楚明了)
@TableName("emp_expr")
public class EmpExpr {
    private Integer id; //ID
    private Integer empId; //员工ID

    // ========== 【改造关键】begin / end 是 MySQL 保留关键字 ==========
    // MP 自动生成 SQL 时,列名不加反引号会报语法错误:
    //   INSERT INTO emp_expr (emp_id, begin, end, ...) -- ERROR! begin/end 被当关键字
    // 通过 @TableField 把列名用反引号包裹成 "`begin`"/"`end`",
    // MySQL 才把它当普通列名处理。这是实体遇到关键字列的标准解法。
    @TableField("`begin`")
    private LocalDate begin; //开始时间

    @TableField("`end`")
    private LocalDate end; //结束时间

    private String company; //公司名称
    private String job; //职位
}
