package com.yunmo.edu.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 职位统计结果封装(报表用)
 *
 * 【作用】ECharts 柱状图需要"两个平行数组":类目轴 + 数据轴,
 *         因此把 SQL 查出的 [{pos, num}] 拆成 {jobList:[职位...], dataList:[人数...]} 返回前端。
 * 【说明】这里用原始 List(未加泛型)是课程写法,实际存的是 List<Object>。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobOption {

    private List jobList; //职位列表
    private List dataList; //数据列表

}
