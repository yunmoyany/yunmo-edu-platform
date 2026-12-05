package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.OperateLog;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.service.LogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志管理
 *
 * 【职责】只提供日志查询:GET /log/page 分页查询 operate_log 表(联表带操作人姓名),
 *         日志的"写入"由 LogAspect 切面自动完成,本 Controller 不写日志。
 * 【注意】LogAspect 的切点特意排除了本类,避免"查日志"这个动作又被记一条日志。
 */
@Slf4j
@RestController
@RequestMapping("/log")
public class LogController {

    @Autowired
    private LogService logService;

    /**
     * 操作日志分页查询
     */
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("操作日志分页查询: page={}, pageSize={}", page, pageSize);
        PageResult<OperateLog> pageResult = logService.page(page, pageSize);
        return Result.success(pageResult);
    }
}
