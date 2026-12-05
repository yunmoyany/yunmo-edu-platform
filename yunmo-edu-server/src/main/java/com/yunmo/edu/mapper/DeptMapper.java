package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】部门 Mapper:原版全是 @Select/@Insert 注解手写 SQL
//          改造后直接继承 BaseMapper<Dept> —— 单表所有 CRUD 由
//          MyBatis Plus 自动生成:
//            insert()     -> INSERT INTO dept ...
//            deleteById() -> DELETE FROM dept WHERE id = ?
//            selectById() -> SELECT ... WHERE id = ?
//            updateById() -> UPDATE dept SET ... WHERE id = ?
//            selectList() -> SELECT ...(带条件)
//          整个接口体为空,一个方法都不用写!
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunmo.edu.pojo.Dept;
import org.apache.ibatis.annotations.Mapper;

/**
 * 部门 Mapper(继承 BaseMapper<Dept> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】部门表的持久层接口。部门没有联表/统计需求,所以改造后一个方法都不用写,
 *         全部使用 BaseMapper 的通用方法(由 DeptServiceImpl 通过 IService 调用)。
 */
// @Mapper:让 MyBatis 扫描到这个接口并生成代理实现
// 继承 BaseMapper<Dept>:泛型指定实体类型,MP 会自动推断表名(dept)、
// 主键(id)、列名(驼峰转下划线),生成全部单表 SQL
@Mapper
public interface DeptMapper extends BaseMapper<Dept> {
    // 接口体为空:所有单表操作都交给 MyBatis Plus 自动完成
}
