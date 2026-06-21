package com.kisssheep.backend.service.serviceimpl;

import com.kisssheep.backend.common.exception.BadRequestException;
import com.kisssheep.backend.service.CaptchaService;
import com.wf.captcha.SpecCaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class CaptchaServiceImpl implements CaptchaService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    private static final Duration CAPTCHA_TTL = Duration.ofMinutes(5);

    /**
     *生成验证码
     * @return
     */
    @Override
    public Map<String, String> generate() {
        //利用第三方生成验证码对象
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 4);
        String code = specCaptcha.text().toLowerCase();           // 统一小写，校验时忽略大小写
        String captchaId = UUID.randomUUID().toString().replace("-", "");

        //将验证码保存到redis中 前缀+ uuid ,code, TTL(过期参数)
        redisTemplate.opsForValue().set(CAPTCHA_KEY_PREFIX + captchaId, code, CAPTCHA_TTL);

        //根据名称获得map中的内容 后期根据map查找redis 后和验证码进行对比
        Map<String, String> map = new HashMap<>();
        map.put("captchaId", captchaId);
        map.put("captchaImg", specCaptcha.toBase64());
        return map;
    }

    /**
     * 验证码校验
     * @param captchaId   验证码 ID
     * @param captchaCode 用户输入
     */
    //思路 根据id去redis中查询 和 传入的参数进行比较
    @Override
    public void verify(String captchaId, String captchaCode) {
        if (captchaId == null || captchaCode == null) {
            throw new BadRequestException("验证码参数缺失");
        }

        String rightCode = redisTemplate.opsForValue().get(CAPTCHA_KEY_PREFIX + captchaId);

        if (rightCode == null) {
            throw new BadRequestException("验证码已过期");
        }

        //trim() 去掉多余的空格
        if (!captchaCode.trim().equalsIgnoreCase(rightCode)) {
            throw new BadRequestException("验证码错误");
        }
        //最后说明输入正确
    }
}
