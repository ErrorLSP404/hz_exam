package net.huizhu.exam.controller.register.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RegisterRequestDTO extends BaseRequest {

    /**
     * 手机号
     */
    private String phone;

    /**
     * 组织名称
     */
    private String institutionName;

    /**
     * 短信验证码
     */
    private String verificationCode;

    /**
     * 密码
     */
    private String password;

    /**
     * 二次密码
     */
    private String Repassword;

    /**
     * 注册类型：0->日常练习平台注册  1->技能大赛注册
     */
    private Integer option;

    /**
     * 短信类型
     */
    private Integer sendType;

    /**
     * 机构码
     */
    private String organizationCode;

    /**
     * 机构码
     */
    private String institutionId;

    /**
     * 身份证号
     */
    private String idcard;

    /**
     * 验证码
     */
    private String code;

    /**
     * 机构简要
     */
    private String description;

    /**
     * 机构地址
     */
    private String address;

    /**
     * 负责人名称
     */
    private String principalName;

    /**
     * 负责人名称
     */
    private String principalMobile;

    /**
     * 名称
     */
    private String name;

}
