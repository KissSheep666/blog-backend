package com.kisssheep.backend.common.config;

import com.kisssheep.backend.common.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * Spring Security核心配置类
 * 作用 指定哪些请求需要安检 哪些不需要验证 可以直接放行
 * 进行不同路径下的权限管理
 */

@Configuration//声明 这是一个配置类
@EnableWebSecurity// 开启Web安全功能 此时 Spring Security
public class SecurityConfig {

    @Autowired//注入我们自定义的Jwt过滤器
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 配置 安全过滤链
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //关闭CSRF防护 避免Post Put被拦截
                .csrf(csrf -> csrf.disable())
                //设置绘画管理策略为 无状态 即不创建Session 每次请求都必须携带token
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //配置 URL 请求的权限规则(核心部分)
                .authorizeHttpRequests(auth -> auth
                        //请求匹配器 -- 哪些接口可以放行 添加ai对话接口 不需要认证即可放行
                        .requestMatchers("/posts/**",
                                "/comments/**",
                                "/captcha/**",
                                "/stats/**",
                                "/uploads/**",
                                "/admin/login", // 登录接口必须放行，否则无法获取 Token
                                "/error",
                                "/ai/**").permitAll()
                        //指定另一个匹配器 并且 指定权限
                        .requestMatchers("/admin/**").authenticated()
                        //除了上面明确指定的 别的请求 都需要验证
                        .anyRequest().authenticated())

                //注册JWT过滤器
                //将自定义的过滤器 添加到过滤链中 为什么是这个位置 在UsernamePasswordAuthenticationFilter之前 先执行我们的过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                //在配置异常处理
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setContentType("application/json;charset=UTF-8");
                            res.setStatus(401);
                            res.getWriter().write("{\"data\":null,\"message\":\"未登录或token已过期\"}");
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            res.setContentType("application/json;charset=UTF-8");
                            res.setStatus(403);
                            res.getWriter().write("{\"data\":null,\"message\":\"无权限\"}");
                        })
                );
        return http.build();
    }

    /**
     * 密码编码器 Bean
     * 作用: 用于加密储存的密码 和 校验 登录时候的密码
     * @return
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
