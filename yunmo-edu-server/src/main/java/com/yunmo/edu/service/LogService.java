package com.yunmo.edu.service;

import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.OperateLog;

/**
 * 操作日志 Service 接口
 *
 * 【职责】操作日志分页查询(联表带出操作人姓名);日志写入不经过本接口,
 *         而是由 LogAspect 直接调 LogMapper.insert 完成。
 */
public interface LogService {

    /**
     * 分页查询操作日志
     */
    PageResult<OperateLog> page(Integer page, Integer pageSize);
}
