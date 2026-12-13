package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】操作日志 Service:PageHelper -> MP 分页
// ============================================================

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.LogMapper;
import com.yunmo.edu.pojo.OperateLog;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.service.LogService;
import com.yunmo.edu.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 操作日志 Service 实现类
 *
 * 【职责】日志分页查询:new Page<> 交给 LogMapper.selectPage(联表带操作人姓名),
 *         再用 PageResult 封装返回。写入操作不在这里(见 LogAspect)。
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, OperateLog> implements LogService {

    @Autowired
    private LogMapper logMapper;

    /**
     * 分页查询操作日志
     *
     * @param page     页码(Controller 默认 1)
     * @param pageSize 每页条数(Controller 默认 10)
     */
    @Override
    public PageResult<OperateLog> page(Integer page, Integer pageSize) {
        // ========== 【改造核心】PageHelper -> MP 分页 ==========
        // 1. 创建分页对象
        // 【安全加固】边界夹紧:page>=1、1<=pageSize<=100
        Page<OperateLog> pageObj = new Page<>(
                PageUtils.normalizePage(page), PageUtils.normalizePageSize(pageSize));

        // 2. 调用 XML 里的 selectPage 联表查询(IPage 自动分页 + COUNT)
        IPage<OperateLog> result = logMapper.selectPage(pageObj);

        // 3. 封装返回
        return new PageResult<>(result.getTotal(), result.getRecords());
    }
}
