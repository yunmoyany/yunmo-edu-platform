package com.yunmo.edu.utils;

import com.aliyun.oss.*;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 阿里云 OSS 上传工具类(封装 OSSClient 的创建与上传,类名为课程原有命名)
 *
 * 【职责】把上传文件的字节数组写入阿里云 OSS,并返回可直接访问的 URL。
 * 【流程】配置文件取 endpoint/bucketName/region → 用 AK/SK 构建凭证 → 生成 objectKey
 *         (yyyy/MM 目录 + UUID + 原扩展名,防重名)→ putObject 上传 → finally 关闭客户端。
 * 【调用方】UploadController(前端 el-upload 上传员工头像)。
 * 【注意】OSSClient 每次创建、用完即关(教学简单写法,生产中应复用客户端连接池)。
 */
@Component
public class AliyunOSSOperator {
    @Autowired
    private AliyunOSSProperties aliyunOSSProperties;

    /**
     * 上传文件到 OSS
     *
     * @param content          文件内容(Controller 用 MultipartFile.getBytes() 转换而来)
     * @param originalFilename 原始文件名(仅用于取出扩展名)
     * @return 文件的访问 URL(前端存进员工 image 字段)
     * @throws Exception OSS SDK 上传异常(由全局异常处理器兜底)
     */
    public String upload(byte[] content, String originalFilename) throws Exception {
        String endpoint = aliyunOSSProperties.getEndpoint();
        String bucketName = aliyunOSSProperties.getBucketName();
        String region = aliyunOSSProperties.getRegion();

        // 从配置文件(application.yml)中获取访问凭证
        CredentialsProvider credentialsProvider = new DefaultCredentialProvider(
                aliyunOSSProperties.getAccessKeyId(),
                aliyunOSSProperties.getAccessKeySecret());

        // 填写Object完整路径，例如2024/06/1.png。Object完整路径中不能包含Bucket名称。
        //获取当前系统日期的字符串,格式为 yyyy/MM
        String dir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        //生成一个新的不重复的文件名
        // 保留原扩展名(决定浏览器按什么类型渲染),前缀用 UUID 保证全局唯一、不会互相覆盖
        String newFileName = UUID.randomUUID() + originalFilename.substring(originalFilename.lastIndexOf("."));
        String objectName = dir + "/" + newFileName;

        // 创建OSSClient实例。
        // 使用签名算法 V4(新版 OSS 要求在构建客户端时指定版本)
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        OSS ossClient = OSSClientBuilder.create()
                .endpoint(endpoint)
                .credentialsProvider(credentialsProvider)
                .clientConfiguration(clientBuilderConfiguration)
                .region(region)
                .build();

        try {
            // 上传:ByteArrayInputStream 把内存中的字节数组作为对象内容写入 bucket
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(content));
        } finally {
            // 无论成功失败都关闭客户端,释放连接
            ossClient.shutdown();
        }

        // 拼接外网访问地址:https://{bucketName}.{endpoint域名}/{objectName}
        // 例:https://java-ai-yunmo.oss-cn-beijing.aliyuncs.com/2026/10/xxxx.jpg
        return endpoint.split("//")[0] + "//" + bucketName + "." + endpoint.split("//")[1] + "/" + objectName;
    }

}
