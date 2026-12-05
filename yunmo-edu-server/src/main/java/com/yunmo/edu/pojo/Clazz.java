package com.yunmo.edu.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 班级实体(对应数据库表 clazz)
 *
 * 【职责】班级模块的 POJO:id/教室/开班日期/结课日期/班主任ID/学科等表字段,
 *         外加两个"非表"字段:masterName(联表查出的班主任姓名)、status(SQL 里按日期算出的开班状态)。
 * 【注意】beginDate/endDate 用的是 String(存 yyyy-MM-dd 文本),与 Emp 的 LocalDate 风格不同,
 *         这是课程原有的实体设计,保持不动。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
// @TableName: 显式指定表名
@TableName("clazz")
public class Clazz {
    private Integer id;
    private String name;
    private String room;
    private String beginDate; //开班日期(存 String 格式 yyyy-MM-dd)
    private String endDate;   //结课日期
    private Integer masterId; //班主任ID
    private Integer subject;  //学科
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // @TableField(exist = false): 以下两个是联表查询/计算出来的附加字段,
    // clazz 表没有对应列。不加这个注解, MP 的 insert/update 会报
    // Unknown column 'master_name' 之类的错。
    @TableField(exist = false)
    private String masterName; //班主任名字(联表查询, clazz 表无此列)

    @TableField(exist = false)
    private String status;  //状态(未开班/已开班/已结课,SQL 计算,非表列)
}
