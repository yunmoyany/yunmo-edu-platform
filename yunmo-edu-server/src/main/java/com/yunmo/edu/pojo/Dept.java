package com.yunmo.edu.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 部门实体(对应数据库表 dept)
 *
 * 【说明】类名 Dept 经 MP 驼峰转下划线规则正好等于表名 dept,因此本类未加 @TableName;
 *         部门是最简单的单表模块(字段全部对应真实列,没有联表冗余字段)。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dept {
    // 部门ID(主键,数据库自增,插入后 MP 回填到实体)
    private Integer id;
    // 部门名称(重名依赖数据库唯一约束拦截,由全局异常处理器提示"xx 已存在")
    private String name;
    // 创建时间(Service 层新增时补全)
    private LocalDateTime createTime;
    // 修改时间(新增/修改时补全,列表按它倒序)
    private LocalDateTime updateTime;
}
