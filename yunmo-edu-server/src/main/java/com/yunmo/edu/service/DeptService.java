package com.yunmo.edu.service;

// ============================================================
// 【改造点】部门 Service 接口 —— MP 官方推荐结构
// 继承 IService<Dept>:单表的 save/removeById/updateById/getById
// 通用方法由 IService 提供;这里只保留项目特有方法(带排序的 findAll)。
// ============================================================

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunmo.edu.pojo.Dept;

import java.util.List;

/**
 * 部门业务 Service 接口(MyBatis-Plus 风格)
 *
 * 【职责】部门单表业务:列表(按修改时间倒序)、增删改查。
 * 【说明】这里声明的 deleteById/add/getById/update 实际都是 IService 通用能力的"业务别名",
 *         保留声明是为了让 Controller 调用语义清晰,实现类内部转调父类方法。
 */
public interface DeptService extends IService<Dept> {

    /**
     * 查询所有部门(按修改时间倒序)
     */
    List<Dept> findAll();

    /**
     * 根据ID删除部门
     * (继承自 IService.removeById,这里保留声明便于阅读,亦可省略)
     */
    void deleteById(Integer id);

    /**
     * 新增部门(补全时间字段)
     * (继承自 IService.save,这里保留声明便于阅读)
     */
    void add(Dept dept);

    /**
     * 根据ID查询部门
     * (继承自 IService.getById)
     */
    Dept getById(Integer id);

    /**
     * 修改部门(补全时间字段)
     * (继承自 IService.updateById)
     */
    void update(Dept dept);
}
