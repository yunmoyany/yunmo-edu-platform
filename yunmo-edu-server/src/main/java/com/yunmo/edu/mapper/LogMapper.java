package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】操作日志 Mapper:原版手写 list() + insert
//          改造后:
//           1. 继承 BaseMapper<OperateLog> 获得单表 insert(记录日志用)
//           2. 保留 selectPage:因为日志列表要联表查出"操作人姓名"
//              (login_info 表),所以保留 XML 手写 SQL,分页交给 MP 插件
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yunmo.edu.pojo.OperateLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 Mapper(继承 BaseMapper<OperateLog> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】operate_log 表的持久层接口:
 *   - insert(BaseMapper 提供)供 LogAspect 切面写日志;
 *   - 分页查询 selectPage 手写在 XML,因为要联表带出操作人姓名。
 */
// @Mapper:MyBatis 扫描
@Mapper
public interface LogMapper extends BaseMapper<OperateLog> {

    /**
     * 分页查询操作日志(联表查出操作人姓名、格式化成可读动作描述)
     *
     * 【重点】第一个参数 IPage -> MP 分页插件自动拼 LIMIT + COUNT
     *
     * @param page 分页对象
     * @return 分页结果(数据 + 总数)
     */
    IPage<OperateLog> selectPage(IPage<OperateLog> page);
}
