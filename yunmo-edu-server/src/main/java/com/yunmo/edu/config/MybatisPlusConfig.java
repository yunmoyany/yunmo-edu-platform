package com.yunmo.edu.config;

// ============================================================
// 【改造核心】MyBatis Plus 的拦截器配置类
//
// 原版用的是 PageHelper 分页插件(PageHelper.startPage(...));
// 改造后换成 MyBatis Plus 的分页插件 PaginationInnerInterceptor,
// 它通过 MybatisPlusInterceptor 拦截器链自动对查询 SQL 做分页:
//   - 会在原 SQL 后面拼接 LIMIT ?,? (真正的分页)
//   - 会自动生成一条 COUNT(*) 查询(sql 前包一层 SELECT COUNT())
//   这样在 Service 里就不用手动写 count 查询了。
// ============================================================

// ============================================================
// 【补充】本类是 MP 的"运行期插件"配置;实体映射相关的配置(驼峰下划线映射
//        map-underscore-to-camel-case、主键自增 id-type: auto)在
//        application.yml 的 mybatis-plus 节点里,两者配合构成 MP 的完整接入。
// ============================================================

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus 配置类:注册分页插件
 *
 * 注意:MP3.x 之后分页插件不再"自动装配",必须手动注册 MybatisPlusInterceptor
 *      并把 PaginationInnerInterceptor 加进拦截器链,分页才生效。
 */
@Configuration  // 声明这是一个配置类,Spring 启动时会加载
public class MybatisPlusConfig {

    /**
     * 注册 MyBatis Plus 拦截器(内含分页插件)
     *
     * @return 配置好的拦截器 Bean,Spring 会注入到 MyBatis 的执行链路中
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        // 1. 创建拦截器链容器(一个拦截器链可以挂多个插件:分页、乐观锁等)
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 2. 创建分页插件,并指定数据库类型为 MySQL(不同数据库 LIMIT 语法不同)
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);

        // 3. 把分页插件加入拦截器链(顺序在第一位即可,分页通常最先处理)
        interceptor.addInnerInterceptor(pagination);

        // 4. 返回这个拦截器链
        return interceptor;
    }
}
