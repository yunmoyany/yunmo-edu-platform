package com.yunmo.edu.pojo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 员工分页查询条件封装
 *
 * 【作用】Controller 方法形参写 EmpQueryParam 时,Spring MVC 自动把 URL 上的
 *         query 参数(page/pageSize/name/gender/begin/end)按同名规则绑定到本对象,
 *         再由它一路传给 Mapper 的 XML 动态 SQL(<if> 判空拼条件)。
 * 【注意】page/pageSize 给了默认值,前端不传时按第 1 页、每页 10 条处理。
 */
@Data
public class EmpQueryParam {
    private Integer page = 1; //页码
    private Integer pageSize = 10; //每页展示记录数
    private String name; //姓名
    private Integer gender; //性别
    // @DateTimeFormat:把"yyyy-MM-dd"格式的字符串参数转成 LocalDate
    // (query 参数是字符串,不加这个注解 Spring 无法自动转 LocalDate)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin; //入职时间-开始
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end; //入职时间-结束
}
