package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.Clazz;
import com.yunmo.edu.pojo.ClazzQueryParam;
import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.service.ClazzService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 班级管理 Controller
 *
 * 【职责】班级模块的 HTTP 入口(对应前端"班级管理"页面),只做参数接收/转发,
 *         业务逻辑全部下沉到 ClazzService,响应统一用 Result 包装。
 * 【接口一览】POST /clazzs 新增;GET /clazzs 分页;GET /clazzs/list 下拉;
 *            DELETE /clazzs/{id} 删除;GET /clazzs/{id} 详情;PUT /clazzs 修改。
 * 【注】路径变量 /{id} 与类上 /clazzs 拼接,REST 风格用路径表达"操作哪个班级"。
 */
@Slf4j
@RequestMapping("/clazzs")
@RestController
public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    /**
     * 新增班级:请求体 JSON 绑定为 Clazz 对象
     */
    @PostMapping
    public Result addClazz(@RequestBody Clazz clazz){
        clazzService.save(clazz);
        return Result.success();
    }

    /**
     * 分页查询班级列表:查询参数(班级名称、结课时间范围)由 QueryParam 对象自动绑定
     */
    @GetMapping
    public Result page(ClazzQueryParam queryParam){
        PageResult<Clazz> pageResult = clazzService.page(queryParam);
        return Result.success(pageResult);
    }

    /**
     * 查询所有班级(下拉框使用)
     */
    @GetMapping("/list")
    public Result findAll(){
        log.info("查询所有班级");
        List<Clazz> list = clazzService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID删除班级
     *
     * @param id 路径参数:班级ID
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Integer id){
        clazzService.deleteById(id);
        return Result.success();
    }

    /**
     * 根据ID查询班级详情(联表带班主任姓名,用于编辑回显)
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        Clazz clazz = clazzService.getById(id);
        return Result.success(clazz);
    }

    /**
     * 修改班级信息(请求体 JSON 绑定为 Clazz 对象)
     */
    @PutMapping
    public Result update(@RequestBody Clazz clazz){
        clazzService.updateClazz(clazz);
        return Result.success();
    }
}
