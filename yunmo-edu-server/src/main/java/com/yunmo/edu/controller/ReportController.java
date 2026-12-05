package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.JobOption;
import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 报表统计 Controller
 *
 * 【职责】给前端 ECharts 图表提供统计数据:员工职位/性别/部门人数 + 学员学历/班级人数,
 *         共 5 个只读接口,全部转发给 ReportService(底层是 XML 里的 group by 统计 SQL)。
 * 【返回结构】多数接口直接返回 [{name, value}] 或 {jobList, dataList},前端零加工喂图表。
 */
@Slf4j
@RequestMapping("/report")
@RestController
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 统计员工职位人数
     */
    @GetMapping("/empJobData")
    public Result getEmpJobData(){
        log.info("统计员工职位人数");
        JobOption jobOption = reportService.getEmpJobData();
        return Result.success(jobOption);
    }

    /**
     * 统计员工性别人数
     */
    @GetMapping("/empGenderData")
    public Result getEmpGenderData(){
        log.info("统计员工性别人数");
        List<Map<String, Object>> genderList = reportService.getEmpGenderData();
        return Result.success(genderList);
    }

    /**
     * 统计各部门员工人数
     */
    @GetMapping("/empDeptData")
    public Result getEmpDeptData(){
        log.info("统计各部门员工人数");
        List<Map<String, Object>> deptList = reportService.getEmpDeptData();
        return Result.success(deptList);
    }

    /**
     * 统计学员学历分布
     */
    @GetMapping("/studentDegreeData")
    public Result getStudentDegreeData(){
        log.info("统计学员学历分布");
        List<Map<String, Object>> degreeList = reportService.getStudentDegreeData();
        return Result.success(degreeList);
    }

    /**
     * 统计各班学员人数
     */
    @GetMapping("/studentCountData")
    public Result getStudentCountData(){
        log.info("统计各班学员人数");
        Map<String, Object> countData = reportService.getStudentCountData();
        return Result.success(countData);
    }
}
