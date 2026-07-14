package net.huizhu.exam.controller.sms;

import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.register.dto.RegisterRequestDTO;
import net.huizhu.exam.core.service.ISmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sms")
public class SmsController {

    @Autowired
    private ISmsService service;

    @Value("${sms.singName}")
    private String singName;

    @Value("${sms.accessKeyId}")
    private String accessKeyId;

    @Value("${sms.accessKeySecret}")
    private String accessKeySecret;
    /**
     * 发送短信
     */
    @PostMapping("/sendSms")
    public CommonResult<String> sendSms(@RequestBody RegisterRequestDTO registerRequestDTO) {

        return service.sendSms(registerRequestDTO, singName,accessKeyId,accessKeySecret);
    }
}
