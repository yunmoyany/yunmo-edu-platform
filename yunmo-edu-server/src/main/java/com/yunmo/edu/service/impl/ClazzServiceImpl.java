package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】班级 Service 实现类
//          1. 继承 ServiceImpl<ClazzMapper, Clazz> + 实现 ClazzService
//          2. save() 返回 boolean(IService 约定),内部调 super.save()
//          3. getById() 覆写走联表(带班主任姓名)
//          4. deleteById / updateClazz 是业务别名,转调父类 MP 方法
// ============================================================

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.ClazzMapper;
import com.yunmo.edu.pojo.Clazz;
import com.yunmo.edu.pojo.ClazzQueryParam;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.service.ClazzService;
import com.yunmo.edu.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 班级 Service 实现类
 *
 * 【职责】班级业务:分页(联表 + SQL 算开班状态)、下拉列表(联表带班主任)、删除、修改;
 *         单表 save/removeById/updateById 复用 ServiceImpl 能力。
 * 【重点】覆写了父类的 save(Clazz) 与 getById(Serializable) ——
 *         前者补时间字段,后者改走联表查询(父类只查单表,拿不到班主任姓名)。
 */
// @Service:Spring 业务层组件
@Service
public class ClazzServiceImpl extends ServiceImpl<ClazzMapper, Clazz> implements ClazzService {

    // 依赖注入 Mapper(联表 selectPage / getById / findAll 需要)
    @Autowired
    private ClazzMapper clazzMapper;

    /**
     * 重写父类 save():补全时间后调用 super.save() 完成插入
     * (千万不能用 this.save(),否则无限递归)
     */
    @Override
    public boolean save(Clazz clazz) {
        // 1. 补全创建/修改时间
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        // 2. 调用父类 ServiceImpl.save()
        return super.save(clazz);
    }

    /**
     * 分页查询班级(联表带班主任姓名,开班状态由 SQL 现算)
     */
    @Override
    public PageResult<Clazz> page(ClazzQueryParam queryParam) {
        // ========== 【改造核心】MP 分页 ==========
        // 2. 创建分页对象(页码 + 每页条数)
        //    (PaginationInnerInterceptor 自动拼 LIMIT + COUNT)
        //    【安全加固】边界夹紧:page>=1、1<=pageSize<=100
        Page<Clazz> page = new Page<>(
                PageUtils.normalizePage(queryParam.getPage()),
                PageUtils.normalizePageSize(queryParam.getPageSize()));

        // 2. 调用 Mapper 联表分页查询(IPage 触发插件)
        IPage<Clazz> result = clazzMapper.selectPage(page, queryParam);

        // 3. 封装返回
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    /**
     * 根据ID删除班级(业务别名,转调父类 removeById)
     */
    @Override
    public void deleteById(Integer id) {
        // 业务别名 -> 转调父类 removeById(MP 生成 DELETE WHERE id=?)
        this.removeById(id);
    }

    /**
     * 重写父类 getById():父类只查单表,这里走联表带班主任姓名
     * 注意: 父类签名是 T getById(Serializable id)
     */
    @Override
    public Clazz getById(Serializable id) {
        return clazzMapper.getById((Integer) id);
    }

    /**
     * 修改班级(业务别名,补时间后转调父类 updateById)
     */
    @Override
    public void updateClazz(Clazz clazz) {
        // 1. 补全修改时间
        clazz.setUpdateTime(LocalDateTime.now());
        // 2. 业务别名 -> 转调父类 updateById(只更新非 null 字段)
        this.updateById(clazz);
    }

    /**
     * 查询所有班级(下拉框用,联表带班主任姓名)
     */
    @Override
    public List<Clazz> findAll() {
        // 下拉框需要班主任姓名,走 Mapper 联表查询
        return clazzMapper.findAll();
    }
}
