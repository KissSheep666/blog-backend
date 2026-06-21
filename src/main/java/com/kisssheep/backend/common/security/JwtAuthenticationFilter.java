package com.kisssheep.backend.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Jwt过滤器
 *
 * 核心职责:
 * 负责拦截所有的HTTP请求 但内里并不包含核心的业务逻辑 业务逻辑在TokenProvider中储存
 */
@Component//将该类组件化
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * 过滤器的核心执行逻辑 每次HTTP进来 都会执行这个方法
     * @param request
     * @param response
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,//前端发出的请求
                                    HttpServletResponse response,//后端给出的回应
                                    FilterChain filterChain) //过滤链 确定是否放行
            throws ServletException, IOException {

        //提取token 获得相应的BearerToken
        String token = extractToken(request);
        //如果token合法 并且通过校验 则为合法用户
        if (token != null && jwtTokenProvider.validateToken(token)){
            //此时通过校验 进行放行操作
            //获得用户名
            String username = jwtTokenProvider.getUsernameFromToken(token);
            //构建认证对象 将username进行添加
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
            //将认证对象添加进上下文
            SecurityContextHolder.getContext().setAuthentication(authentication);
            //放行请求 在链上通过
            filterChain.doFilter(request, response);
        }
    }

    /**
     * 辅助方法 帮助进行解析从请求头中提取BearerToken
     * @param request
     * @return
     */
    public String extractToken(HttpServletRequest request) {
        //获取Authorization请求头的值
        String head = request.getHeader("Authorization");
        //把这一长串字符串 进行拆解 请求头中必须包含这两个元素
        //剩下的是否有意义 是否以Bearer开头
        if ( StringUtils.hasText(head) && head.startsWith("Bearer ")){
            //Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ6aGFuZ3NhbiIsImlhdCI6MTUxNjIzOTAyMn0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
            //截取字符串 - 把没有用的东西去掉
            return head.substring(7);
        }
        return null;
    }
}
