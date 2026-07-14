package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 阿里云短信模板枚举
 */
@Getter
@AllArgsConstructor
public enum SMSEnum {

    IDENTITY_CARD_CODE("SMS_215650185","身份验证验证码"),
    LOGIN_CODE("SMS_215650184","登录确认验证码"),
    LOGIN_EXCEPTION_CODE("SMS_215650183","登录异常验证码"),
    USER_REGISTER("SMS_215650182","用户注册验证码"),
    UPDATE_PASSWORD_CODE("SMS_215650181","修改密码验证码"),
    UPDATE_MESSAGE_CODE("SMS_215650180","信息变更验证码");

    private String template;
    private String templateInfo;

}
