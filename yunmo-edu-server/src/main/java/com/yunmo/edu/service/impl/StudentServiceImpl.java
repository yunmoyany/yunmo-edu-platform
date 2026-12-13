package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】学员 Service 实现类:PageHelper -> MP 分页 + QueryWrapper
//          继承 ServiceImpl<StudentMapper, Student> + 实现 StudentService
// ============================================================

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.StudentMapper;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.Student;
import com.yunmo.edu.pojo.StudentQueryParam;
import com.yunmo.edu.service.StudentService;
import com.yunmo.edu.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 学员 Service 实现类
 *
 * 【职责】学员业务:分页(联表带班级名)、批量删除、增改(补时间)、违纪记分(原子自增)。
 * 【重点】覆写 getById(Serializable) 走联表、覆写 save(Student) 补时间(内部必须调 super.save)。
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    // Mapper:联表查询 / 违纪自增 / 统计等自定义方法调用
    @Autowired
    private StudentMapper studentMapper;

    /**
     * 分页查询学员(联表带班级名,条件:姓名模糊/学历/班级)
     */
    @Override
    public PageResult<Student> page(StudentQueryParam queryParam) {
        // ========== 【改造核心】PageHelper -> MP 分页 ==========
        // 1. 创建分页对象(页码 + 每页条数)
        //    【安全加固】边界夹紧:page>=1、1<=pageSize<=100
        Page<Student> page = new Page<>(
                PageUtils.normalizePage(queryParam.getPage()),
                PageUtils.normalizePageSize(queryParam.getPageSize()));

        // 2. 调用 XML 里的 selectPage 联表查询(IPage 自动分页 + COUNT)
        IPage<Student> result = studentMapper.selectPage(page, queryParam);

        // 3. 封装返回
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    /**
     * 批量删除学员(MP 条件构造器 + 父类 remove)
     *
     * @param ids 学员ID集合(来自路径参数 /students/{ids})
     */
    @Override
    public void deleteByIds(List<Integer> ids) {
        // ========== 【改造核心】批量删除 ==========
        // 用 LambdaQueryWrapper 的 in 条件 + 父类 remove:
        // DELETE FROM student WHERE id IN (...)
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Student::getId, ids);
        this.remove(wrapper);
    }

    /**
     * 重写父类 getById():父类只查单表(没班级名),
     * 这里走 Mapper 联表查询,编辑回显才有班级名。
     * 注意:父类签名是 T getById(Serializable id),必须保持一致
     */
    @Override
    public Student getById(Serializable id) {
        return studentMapper.getById((Integer) id);
    }

    /**
     * 重写父类 save():补全时间后再插入(返回 boolean)
     */
    @Override
    public boolean save(Student student) {
        // 1. 补全创建/修改时间
        student.setCreateTime(LocalDateTime.now());
        student.setUpdateTime(LocalDateTime.now());
        // 2. 调用父类 save()(千万不能用 this.save() 会递归)
        return super.save(student);
    }

    /**
     * 修改学员(补全修改时间后走父类 updateById)
     */
    @Override
    public void update(Student student) {
        // 1. 补全修改时间
        student.setUpdateTime(LocalDateTime.now());
        // 2. 父类 updateById():只更新非 null 字段
        this.updateById(student);
    }

    /**
     * 记一次违纪:次数+1、分数累加
     *
     * @param id    学员ID
     * @param score 本次扣分
     */
    @Override
    public void updateViolation(Integer id, Integer score) {
        // 违纪自增 SQL(无法用 Wrapper 表达),保留 XML 方法
        // 好处:column = column + 1 由数据库原子执行,避免"先查后写"的并发丢更新
        studentMapper.updateViolation(id, score);
    }
}
