package com.yunmo.edu.utils;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云 OSS 配置属性类
 *
 * 【职责】把 application.yml 里 aliyun.oss.* 的配置项绑定到本对象的字段上
 *         (Spring Boot 的 @ConfigurationProperties 绑定,启动时一次性读取)。
 * 【配置来源】application.yml 的 aliyun.oss: endpoint / bucketName / region / accessKeyId / accessKeySecret。
 */
@Data
@Component
@ConfigurationProperties(prefix = "aliyun.oss")
public class AliyunOSSProperties {
    // 访问域名,如 https://oss-cn-beijing.aliyuncs.com
    private String endpoint;
    // 存储空间名称(上传时作为 bucket 参数)
    private String bucketName;
    // 地域,如 cn-beijing(签名 V4 需要)
    private String region;
    // 访问密钥ID(明文配置,生产环境应放环境变量)
    private String accessKeyId;
    // 访问密钥密码
    private String accessKeySecret;
}
