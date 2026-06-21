package com.kisssheep.backend.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//创建统一响应类
//使用泛型类
//使用注释 提高开发效率
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    //具体数据
    private T data;
    //信息
    private String message;

    //前面的<T> 用作声明
    public static <T> Result<T> success(T data) {
        return new Result<>(data, "success");
    }

    //如果是错误 就不需要传递数据了 只需要传递错误的原因
    public static <T> Result<T> error(String message) {
        return new Result<>(null, message);
    }
    //其他的不常用的可以通过全参构造器 进行数值的传递
}
