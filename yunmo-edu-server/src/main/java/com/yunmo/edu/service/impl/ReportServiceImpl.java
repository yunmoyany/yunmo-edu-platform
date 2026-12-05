package com.yunmo.edu.service.impl;

import com.yunmo.edu.mapper.EmpMapper;
import com.yunmo.edu.mapper.StudentMapper;
import com.yunmo.edu.pojo.JobOption;
import com.yunmo.edu.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 报表统计 Service 实现类
 *
 * 【职责】调用两个 Mapper 里的 group by 统计 SQL,把结果整理成前端 ECharts 需要的形状:
 *         - 职位统计:拆成 {jobList:[职位], dataList:[人数]}
 *         - 性别/部门/学历:直接返回 [{name, value}] 或 [{pos, num}]
 *         - 班级人数:拆成 {clazzList:[班级名], dataList:[人数]}(LinkedHashMap 保序)
 */
@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private StudentMapper studentMapper;

    /**
     * 统计员工职位人数(拆成"类目 + 数据"两个平行数组)
     */
    @Override
    public JobOption getEmpJobData() {
        //1. 调用mapper接口, 获取统计数据
        List<Map<String, Object>> list = empMapper.countEmpJobData(); //map: pos=教研主管, num=1

        //2. 组装结果, 并返回
        List<Object> jobList = list.stream().map(dataMap -> dataMap.get("pos")).toList();
        List<Object> dataList = list.stream().map(dataMap -> dataMap.get("num")).toList();

        return new JobOption(jobList, dataList);
    }

    /**
     * 统计员工性别人数(SQL 已把 1/2 翻译成"男性员工/女性员工")
     */
    @Override
    public List<Map<String, Object>> getEmpGenderData() {
        return empMapper.countEmpGenderData();
    }

    /**
     * 统计各部门员工人数(无部门的员工归入"未分配")
     */
    @Override
    public List<Map<String, Object>> getEmpDeptData() {
        return empMapper.countEmpDeptData();
    }

    /**
     * 统计学员学历分布(SQL 把 1~6 翻译成初中~博士)
     */
    @Override
    public List<Map<String, Object>> getStudentDegreeData() {
        return studentMapper.countStudentDegreeData();
    }

    /**
     * 统计各班学员人数(未分班的归入"未分班")
     */
    @Override
    public Map<String, Object> getStudentCountData() {
        //1. 查询各班人数统计数据
        List<Map<String, Object>> list = studentMapper.countStudentCountData();

        //2. 组装成 {clazzList: [班级名...], dataList: [人数...]} 结构
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("clazzList", list.stream().map(m -> m.get("name")).toList());
        result.put("dataList", list.stream().map(m -> m.get("value")).toList());
        return result;
    }
}
