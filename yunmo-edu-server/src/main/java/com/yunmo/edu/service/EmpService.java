package com.yunmo.edu.service;

// ============================================================
// 【改造点】员工 Service 接口 —— MP 官方推荐结构
// 继承 IService<Emp> 获得单表 CRUD,保留项目特有业务方法
// ============================================================

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunmo.edu.pojo.Emp;
import com.yunmo.edu.pojo.EmpQueryParam;
import com.yunmo.edu.pojo.LoginInfo;
import com.yunmo.edu.pojo.PageResult;

import java.util.List;

/**
 * 员工业务 Service 接口(MyBatis-Plus 风格)
 *
 * 【职责】定义员工模块的业务契约:分页/批量删除/详情/修改/下拉/登录/改密码;
 *         单表通用方法(save/remove/saveBatch/getById/list...)由父接口 IService 提供,不再声明。
 * 【实现类】service/impl/EmpServiceImpl。
 */
public interface EmpService extends IService<Emp> {

    /**
     * 分页查询员工(联表带部门名)
     */
    PageResult<Emp> page(EmpQueryParam empQueryParam);

    /**
     * 新增员工(含工作经历)
     * 【改造点】原本是 void save(Emp),现在继承自 IService:
     * 签名变成 boolean save(Emp) —— IService 约定返回是否成功。
     * 这里不再重新声明，直接继承。异常处理在实现类内部完成。
     */

    /**
     * 批量删除员工(含其工作经历)
     */
    void delete(List<Integer> ids);

    /**
     * 根据ID查询员工详情(联表带工作经历)
     */
    Emp getInfo(Integer id);

    /**
     * 修改员工(基本信息 + 工作经历重建)
     */
    void update(Emp emp);

    /**
     * 查询全部员工(下拉框用)
     */
    List<Emp> findAll();

    /**
     * 登录验证 + 发放 token
     */
    LoginInfo login(Emp emp);

    /**
     * 修改密码(员工修改自己): 校验旧密码后更新
     *
     * @return 1成功; 0旧密码错误; -1员工不存在
     */
    int updatePwd(Integer id, String oldPwd, String newPwd);
}
