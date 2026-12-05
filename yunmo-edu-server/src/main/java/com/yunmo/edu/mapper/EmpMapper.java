package com.yunmo.edu.mapper;

// ============================================================
// 【改造点】员工 Mapper:原版混用 XML(动态更新/批量删除/联表查询)
//          和注解(@Insert/@Select/@Update)
//          改造后:
//           1. 继承 BaseMapper<Emp> 获得单表 CRUD:
//              - insert(Emp)    [主键回填: 注意 yml 里配置了 id-type: auto,
//                                 insert 后 emp.getId() 能拿到自增主键]
//              - updateById(Emp) [只更新非 null 字段, 替代原来 XML 的 <set> 动态更新]
//              - deleteByIds(...) [批量删除]
//              - selectById(...)
//           2. 保留的 XML 方法(都是联表/统计/特殊SQL, 必须手写):
//              - selectPage          : 分页联表(带部门名) —— 改自原 list
//              - getById             : 联表带出工作经历列表
//              - countEmpJobData     : 统计职位人数
//              - countEmpGenderData  : 统计性别人数
//              - countEmpDeptData    : 统计各部门人数
//              - selectByUsernamAndPassword : 登录(需要 BINARY 大小写敏感比较)
// ============================================================

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yunmo.edu.pojo.Emp;
import com.yunmo.edu.pojo.EmpQueryParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 员工 Mapper(继承 BaseMapper<Emp> 获得 MyBatis-Plus 单表 CRUD)
 *
 * 【职责】员工表的持久层接口:
 *   - 单表增删改查由 BaseMapper 自动生成(insert / updateById / delete / selectById...);
 *   - 联表分页、联表详情、分组统计、登录校验这些"框架表达不了"的 SQL 手写在 XML / 注解里。
 * 【自有方法】selectPage(分页联表带部门名)、getById(带工作经历)、countEmpJobData/GenderData/DeptData(统计)、
 *            selectByUsernamAndPassword(登录,binary 大小写敏感)。
 */
// @Mapper:MyBatis 扫描并生成代理
@Mapper
public interface EmpMapper extends BaseMapper<Emp> {

    /**
     * 分页查询员工信息(联表带出部门名称 deptName)
     *
     * 【重点】第一个参数 IPage 让 MP 分页插件自动拼 LIMIT + COUNT
     *
     * @param page        分页对象
     * @param empQueryParam 查询条件(姓名模糊、性别、入职时间范围)
     * @return 分页结果(数据 + 总数)
     */
    IPage<Emp> selectPage(IPage<Emp> page, @Param("empQueryParam") EmpQueryParam empQueryParam);

    /**
     * 根据ID查询员工 + 其工作经历列表(联表,resultMap 封装)
     *
     * @param id 员工ID
     * @return 员工对象(含 exprList 工作经历集合)
     */
    Emp getById(Integer id);

    /**
     * 统计员工职位人数(统计SQL,结果形状:pos=职位名, num=人数)
     */
    List<Map<String, Object>> countEmpJobData();

    /**
     * 统计员工性别人数(SQL结果:name=男/女, value=人数)
     */
    List<Map<String, Object>> countEmpGenderData();

    /**
     * 统计各部门员工人数(SQL结果:name=部门名, value=人数)
     */
    List<Map<String, Object>> countEmpDeptData();

    /**
     * 登录查询:按用户名+密码查询(加 BINARY 严格区分大小写)
     *
     * 注意:这个查询必须保留在 XML/注解里,因为 BINARY 关键字
     * 用 LambdaQueryWrapper 无法表达,且这是查询单条的特殊场景
     *
     * @param emp 只取 username 和 password
     * @return 员工对象(找不到返回 null)
     */
    @Select("select id, username, name, password from emp " +
            "where username = binary #{username} and password = binary #{password}")
    Emp selectByUsernamAndPassword(Emp emp);
}
