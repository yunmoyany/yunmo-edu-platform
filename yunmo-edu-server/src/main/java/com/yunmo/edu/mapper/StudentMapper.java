package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】学员 Mapper:原版手写 insert/update/deleteByIds + 联表查询
//          改造后:
//           1. 继承 BaseMapper<Student> 获得单表 CRUD:
//              - insert(Student)     [替代 XML 里 useGeneratedKeys 的 insert]
//              - updateById(Student) [替代 XML 里 <set> 动态更新]
//              - delete(wrapper.in(...)) [替代 foreach 批量删除, 由 Service 层完成]
//           2. 保留的 XML 方法(联表 / SQL自增 / 统计):
//              - selectPage           : 分页联表(带班级名) —— 改自原 list
//              - getById              : 联表带出班级名 clazzName
//              - updateViolation      : violation_count+1 这种自增无法用 Wrapper
//              - countStudentDegreeData / countStudentCountData : 统计
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yunmo.edu.pojo.Student;
import com.yunmo.edu.pojo.StudentQueryParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 学员 Mapper(继承 BaseMapper<Student> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】学员表的持久层接口:单表 CRUD 由 BaseMapper 生成;
 *         联表分页/详情、违纪自增、两项统计手写在 XML(见 StudentMapper.xml)。
 */
// @Mapper:MyBatis 扫描
@Mapper
public interface StudentMapper extends BaseMapper<Student> {

    /**
     * 分页查询学员列表(联表带出班级名称 clazzName)
     *
     * @param page       分页对象(IPage 触发自动分页)
     * @param queryParam 查询条件(姓名模糊、学历、班级)
     * @return 分页结果
     */
    IPage<Student> selectPage(IPage<Student> page, @Param("queryParam") StudentQueryParam queryParam);

    /**
     * 根据ID查询学员详情(联表带出班级名 clazzName, 编辑回显用)
     */
    Student getById(Integer id);

    /**
     * 记一次违纪: violation_count+1, violation_score+分值
     * (这种"在原值上加"的 SQL 用 Wrapper 不好表达, 保留 XML)
     */
    void updateViolation(@Param("id") Integer id, @Param("score") Integer score);

    /**
     * 统计学员学历分布(按学历分组)
     */
    List<Map<String, Object>> countStudentDegreeData();

    /**
     * 统计各班学员人数(按班级分组, 未分班归入'未分班')
     */
    List<Map<String, Object>> countStudentCountData();
}
