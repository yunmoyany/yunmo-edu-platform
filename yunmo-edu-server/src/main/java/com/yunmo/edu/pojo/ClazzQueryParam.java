package com.yunmo.edu.pojo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 班级分页查询条件封装
 *
 * 【作用】绑定前端"班级管理"页面的查询条件(班级名称模糊 + 结课时间范围),
 *         传给 ClazzMapper.selectPage 的 XML 动态 SQL。
 * 【注意】前端传的是"结课时间"范围的起止日期;SQL 里用 begin 与 end_date 比较、
 *         end 与 begin_date 比较(两条件同时成立,即班级时间段与查询区间有交集)。
 */
@Data
public class ClazzQueryParam {
    private Integer page = 1; //页码
    private Integer pageSize = 10; //每页展示记录数
    private String name; //班级名称
    // @DateTimeFormat:字符串参数 "yyyy-MM-dd" -> LocalDate
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin; //结课时间-开始
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end; //结课时间-结束
}
