package com.yunmo.edu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * YunMo Edu 云墨教务运营平台 —— 项目启动类(MyBatis-Plus 改造版)
 *
 * 【职责】整个 Spring Boot 应用的唯一入口:启动内嵌 Tomcat + 初始化 Spring 容器。
 * 【要点】@SpringBootApplication 是 @SpringBootConfiguration + @EnableAutoConfiguration
 *         + @ComponentScan 的组合注解,默认扫描"本类所在包及其子包",
 *         所以 Controller / Service / Mapper / AOP 切面等组件必须放在 com.yunmo.edu 包下才能被装配。
 */
@SpringBootApplication
public class YunMoEduApplication {

    /**
     * 程序主入口:把启动类交给 SpringApplication 引导启动
     *
     * @param args 命令行参数(本项目中未使用)
     */
    public static void main(String[] args) {
        SpringApplication.run(YunMoEduApplication.class, args);
    }

}
