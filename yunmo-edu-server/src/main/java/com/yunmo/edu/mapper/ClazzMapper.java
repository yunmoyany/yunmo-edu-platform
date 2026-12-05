package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】班级 Mapper:原版全是手写方法 + XML
//          改造后:
//           1. 继承 BaseMapper<Clazz> -> 获得 MP 内置的单表 CRUD:
//              insert / deleteById / updateById / selectById / selectList ...
//              (单表的增、删、改完全不用写 SQL)
//           2. 保留 3 个自定义方法,因为它们需要"联表"查询:
//              - selectPage : 分页列表,联表带出班主任姓名 + 计算开班状态
//              - getById    : 按ID查详情,联表带出班主任姓名
//              - findAll    : 查全部(下拉框用),联表带出班主任姓名
//              这些用 XML 手写 SQL,但"分页"交给 MP 插件处理:
//              (方法第一个参数是 IPage 时,分页插件自动拼 LIMIT + COUNT)
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yunmo.edu.pojo.Clazz;
import com.yunmo.edu.pojo.ClazzQueryParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 班级 Mapper(继承 BaseMapper<Clazz> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】班级表的持久层接口:单表 CRUD 由 BaseMapper 生成;
 *         三个联表查询(selectPage / getById / findAll)手写在 XML,用于带出班主任姓名。
 */
// @Mapper:让 MyBatis 扫描到这个接口并生成代理实现
@Mapper
public interface ClazzMapper extends BaseMapper<Clazz> {

    /**
     * 分页查询班级列表(联表带出班主任姓名 + 开班状态)
     *
     * 【重点】方法第一个参数必须是 IPage<Clazz> 类型,MyBatis Plus 的
     * 分页插件才会识别并自动拼接 LIMIT / COUNT 查询。
     *
     * @param page       分页对象(传入页码、每页条数;查询后 getRecords 拿数据、getTotal 拿总数)
     * @param queryParam 查询条件(班级名称模糊、结课时间范围)
     * @return 分页结果(含当前页数据 + 总记录数)
     */
    IPage<Clazz> selectPage(IPage<Clazz> page, @Param("queryParam") ClazzQueryParam queryParam);

    /**
     * 根据ID查询班级详情(联表带出班主任姓名 masterName)
     *
     * @param id 班级ID
     * @return 班级对象(含 masterName 字段)
     */
    Clazz getById(Integer id);

    /**
     * 查询所有班级(下拉框使用,联表带出班主任姓名)
     *
     * @return 班级列表
     */
    List<Clazz> findAll();
}
