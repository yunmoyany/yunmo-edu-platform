package com.yunmo.edu.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果封装类
 *
 * 【作用】Service 把 MP 的 IPage 结果"翻译"成前端约定的结构 {total, rows} 返回。
 * 【与 IPage 的关系】total = IPage.getTotal()(由分页插件自动生成的 COUNT 查询得到),
 *                    rows  = IPage.getRecords()(当前页数据)。
 *
 * @param <T> 每行数据的实体类型(如 Emp / Clazz / Student / OperateLog)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    // 总记录数
    private Long total;
    // 当前页数据列表
    private List<T> rows;
}
