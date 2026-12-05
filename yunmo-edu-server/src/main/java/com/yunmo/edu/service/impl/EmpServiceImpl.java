package com.yunmo.edu.service.impl;

// ============================================================
// 【改造点】员工 Service 实现类 —— 最核心的改造
//          1. 继承 ServiceImpl<EmpMapper, Emp> + 实现 EmpService
//          2. save() 返回 boolean(IService 约定),内部调 super.save()
//          3. 分页: PageHelper -> MP 的 Page + selectPage
//          4. 批量删除: 手写 foreach -> LambdaQueryWrapper.in + remove
//          5. 批量插入工作经历: Mapper.insertBatch -> empExprService.saveBatch
//          6. 改密码: 手写 @Update -> LambdaUpdateWrapper
//          其余保留: 登录(binary 敏感), 联表 getById
// ============================================================

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunmo.edu.mapper.EmpMapper;
import com.yunmo.edu.pojo.*;
import com.yunmo.edu.service.EmpExprService;
import com.yunmo.edu.service.EmpLogService;
import com.yunmo.edu.service.EmpService;
import com.yunmo.edu.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 员工 Service 实现类(项目最核心的改造类)
 *
 * 【职责】
 *   1. 单表 CRUD:直接复用 ServiceImpl 的 save / updateById / remove / list(由 BaseMapper 生成 SQL);
 *   2. 分页:new Page<> + 自定义 selectPage(IPage 触发分页插件);
 *   3. 一对多维护:新增/修改员工时同步维护 emp_expr 工作经历(先删后插);
 *   4. 登录/改密码:登录走 XML 的 binary 大小写敏感查询,改密码走 LambdaUpdateWrapper。
 * 【事务】save/delete/update 标了 @Transactional(rollbackFor = Exception.class),
 *         保证 emp 与 emp_expr 两张表的写操作"同生共死"。
 */
@Slf4j
@Service
public class EmpServiceImpl extends ServiceImpl<EmpMapper, Emp> implements EmpService {

    // Mapper:联表查询/统计等自定义方法调用
    @Autowired
    private EmpMapper empMapper;
    // 工作经历 Service:批量插入走 MP 的 saveBatch
    @Autowired
    private EmpExprService empExprService;
    // 操作日志 Service
    @Autowired
    private EmpLogService empLogService;

    /**
     * 分页查询员工(联表带部门名,条件:姓名模糊/性别/入职时间范围)
     *
     * @param empQueryParam 分页参数 + 查询条件
     * @return PageResult(total + 当前页数据)
     */
    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
        // ========== 【改造核心1】PageHelper -> MP 分页 ==========
        // 1. 创建分页对象(页码 + 每页条数)
        Page<Emp> page = new Page<>(empQueryParam.getPage(), empQueryParam.getPageSize());

        // 2. 调用 XML 里的 selectPage 联表查询(IPage 自动分页)
        IPage<Emp> result = empMapper.selectPage(page, empQueryParam);

        // 3. 封装返回
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    /**
     * 新增员工(基本信息 + 工作经历),失败整体回滚
     *
     * @param emp 员工对象,其中 exprList 为前端传来的工作经历集合
     * @return true(与 IService 约定一致)
     */
    @Transactional(rollbackFor = {Exception.class}) // 事务:任一异常整体回滚
    @Override
    public boolean save(Emp emp) {
        // ========== 【改造核心】save 签名 void -> boolean ==========
        // 因为继承 ServiceImpl 后,"save" 是 IService 的方法(返回 boolean),
        // 必须 override 同签名,否则编译报"返回类型不兼容"
        try {
            // 1. 补全时间,调用 super.save() 插入(千万不能 this.save()!)
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            super.save(emp);

            // 2. 保存工作经历:先补 empId,再批量插入
            List<EmpExpr> exprList = emp.getExprList();
            if (!CollectionUtils.isEmpty(exprList)) {
                // emp.getId() 是插入后回填的自增主键(yml 里 id-type: auto)
                exprList.forEach(expr -> expr.setEmpId(emp.getId()));
                empExprService.insertBatch(exprList); // MP 的 saveBatch
            }
        } finally {
            // 记录操作日志(无论如何执行,事务独立)
            // 说明:EmpLogServiceImpl.insertLog 标了 REQUIRES_NEW,
            //       所以即使上面的业务事务回滚,这条日志也会单独提交
            EmpLog empLog = new EmpLog(null, LocalDateTime.now(), "新增员工:" + emp);
            empLogService.insertLog(empLog);
        }
        return true; // 插入成功
    }

    /**
     * 批量删除员工(同时删除这批员工的工作经历)
     *
     * @param ids 员工ID集合(来自 query 参数 ids)
     */
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(List<Integer> ids) {
        // ========== 【改造核心2】批量删除 ==========
        // 1. 删员工基本信息: LambdaQueryWrapper + in 条件 + remove
        //    生成: DELETE FROM emp WHERE id IN (...)
        empMapper.delete(new LambdaQueryWrapper<Emp>().in(Emp::getId, ids));

        // 2. 删该批员工的工作经历
        empExprService.deleteByEmpIds(ids);
    }

    /**
     * 根据ID查询员工详情(含工作经历列表,编辑回显用)
     */
    @Override
    public Emp getInfo(Integer id) {
        // 联表查询(带出工作经历列表),保留 XML
        return empMapper.getById(id);
    }

    /**
     * 修改员工:更新基本信息 + 工作经历"先删后插"重建
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        // 1. 修改员工基本信息: 父类 updateById 自动只更新非 null 字段
        emp.setUpdateTime(LocalDateTime.now());
        this.updateById(emp);

        // 2. 工作经历: 先按员工ID删旧的,再加新的
        empExprService.deleteByEmpIds(Arrays.asList(emp.getId()));
        List<EmpExpr> exprList = emp.getExprList();
        if (!CollectionUtils.isEmpty(exprList)) {
            exprList.forEach(expr -> expr.setEmpId(emp.getId()));
            empExprService.insertBatch(exprList);
        }
    }

    /**
     * 查询全部员工(下拉框用)
     */
    @Override
    public List<Emp> findAll() {
        // 父类 list():查询全部(下拉框/回调用)
        return this.list();
    }

    /**
     * 登录:按用户名+密码查询(binary 大小写敏感),命中则签发 JWT
     *
     * @param emp 只用到 username / password
     * @return 登录信息(含 token);账号或密码错误返回 null
     */
    @Override
    public LoginInfo login(Emp emp) {
        // 登录:保持 binary 大小写敏感查询
        Emp e = empMapper.selectByUsernamAndPassword(emp);
        if (e != null) {
            log.info("登录成功，员工: {}", e.getName());
            // 生成 JWT 令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", e.getId());
            claims.put("username", e.getUsername());
            claims.put("name", e.getName());
            String token = JwtUtils.generateJwt(claims);
            return new LoginInfo(e.getId(), e.getUsername(), e.getName(), token);
        }
        return null;
    }

    /**
     * 修改密码(员工改自己的密码):先校验旧密码,再更新为新密码
     *
     * @param id     当前登录员工ID(由 Controller 从 token 解析)
     * @param oldPwd 旧密码(明文比对)
     * @param newPwd 新密码
     * @return 1成功; 0旧密码错误; -1员工不存在
     */
    @Override
    public int updatePwd(Integer id, String oldPwd, String newPwd) {
        // 1. 查询该员工数据库中的密码(联表查详情)
        Emp e = empMapper.getById(id);
        if (e == null) {
            return -1; // 员工不存在
        }
        // 2. 校验旧密码
        // 【注意】密码在库里是明文存储,这里是明文 equals 比对(教学项目简化,未做 BCrypt/MD5+盐)
        if (!e.getPassword().equals(oldPwd)) {
            return 0; // 旧密码错误
        }
        // ========== 【改造核心3】改密码 ==========
        // 用 LambdaUpdateWrapper 构造 SET / WHERE:
        // UPDATE emp SET password = ?, update_time = now() WHERE id = ?
        LambdaUpdateWrapper<Emp> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Emp::getId, id)                                  // WHERE id = ?
              .set(Emp::getPassword, newPwd)                        // SET password = ?
              .set(Emp::getUpdateTime, LocalDateTime.now());        // SET update_time
        this.update(wrapper); // 父类 update(Wrapper) 执行

        return 1; // 修改成功
    }
}
