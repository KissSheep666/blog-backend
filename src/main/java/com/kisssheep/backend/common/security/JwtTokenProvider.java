package com.kisssheep.backend.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT生成解析校验 同意管理Token的生成验证和解析
 */
@Component
//将该类组件话
public class JwtTokenProvider {
    //私钥 基于这个数据 进行加密该数据从yaml中进行读取
    @Value("${jwt.secret}")
    private String secret;

    //同样的 将有效期从配置文件进行读取
    @Value("${jwt.expire-time}")
    private long expiration;

    //用来代表最终用于加密的密钥格式
    private SecretKey secretKey;

    //该注解表示 类被Spring创建后 并且上方@Value赋值完成后 立即执行这个方法 生命周期管理
    @PostConstruct
    /**
     * 核心装欢 将密钥进行初始化
     */
    public void init(){
        //利用现有的转换器 进行转化 同时指定字节码 防止服务器不一致 造成影响
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 结合密钥 生成最终的token 通常由登录接口 进行调用
     */
    public String generateToken(String username){
        //获取当前时间戳
        long now = System.currentTimeMillis();
        //制作Token
        return Jwts.builder()
                .setSubject(username)//这是主题 将username放入
                .setIssuedAt(new Date(now))//设置签发时间
                .setExpiration(new Date(now + expiration))//设置过期时间
                .signWith(secretKey)//设置密钥 根据密钥进行数据的加密
                .compact();//压缩 完成最终的封装
    }

    /**
     * 解析Token
     */
    //前面已经完成了 密钥的转化 最终token的转化 同时为了避免解析方法的暴露 在下面利用私有类进行封装
    public String getUsernameFromToken(String token){
        return parseClaims(token).getSubject();
    }

    /**
     * 校验Token 是否有效 通常在过滤器 或者 拦截器中调用
     */
    public boolean validateToken(String token){
        if (token == null){
            return false;
        }
        try{
            parseClaims(token);
            return true;
        }catch (JwtException exception){
            return false;
        }
    }

    /**
     * 利用统一的解析逻辑
     */
    private Claims parseClaims(String token){
        Claims payload = Jwts.parser().verifyWith(secretKey)//用私钥去核对签名
                .build()//构造解析器
                .parseSignedClaims(token)
                .getPayload();
        return payload;
    }
}
