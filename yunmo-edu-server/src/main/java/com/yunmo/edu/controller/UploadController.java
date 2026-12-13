package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.utils.AliyunOSSOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 文件上传 Controller(对接阿里云 OSS)
 *
 * 【职责】接收前端 el-upload 组件传来的头像文件,转交 AliyunOSSOperator 上传到 OSS,
 *         返回图片可访问 URL(前端把它存进员工的 image 字段)。
 * 【注意】/upload 没有在 WebConfig 里放行,所以同样要带请求头 token 才会被放行
 *         —— 前端 el-upload 不走 axios 拦截器,必须手动加 :headers 带 token。
 * 【安全加固】
 *   1. 非空校验:file 为 null / 空文件直接拒绝(避免空指针与脏对象);
 *   2. 大小上限 10MB:与 application.yml 里 spring.servlet.multipart.max-file-size 对齐,
 *      Controller 再校验一次,防止改配置或直连内网时被绕过;
 *   3. 扩展名白名单 jpg/jpeg/png/gif/webp:只允许图片,挡住 .jsp/.sh/.html 等可执行/可挂马载体,
 *      也顺带保证 AliyunOSSOperator 里 substring(lastIndexOf(".")) 不会因无扩展名而抛异常。
 */
@Slf4j
@RestController
public class UploadController {

    /** 单文件大小上限:10MB(与 multipart 配置一致) */
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;

    /** 允许的图片扩展名白名单(统一小写比较) */
    private static final List<String> ALLOWED_EXTENSIONS =
            Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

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
        // 1. 非空校验(空文件也一并挡掉)
        if (file == null || file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            return Result.error("文件名不合法");
        }
        log.info("文件上传: name={}, size={} bytes", originalFilename, file.getSize());

        // 2. 大小上限 10MB
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error("上传文件不能超过 10MB");
        }

        // 3. 扩展名白名单校验
        String extension = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            log.warn("拒绝上传非法扩展名文件: {}, 扩展名: {}", originalFilename, extension);
            return Result.error("仅支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        // 4. 将文件交给 OSS 存储管理
        String url = aliyunOSSOperator.upload(file.getBytes(), originalFilename);
        log.info("文件上传OSS, url: {}", url);

        return Result.success(url);
    }

    /**
     * 提取小写扩展名(不含点);无扩展名返回空串
     *
     * @param filename 原始文件名
     * @return 如 "jpg";取不到时返回 ""
     */
    static String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
