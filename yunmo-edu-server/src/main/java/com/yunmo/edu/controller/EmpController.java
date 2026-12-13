package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.Emp;
import com.yunmo.edu.pojo.EmpQueryParam;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.service.EmpService;
import com.yunmo.edu.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 员工管理Controller
 *
 * 【职责】员工模块的 HTTP 入口:把前端"员工管理"页面的请求转给 EmpService,
 *         本身不写业务逻辑,统一返回 Result。
 * 【接口一览】GET /emps 分页(条件对象绑定);GET /emps/list 下拉框;
 *            POST /emps 新增(含工作经历);DELETE /emps?ids= 批量删除;
 *            GET /emps/{id} 详情(带工作经历);PUT /emps 修改;
 *            PUT /emps/updatePwd 员工修改本人密码(从请求头 token 解析当前登录人)。
 */
@Slf4j
@RequestMapping("/emps")
@RestController
public class EmpController {

    @Autowired
    private EmpService empService;

    /**
     * 分页查询
     * 【安全加固】page/pageSize 的边界夹紧在 EmpServiceImpl.page 中统一处理
     *            (page>=1、1<=pageSize<=100)。
     */
    @GetMapping
    public Result page(EmpQueryParam empQueryParam){
        log.info("分页查询: {}", empQueryParam);
        PageResult<Emp> pageResult = empService.page(empQueryParam);
        return Result.success(pageResult);
    }

    /**
     * 查询全部员工(下拉框/选择班主任时使用,无分页)
     */
    @GetMapping("/list")
    public Result findAll(){
        log.info("查询全部员工");
        List<Emp> list = empService.findAll();
        return Result.success(list);
    }

    /**
     * 新增员工
     * 【脱敏】日志只打用户名/姓名,不打印整个 emp(请求体里可能带明文密码);
     *         真正的密码哈希由 EmpServiceImpl.save 内部完成。
     */
    @PostMapping
    public Result save(@RequestBody Emp emp) throws Exception {
        log.info("新增员工: username={}, name={}", emp.getUsername(), emp.getName());
        empService.save(emp);
        return Result.success();
    }

    /**
     * 删除员工 - 数组
     * (课程对比写法,已被下面 List 版本替代,保留注释便于回顾)
     */
   /* @DeleteMapping
    public Result delete(Integer[] ids){
        log.info("删除员工: {}", Arrays.toString(ids));
        return Result.success();
    }*/

    /**
     * 删除员工 - List
     * 前端用 query 参数传 ids(如 DELETE /emps?ids=1,2,3),
     * Spring MVC 自动把逗号分隔的字符串转成 List<Integer>
     */
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids){
        log.info("删除员工: {}", ids);
        empService.delete(ids);
        return Result.success();
    }

    /**
     * 根据ID查询员工信息
     */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id){
        log.info("根据ID查询员工信息: {}", id);
        Emp emp = empService.getInfo(id);
        return Result.success(emp);
    }

    /**
     * 修改员工
     * 【脱敏】日志只打 id/姓名;密码在本接口被 EmpServiceImpl.update 强制置 null,
     *         即便前端恶意传入也无法生效。
     */
    @PutMapping
    public Result update(@RequestBody Emp emp){
        log.info("修改员工: id={}, name={}", emp.getId(), emp.getName());
        empService.update(emp);
        return Result.success();
    }

    /**
     * 修改密码(员工修改自己): 校验旧密码 + 更新新密码
     *
     * 【脱敏】oldPwd/newPwd 绝不进日志;只记录"谁在改密码"
     *         (LogAspect 也已在切点上排除本方法,不会把密码写进 operate_log)。
     */
    @PutMapping("/updatePwd")
    public Result updatePwd(@RequestBody Map<String, String> params,
                            @RequestHeader("token") String token){
        //1. 从 token 解析当前登录员工ID
        Integer id = JwtUtils.parseJWT(token).get("id", Integer.class);
        log.info("修改密码: 员工ID={}", id);

        //2. 调用service: 校验旧密码 + 更新新密码
        String oldPwd = params.get("oldPwd");
        String newPwd = params.get("newPwd");
        int code = empService.updatePwd(id, oldPwd, newPwd);
        if (code == 1) {
            return Result.success();
        } else if (code == 0) {
            return Result.error("旧密码错误");
        }
        return Result.error("员工不存在");
    }
}
