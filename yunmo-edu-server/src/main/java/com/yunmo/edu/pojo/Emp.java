package com.yunmo.edu.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 员工实体(对应数据库表 emp)
 *
 * 【职责】employee 模块的核心 POJO:既承载"表字段"(用户名/密码/姓名/性别/薪资/头像/入职日期/部门ID...),
 *         也承载两个"联表出来的非表字段"(deptName、exprList)。
 * 【在系统中的角色】被 MP 的 BaseMapper/ServiceImpl 用于单表 CRUD(insert/updateById/delete),
 *                   同时作为 EmpMapper.xml 里 selectPage / getById 的映射结果类型。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
// @ToString(exclude = "password"): 日志/异常里打印 Emp 时不输出密码(脱敏)
@ToString(exclude = "password")
// @TableName: 指定表名(不加 MP 也能按类名推断,显式写出更清晰)
@TableName("emp")
public class Emp {
    private Integer id; //ID,主键
    private String username; //用户名

    /**
     * 密码
     *
     * 【安全说明】@JsonProperty(access = WRITE_ONLY):
     *   1. 反序列化(前端 -> 后端)照常接收,登录/新增员工不受影响;
     *   2. 序列化(后端 -> 前端)时永远不输出 password 字段,
     *      因此 GET /emps/{id}、GET /emps、以及 LogAspect 记录的 operate_log.methodParams
     *      都不会再把密码(哪怕是哈希串)泄露给浏览器或落进日志表。
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password; //密码(PBKDF2 哈希串)
    private String name; //姓名
    private Integer gender; //性别, 1:男, 2:女
    private String phone; //手机号
    private Integer job; //职位, 1:班主任,2:讲师,3:学工主管,4:教研主管,5:咨询师
    private Integer salary; //薪资
    private String image; //头像
    private LocalDate entryDate; //入职日期
    private Integer deptId; //关联的部门ID
    private LocalDateTime createTime; //创建时间
    private LocalDateTime updateTime; //修改时间

    // ========== 【改造关键】非数据库字段,必须加 @TableField(exist = false) ==========
    // 这两个字段是"联表查询"时临时填充的,emp 表里没有对应列。
    // 如果不标记,MyBatis Plus 的 insert/update 会把它当普通列拼进 SQL:
    //   INSERT INTO emp (..., dept_name, ...)  -> MySQL 报 Unknown column
    // exist = false 表示:这个字段不参与数据库读写,只作为 Java 内存映射。
    // 【补充】deptName 用于列表展示;exprList 既用于"查详情带出工作经历",
    //         也用于"新增/修改员工时接收前端传来的工作经历集合"(见 EmpServiceImpl.save/update)。
    @TableField(exist = false)
    private String deptName; //部门名(联表查询,emp 表无此列)

    @TableField(exist = false)
    private List<EmpExpr> exprList; //工作经历列表(联表查询,emp 表无此列)
}
