package com.kisssheep.backend.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;


@Configuration//声明 这是一个配置类 在spring启动时候会自动完成加载
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        //创建跨域配置对象
        CorsConfiguration corsConfig = new CorsConfiguration();

        //设置允许的源 允许哪个域名访问 "*" 表示允许所有域名访问
        //在生产环境建议指定具体域名，如 "http://localhost:3000" 或 "https://www.yourdomain.com"
        corsConfig.addAllowedOriginPattern("*");

        //设置允许的请求方法
        // "*" 表示允许 GET, POST, PUT, DELETE, OPTIONS 等所有 HTTP 方法
        corsConfig.addAllowedMethod("*");

        //设置允许的请求头
        //"*" 表示允许前端发送任何自定义Header
        corsConfig.addAllowedHeader("*");


        // 5. 是否允许发送 Cookie / 认证信息
        // true 表示允许携带凭证（如 Session、Cookie）。
        // 注意：如果开启了此项，addAllowedOrigin 不能简单使用 "*"，必须使用 addAllowedOriginPattern 或指定具体域名。
        corsConfig.setAllowCredentials(true);

        // 6. 创建基于 URL 的配置源
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();

        // 7. 将配置应用到所有路径 ("/**")
        source.registerCorsConfiguration("/**", corsConfig);

        // 8. 返回过滤器实例，Spring 会将其加入过滤器链
        return new CorsFilter(source);
    }
}
