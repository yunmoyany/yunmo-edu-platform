package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.utils.AliyunOSSOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传 Controller(对接阿里云 OSS)
 *
 * 【职责】接收前端 el-upload 组件传来的头像文件,转交 AliyunOSSOperator 上传到 OSS,
 *         返回图片可访问 URL(前端把它存进员工的 image 字段)。
 * 【注意】/upload 没有在 WebConfig 里放行,所以同样要带请求头 token 才会被放行
 *         —— 前端 el-upload 不走 axios 拦截器,必须手动加 :headers 带 token。
 */
@Slf4j
@RestController
public class UploadController {

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    /**
     * 上传文件到 OSS
     *
     * @param file MultipartFile:表单文件参数名必须叫 file(el-upload 默认字段名)
     * @return 上传成功后的文件访问 URL
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file) throws Exception {
        log.info("文件上传: {}", file.getOriginalFilename());

        //将文件交给OSS存储管理
        String url = aliyunOSSOperator.upload(file.getBytes(), file.getOriginalFilename());
        log.info("文件上传OSS, url: {}", url);

        return Result.success(url);
    }

}
