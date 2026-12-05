package com.yunmo.edu.pojo;

import lombok.Data;

import java.io.Serializable;

/**
 * 后端统一返回结果
 *
 * 【作用】所有 Controller 接口的响应外壳:{code, msg, data}。
 *         前端响应拦截器拿 response.data 后,用 code 判断成功/失败(1成功、0失败)。
 * 【用法】Result.success() 无数据;Result.success(data) 带数据;
 *         Result.error(msg) 失败并给出提示语(如"用户名或者密码错误")。
 */
@Data
public class Result {

    private Integer code; //编码：1成功，0为失败
    private String msg; //错误信息
    private Object data; //数据

    /**
     * 成功(无数据):用于增删改这类只需要"成功与否"的接口
     */
    public static Result success() {
        Result result = new Result();
        result.code = 1;
        result.msg = "success";
        return result;
    }

    /**
     * 成功(带数据):用于查询类接口
     *
     * @param object 业务数据(实体 / 集合 / PageResult 等)
     */
    public static Result success(Object object) {
        Result result = new Result();
        result.data = object;
        result.code = 1;
        result.msg = "success";
        return result;
    }

    /**
     * 失败
     *
     * @param msg 给前端提示的错误信息
     */
    public static Result error(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 0;
        return result;
    }

}
