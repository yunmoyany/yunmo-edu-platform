package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】部门 Service 实现类
//          继承 ServiceImpl<DeptMapper, Dept> 获得 MP 内置 CRUD
//          项目特有方法(带排序 findAll) + 复用父类的方法
// ============================================================

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.DeptMapper;
import com.yunmo.edu.pojo.Dept;
import com.yunmo.edu.service.DeptService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 部门 Service 实现类
 *
 * 【职责】部门单表业务:注入父类提供的 deptMapper,单表 CRUD 全部复用 ServiceImpl 的实现,
 *         只在需要"排序/补时间"的地方做薄封装。
 * 【注意】类上只有 @Service,没有 @Transactional —— 部门操作为单条 SQL,本身即原子。
 */
@Service
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements DeptService {

    /**
     * 查询所有部门(按修改时间倒序)
     */
    @Override
    public List<Dept> findAll() {
        // 构造排序条件:按修改时间倒序(LambdaQueryWrapper 方法引用绑定属性)
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Dept::getUpdateTime); // ORDER BY update_time DESC

        // 调用父类 list(wrapper):按条件查询全部
        return this.list(wrapper);
    }

    /**
     * 根据ID删除部门
     */
    @Override
    public void deleteById(Integer id) {
        // 复用父类 removeById:按主键删除
        this.removeById(id);
    }

    /**
     * 新增部门(补全创建/修改时间)
     */
    @Override
    public void add(Dept dept) {
        // 1. 补全创建/修改时间
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());

        // 2. 复用父类 save():插入(MP 自动生成 INSERT + 主键回填)
        this.save(dept);
    }

    /**
     * 根据ID查询部门(单表查询,部门无联表需求)
     */
    @Override
    public Dept getById(Integer id) {
        // 复用父类 getById:按主键查询(单表,部门无联表需求)
        return (Dept) super.getById(id);
    }

    /**
     * 修改部门(补全修改时间)
     */
    @Override
    public void update(Dept dept) {
        // 1. 补全修改时间
        dept.setUpdateTime(LocalDateTime.now());

        // 2. 复用父类 updateById():自动只更新非 null 字段
        this.updateById(dept);
    }
}
