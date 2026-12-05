package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】员工操作日志 Mapper:原版用 @Insert 注解手写一条 SQL
//          改造后继承 BaseMapper<EmpLog> —— 单条 insert 由 MP 自动生成
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunmo.edu.pojo.EmpLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工业务日志 Mapper(继承 BaseMapper<EmpLog> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】emp_log 表的持久层接口:只有插入需求,BaseMapper.insert 足够,接口体为空。
 * 【调用链】EmpServiceImpl.save → EmpLogServiceImpl.insertLog(REQUIRES_NEW)→ BaseMapper.insert。
 */
// @Mapper:MyBatis 扫描并生成代理
// 继承 BaseMapper<EmpLog>:自动获得 insert(EmpLog) 等方法
@Mapper
public interface EmpLogMapper extends BaseMapper<EmpLog> {
    // 单表插入由 MP 自动完成,无需手写任何方法
}
