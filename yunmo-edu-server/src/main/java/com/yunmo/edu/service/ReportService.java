package com.yunmo.edu.service;

import com.yunmo.edu.pojo.JobOption;

import java.util.List;
import java.util.Map;

/**
 * 报表统计 Service 接口
 *
 * 【职责】为前端 ECharts 提供 5 个统计数据:员工职位/性别/部门人数、学员学历分布、班级人数。
 * 【实现方式】不落统计表,每次请求实时 group by 查询(数据量小),SQL 在 EmpMapper.xml / StudentMapper.xml。
 */
public interface ReportService {
    /**
     * 统计员工职位人数
     */
    JobOption getEmpJobData();

    /**
     * 统计员工性别人数
     */
    List<Map<String, Object>> getEmpGenderData();

    /**
     * 统计各部门员工人数
     */
    List<Map<String, Object>> getEmpDeptData();

    /**
     * 统计学员学历分布
     */
    List<Map<String, Object>> getStudentDegreeData();

    /**
     * 统计各班学员人数
     */
    Map<String, Object> getStudentCountData();
}
