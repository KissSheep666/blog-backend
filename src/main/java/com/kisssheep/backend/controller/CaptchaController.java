package com.kisssheep.backend.controller;

import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.service.CaptchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 验证码模块 — 生成 Base64 图片 + 独立校验
 * GET  /api/captcha         生成验证码，返回 captchaId + base64 图片
 * POST /api/captcha/verify  独立校验验证码（评论提交时也会内部校验）
 */
@RestController
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    /**
     * 生成 4 位字符验证码
     * GET /api/captcha
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> generate() {
        return Result.success(captchaService.generate());
    }

    /**
     * 验证码的校验
     * POST /api/captcha/verify
     */
    @PostMapping("/captcha/verify")
    public Result<Boolean> verify(@RequestBody Map<String, String> map) {
        String captchaId = map.get("captchaId");
        String captchaCode = map.get("captchaCode");
        captchaService.verify(captchaId, captchaCode);
        return Result.success(true);
    }
}
