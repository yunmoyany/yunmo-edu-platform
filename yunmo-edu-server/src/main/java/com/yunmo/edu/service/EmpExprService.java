package com.yunmo.edu.service;

// ============================================================
// 【改造点】员工工作经历 Service 接口(新增)
// 原版: EmpServiceImpl 直接注入 EmpExprMapper,手动调 insertBatch/deleteByEmpIds
// 改造后: 由于 MP 的批量插入 (saveBatch) 和条件删除 (remove) 都是
//         Service 层能力(Mapper 的 BaseMapper 没有批量插入),
//         所以单独建一个 Service 接口,由实现类暴露这两个批量方法
// ============================================================

import com.yunmo.edu.pojo.EmpExpr;

import java.util.List;

/**
 * 员工工作经历 Service 接口
 *
 * 【职责】把"工作经历的批量插入/按员工批量删除"这两个批量能力暴露给 EmpServiceImpl 使用
 *         (批量插入是 ServiceImpl 层能力,BaseMapper 只有单条 insert)。
 * 【实现类】service/impl/EmpExprServiceImpl(saveBatch / remove(wrapper))。
 */
public interface EmpExprService {

    /**
     * 批量保存员工工作经历(MP 的 saveBatch 自动分批执行 INSERT)
     *
     * @param exprList 工作经历集合(已设置好 empId)
     */
    void insertBatch(List<EmpExpr> exprList);

    /**
     * 根据员工ID集合批量删除工作经历
     *
     * @param empIds 员工ID集合
     */
    void deleteByEmpIds(List<Integer> empIds);
}
