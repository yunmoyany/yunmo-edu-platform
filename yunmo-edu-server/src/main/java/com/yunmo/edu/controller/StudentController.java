package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.PageResult;
import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.pojo.Student;
import com.yunmo.edu.pojo.StudentQueryParam;
import com.yunmo.edu.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学员管理 Controller
 *
 * 【职责】学员模块的 HTTP 入口(对应前端"学员管理"页面),请求转给 StudentService。
 * 【接口一览】GET /students 分页;DELETE /students/{ids} 批量删除;
 *            GET /students/{id} 详情;POST /students 新增;PUT /students 修改;
 *            PUT /students/violation/{id}/{score} 违纪记分(次数+1、分数累加)。
 * 【注意】批量删除用的是 **路径参数**(@PathVariable List)而不是 query 参数,
 *         与 EmpController 的 @RequestParam List 形成两种传参方式的对比。
 */
@RequestMapping("/students")
@RestController
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * 分页查询学员列表(条件:姓名模糊、学历、班级)
     */
    @GetMapping
    public Result page(StudentQueryParam queryParam){
        PageResult<Student> pageResult = studentService.page(queryParam);
        return Result.success(pageResult);
    }

    /**
     * 根据ID批量删除学员
     *
     * @param ids 路径参数,逗号分隔(如 /students/1,2,3),Spring MVC 自动转成 List<Integer>
     */
    @DeleteMapping("/{ids}")
    public Result deleteByIds(@PathVariable List<Integer> ids){
        studentService.deleteByIds(ids);
        return Result.success();
    }

    /**
     * 根据ID查询学员详情(联表带班级名,编辑回显)
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        Student student = studentService.getById(id);
        return Result.success(student);
    }

    /**
     * 新增学员(请求体 JSON 绑定为 Student 对象)
     */
    @PostMapping
    public Result save(@RequestBody Student student){
        studentService.save(student);
        return Result.success();
    }

    /**
     * 修改学员信息
     */
    @PutMapping
    public Result update(@RequestBody Student student){
        studentService.update(student);
        return Result.success();
    }

    /**
     * 学员违纪记分:违纪次数 +1、违纪分数累加 score
     *
     * @param id    学员ID(路径参数)
     * @param score 本次扣分(路径参数)
     */
    @PutMapping("/violation/{id}/{score}")
    public Result updateViolation(@PathVariable Integer id, @PathVariable Integer score){
        studentService.updateViolation(id, score);
        return Result.success();
    }
}
