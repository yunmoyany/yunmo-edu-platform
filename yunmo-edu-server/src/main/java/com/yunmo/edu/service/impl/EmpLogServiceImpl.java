package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】员工操作日志 Service:原版手动调 Mapper.insert
//          改造后继承 ServiceImpl,insert 直接调父类方法
// ============================================================

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.EmpLogMapper;
import com.yunmo.edu.pojo.EmpLog;
import com.yunmo.edu.service.EmpLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 员工业务日志 Service 实现类
 *
 * 【职责】把 EmpLog 写入 emp_log 表;核心是事务传播行为 REQUIRES_NEW ——
 *         日志必须独立提交,不能跟着业务事务回滚消失(审计需求)。
 */
// @Service:Spring 业务层组件
@Service
public class EmpLogServiceImpl extends ServiceImpl<EmpLogMapper, EmpLog> implements EmpLogService {

    // @Transactional(propagation = REQUIRES_NEW):
    // 强制这个方法在一个"新事务"中运行 —— 即使外层业务事务回滚,
    // 操作日志也已提交(日志不能跟着业务一起消失)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void insertLog(EmpLog empLog) {
        // 调用父类 save():执行插入(走 BaseMapper.insert)
        this.save(empLog);
    }
}
