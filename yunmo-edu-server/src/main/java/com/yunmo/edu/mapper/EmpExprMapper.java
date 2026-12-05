package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】员工工作经历 Mapper:原版用 XML 手写 foreach 批量插入/删除
//          改造后继承 BaseMapper<EmpExpr> —— 批量操作改用 MP:
//           - 批量插入: 由 Service 层 ServiceImpl.saveBatch() 完成
//             (内部逐条调用 BaseMapper.insert,并自动分批,见 EmpServiceImpl)
//           - 批量删除: 由 Service 层用 LambdaQueryWrapper + delete() 完成
//             (生成 DELETE FROM emp_expr WHERE emp_id IN (...))
//          所以这个 Mapper 接口也变成空的了,batch SQL 不需要手写
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunmo.edu.pojo.EmpExpr;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工工作经历 Mapper(继承 BaseMapper<EmpExpr> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】emp_expr 表的持久层接口:单条插入/删除由 BaseMapper 提供;
 *         "批量插入/按员工批量删除"由 EmpExprServiceImpl 的 saveBatch / remove(wrapper) 完成,本接口保持为空。
 */
// @Mapper:MyBatis 扫描并生成代理
@Mapper
public interface EmpExprMapper extends BaseMapper<EmpExpr> {
    // 单表操作由 BaseMapper 提供,接口体为空
}
