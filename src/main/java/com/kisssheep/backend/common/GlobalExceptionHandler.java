package com.kisssheep.backend.common;

import com.kisssheep.backend.common.exception.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 全局异常捕捉器
 * 拦截全局的异常 将其进行解析 并且包装给Result 以统一格式返回给前端
 */


/**
 * @author ：KissSheep
 * @date ：Created in 2020/9/27 16:05
 */
@RestControllerAdvice//注册为全局异常处理类 拦截全局的异常
public class GlobalExceptionHandler {

    /**
     * 处理参数校验异常
     * @param exception
     * @return
     */
    //指定捕获什么样类型的错误
    //并且设置状态码
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)//接受错误后返回的状态码
    @ExceptionHandler(MethodArgumentNotValidException.class)//捕获的错误
    public Result<?> handleValidationException(MethodArgumentNotValidException exception) {
        //FieldError - 字段错误 中间装配的内容 字段名 默认错误提示 被拒绝的值
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String msg = "参数错误";
        if (fieldError != null){
            //将错误信息进行拼接
            msg = fieldError.getField() + ":" + fieldError.getDefaultMessage();
        }
        return Result.error(msg);
    }

    /**
     * 处理404未找到的异常 捕获这个异常 并且使用合适的方法进行返回
     * @param exception
     * @return
     */
    @ExceptionHandler(NoHandlerFoundException.class)//去捕获的异常类型
    public Result<?> handle404(NoHandlerFoundException exception){//将异常参数放在参数
        String msg = "未找到该资源";
        return Result.error(msg + exception.getRequestURL());//返回普遍的Result Json格式
    }

    /**
     * 处理其它异常
     * @param exception
     * @return
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Result<?> handleGeneralException(Exception exception){
        //打印堆栈信息到控制台 方便进行错误的排查
        exception.printStackTrace();
        return Result.error(exception.getMessage());
    }

    ///对异常类的理解 因为异常的情况有很多 为了特定的错误情况 因此我们可以自定义异常类 传递不同的信息
    ///异常捕获类 就是去捕获这些异常 进而可以去将错误的信息 进行传递

    /**
     * 处理业务异常 业务进行中的异常 不是逻辑以及代码之中的错误
     * @param badRequestException
     * @return
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Result<?>> handleBadRequestException(BadRequestException badRequestException){
        String message = badRequestException.getMessage();
        int httpCode = badRequestException.getHttpCode();
        return ResponseEntity.status(httpCode).body(Result.error(message));
    }

    /**
     * 文件大小超过限制
     * @param maxUploadSizeExceededException
     * @return
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<?> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException maxUploadSizeExceededException){
        return Result.error("文件过大.不能超过5MB");
    }
}
