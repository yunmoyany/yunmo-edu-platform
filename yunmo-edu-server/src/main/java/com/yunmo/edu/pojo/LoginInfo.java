package com.yunmo.edu.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录成功后的返回对象
 *
 * 【作用】登录接口 /login 的响应数据:前端拿到后把 token/username/name 存 localStorage,
 *         之后每个请求在请求头 token 里带上它。
 * 【注意】这里只回传 id/username/name,不包含 password(避免敏感信息外泄)。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginInfo {
    // 员工ID
    private Integer id;
    // 用户名
    private String username;
    // 姓名(前端页面右上角展示)
    private String name;
    // JWT 令牌(内嵌 id/username/name 三个 claims,后续请求放在请求头 token 里)
    private String token;
}
