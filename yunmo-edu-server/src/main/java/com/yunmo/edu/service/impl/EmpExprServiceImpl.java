package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】员工工作经历 Service 实现(新增)
// 继承 ServiceImpl<EmpExprMapper, EmpExpr> 获得 MP 的批量方法:
//   - saveBatch(list) : 批量插入(自动分批, 每批默认 1000 条)
//   - remove(wrapper) : 按条件删除
// ============================================================

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.EmpExprMapper;
import com.yunmo.edu.pojo.EmpExpr;
import com.yunmo.edu.service.EmpExprService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 员工工作经历 Service 实现类
 *
 * 【职责】为 EmpServiceImpl 提供两个批量能力:saveBatch(批量插入)、remove(wrapper)(按 emp_id 批量删);
 *         员工"新增/修改"时由 EmpServiceImpl 调用,与员工主表写在同一个事务里。
 */
@Service
public class EmpExprServiceImpl extends ServiceImpl<EmpExprMapper, EmpExpr> implements EmpExprService {

    /**
     * 批量保存工作经历(替代原版 XML 里的 foreach 批量插入)
     *
     * @param exprList 工作经历集合(调用前已设置好 empId)
     */
    @Override
    public void insertBatch(List<EmpExpr> exprList) {
        // MP 的批量插入:内部调用 BaseMapper.insert 逐条执行,
        // 并按批量大小(默认 1000)自动分批,避免一次性拼接超长 SQL
        this.saveBatch(exprList);
    }

    /**
     * 按员工ID批量删除工作经历(员工被删/工作经历重建时调用)
     *
     * @param empIds 员工ID集合
     */
    @Override
    public void deleteByEmpIds(List<Integer> empIds) {
        // 构造条件: emp_id IN (empIds)
        LambdaQueryWrapper<EmpExpr> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(EmpExpr::getEmpId, empIds);

        // MP 的条件删除:生成 DELETE FROM emp_expr WHERE emp_id IN (...)
        this.remove(wrapper);
    }
}
