package com.kisssheep.backend.service;

import java.util.Map;

/**
 * 验证码生成与校验
 */
public interface CaptchaService {

    /**
     * 生成验证码图片
     * @return { captchaId, captchaImg }
     */
    Map<String, String> generate();

    /**
     * 校验验证码，失败抛 BadRequestException
     * @param captchaId   验证码 ID
     * @param captchaCode 用户输入
     */
    void verify(String captchaId, String captchaCode);
}
