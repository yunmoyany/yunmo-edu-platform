package com.yunmo.edu.service;

// ============================================================
// 【改造点】班级 Service 接口 —— MP 官方推荐结构
//
// 继承 IService<Clazz> 后:
//   - 单表 save(T) / getById(id) / removeById(id) / updateById(T)
//     通用方法由 IService 提供(Controller 无需感知)
//   - 这里显式声明的都是"业务方法名别名",目的是让 Controller 调用
//     语义更贴近业务(deleteById / update),由实现类内部转调 IService
//
// 注意: getById 不重新声明(继承 IService),但实现类会覆写父类
//       getById(Serializable) 走联表查询带回班主任姓名。
// ============================================================

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunmo.edu.pojo.Clazz;
import com.yunmo.edu.pojo.ClazzQueryParam;
import com.yunmo.edu.pojo.PageResult;

import java.util.List;

/**
 * 班级业务 Service 接口(MyBatis-Plus 风格)
 *
 * 【职责】班级分页查询(联表带班主任姓名 + SQL 计算开班状态)、下拉列表、删除、修改。
 * 【实现类】service/impl/ClazzServiceImpl(覆写 save 补时间、覆写 getById 走联表)。
 */
public interface ClazzService extends IService<Clazz> {

    /**
     * 分页查询班级列表(联表带班主任姓名 + 开班状态)
     */
    PageResult<Clazz> page(ClazzQueryParam queryParam);

    /**
     * 查询所有班级(下拉框使用,联表带出班主任姓名)
     */
    List<Clazz> findAll();

    /**
     * 删除班级(业务别名 -> 实现类转调 IService.removeById)
     */
    void deleteById(Integer id);

    /**
     * 修改班级(业务别名 -> 实现类转调 IService.updateById)
     * 注意: 这里用 update(Clazz) 单参实体版本,不与 IService 的
     *       update(Wrapper) 冲突 —— IService 没有单参实体 update。
     */
    void updateClazz(Clazz clazz);
}
