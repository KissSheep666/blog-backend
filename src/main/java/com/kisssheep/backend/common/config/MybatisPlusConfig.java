package com.kisssheep.backend.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus全局配置类 完成分页插件等功能
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 注册MP核心插件 拦截器
     * @return
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        //创建拦截器实例
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        //想拦截器中添加分页插件 后续如果添加别的插件 可以直接在拦截器中使用
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
