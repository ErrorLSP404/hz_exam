package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.constant.RegisterConstant;
import net.huizhu.exam.common.enums.SMSEnum;
import net.huizhu.exam.common.util.SendSmsUtil;
import net.huizhu.exam.controller.register.dto.RegisterRequestDTO;
import net.huizhu.exam.core.service.ISmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Service
@Slf4j
public class SmsServiceImpl implements ISmsService {

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;


    @Override
    public CommonResult<String> sendSms(RegisterRequestDTO registerRequestDTO, String singName, String accessKeyId, String accessKeySecret) {
        String phone = registerRequestDTO.getPhone();
        if (StrUtil.isBlank(phone)) {
            return CommonResult.failed("手机号不能为空");
        }

        if (registerRequestDTO.getSendType() == null) {
            return CommonResult.failed("短信类型不能空");
        }

        // 正则判断
        if (!Pattern.compile(RegisterConstant.REGEX_MOBILE).matcher(registerRequestDTO.getPhone()).matches()) {
            return CommonResult.failed("手机号码格式不正确");
        }
        // 生成6位验证码
        String code = RandomUtil.randomNumbers(6);
        Map<String,Object> map = new HashMap<>();
        map.put("code",code);

        String template = null;
        String redisKey = null;

//        // 发送短信
        try {
            switch (registerRequestDTO.getSendType()) {
                case 1:
                    template = SMSEnum.USER_REGISTER.getTemplate();
                    redisKey = RedisConstant.getVERIFY(phone);
                    break;
                case 2:
                    template = SMSEnum.UPDATE_PASSWORD_CODE.getTemplate();
                    redisKey = RedisConstant.getForget(phone);
                    break;
            }
            boolean b = SendSmsUtil.sendCode(template,registerRequestDTO.getPhone(),map,accessKeyId,accessKeySecret,singName);
            if (b) {
                // 把验证吗添加到缓存中
                if (!StrUtil.isBlank(redisKey)) {
                    redisTemplate.opsForValue().set(redisKey, code, 5, TimeUnit.MINUTES);
                }else {
                    return  CommonResult.failed("redisKey生成失败");
                }
                return CommonResult.success(code);
            }else {
                return  CommonResult.failed("发送失败");
            }
        } catch (Exception e) {
            log.debug("发送失败，原因={}", e.getMessage());
            return CommonResult.failed("发送失败");
        }
    }
}
