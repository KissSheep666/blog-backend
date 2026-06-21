package com.kisssheep.backend.common.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论提交请求体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {
    //使用@NotBlank注解 直接在实体类内部  进行操作

    /** 昵称，最长 20 字符 */
    @NotBlank(message = "昵称不能为空")
    @Size(max = 20, message = "昵称不能超过 20 个字符")
    private String nickname;

    @NotBlank(message = "邮箱不能为空")
    private String email;

    /** 评论内容，最长 500 字符 */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不能超过 500 个字符")
    private String content;

    /** 验证码 ID，来自 GET /api/captcha */
    private String captchaId;

    /** 用户输入的验证码 */
    // TODO 验证码临时关闭
    // @NotBlank(message = "验证码不能为空")
    private String captchaCode;
}
