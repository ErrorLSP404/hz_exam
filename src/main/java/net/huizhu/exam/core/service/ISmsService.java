package net.huizhu.exam.core.service;

import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.register.dto.RegisterRequestDTO;

public interface ISmsService {

    /**
     *  发送短信
     */
    public CommonResult<String> sendSms(RegisterRequestDTO registerRequestDTO, String singName, String accessKeyId, String accessKeySecret);
}
