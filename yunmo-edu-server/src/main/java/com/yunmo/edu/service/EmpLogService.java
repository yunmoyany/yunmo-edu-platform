package com.yunmo.edu.service;

import com.yunmo.edu.pojo.EmpLog;

/**
 * 员工业务日志 Service 接口
 *
 * 【职责】只暴露一个方法:把业务日志写入 emp_log 表。
 * 【调用方】EmpServiceImpl.save() 的 finally 中(记录"新增员工:xxx");
 *           实现类用 REQUIRES_NEW 独立事务,保证业务回滚时日志仍落库。
 */
public interface EmpLogService {

    /**
     * 新增一条业务日志
     *
     * @param empLog 日志实体(操作时间 + 详情文本)
     */
    public void insertLog(EmpLog empLog);

}
