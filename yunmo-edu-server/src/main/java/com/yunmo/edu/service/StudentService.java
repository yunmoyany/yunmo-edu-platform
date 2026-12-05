package com.yunmo.edu.service;

// ============================================================
// 【改造点】学员 Service 接口 —— MP 官方推荐结构
// 继承 IService<Student> 单表 CRUD;保留项目特有方法。
// 注意 save() 签名变成 boolean(继承自 IService),不再重新声明。
// ============================================================

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.Student;
import com.yunmo.edu.pojo.StudentQueryParam;

import java.util.List;

/**
 * 学员业务 Service 接口(MyBatis-Plus 风格)
 *
 * 【职责】学员分页(联表带班级名)、批量删除、修改、违纪记分;
 *         getById(Serializable) 由实现类覆写为联表查询,用于编辑回显班级名。
 */
public interface StudentService extends IService<Student> {

    /**
     * 分页查询学员(联表带班级名)
     */
    PageResult<Student> page(StudentQueryParam queryParam);

    /**
     * 批量删除学员
     */
    void deleteByIds(List<Integer> ids);

    /**
     * 根据ID查询学员详情(联表带班级名,编辑回显)
     * 【改造点】不在此重新声明 —— 继承 IService 的 T getById(Serializable id),
     * 实现类会覆写它走联表查询带回班级名
     */

    /**
     * 修改学员(补全时间后更新)
     * 【改造点】原本是 void update(Student),IService 无单参 update(T),
     * 这里保留声明作业务方法,实现类内部调 updateById
     */
    void update(Student student);

    /**
     * 记一次违纪(次数+1、分数累加,SQL自增保留XML)
     */
    void updateViolation(Integer id, Integer score);
}
