package com.yunmo.edu.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学员实体(对应数据库表 student)
 *
 * 【职责】学员模块的 POJO:学号/性别/身份证/学历/毕业时间/班级ID 等表字段,
 *         加上 clazzName(联表查出的班级名,非表字段)。
 * 【注意】violationCount/violationScore 是真实列 —— 违纪记分走 XML 里的
 *         "violation_count = violation_count + 1" 原子自增,不能用 updateById 固定值更新。
 */
@Data
// @TableName: 显式指定表名
@TableName("student")
public class Student {
    private Integer id; //ID
    private String name; //姓名
    private String no; //学号
    private Integer gender; //性别(1: 男 , 2: 女)
    private String phone; //手机号
    private String idCard; //身份证号
    private Integer isCollege; //是否是院校学生 (1: 是, 0: 否)
    private String address; //联系地址
    private Integer degree; //学历(1:初中,2:高中,3:大专,4:本科,5:硕士,6:博士)
    private LocalDate graduationDate; //毕业时间
    private Integer clazzId; //班级ID
    private Integer violationCount; //违纪次数
    private Integer violationScore; //违纪扣分
    private LocalDateTime createTime; //创建时间
    private LocalDateTime updateTime; //更新时间

    // @TableField(exist = false): 非数据库字段,联表查询才有
    // (否则 MP 的 insert/update 会找 clazz_name 列报错)
    @TableField(exist = false)
    private String clazzName; //班级名称(联表查询, student 表无此列)
}
