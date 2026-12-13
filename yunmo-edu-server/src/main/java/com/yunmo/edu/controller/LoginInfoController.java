package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.Emp;
import com.yunmo.edu.pojo.LoginInfo;
import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录认证 Controller
 *
 * 【职责】唯一的"免登录"接口:POST /login 校验用户名密码,
 *         成功返回 LoginInfo(id/username/name/token),失败返回"用户名或者密码错误"。
 * 【在系统中的位置】TokenInterceptor 只放行 /login,其余请求都必须带合法 token;
 *                  返回的 token 由前端存 localStorage,后续请求放在请求头 token 里。
 */
@Slf4j
@RestController
public class LoginInfoController {

    @Autowired
    private EmpService empService;

    /*
    *   登录
    */
    @PostMapping("/login")
    public Result login(@RequestBody Emp emp){
        // 【脱敏】日志里只打印用户名,绝不拼接整个 Emp(其中含明文密码)。
        //   另外 Emp.password 已加 @JsonProperty(WRITE_ONLY),即使打 toString 也会被 @ToString(exclude) 剔除,
        //   这里是第一道防线:从源头上就不把密码交给日志框架。
        log.info("登录请求，用户名: {}", emp == null ? null : emp.getUsername());
        LoginInfo info = empService.login(emp);
        if(info!=null){
            return Result.success(info);
        }
        return Result.error("用户名或者密码错误");
    }
}
