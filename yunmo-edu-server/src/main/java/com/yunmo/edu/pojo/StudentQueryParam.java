package com.yunmo.edu.pojo;

import lombok.Data;

/**
 * 学员分页查询条件封装
 *
 * 【作用】绑定前端"学员管理"页面的查询条件(姓名模糊、学历、班级),传给
 *         StudentMapper.selectPage 的 XML 动态 SQL(<if> 判空拼接)。
 * 【注意】三个条件都是可选的,全部为空时查全表分页。
 */
@Data
public class StudentQueryParam {
    private Integer page = 1; //页码
    private Integer pageSize = 10; //每页展示记录数
    private String name; //姓名
    private Integer degree; //学历(1:初中,2:高中,3:大专,4:本科,5:硕士,6:博士)
    private Integer clazzId; //班级ID
}
