package net.huizhu.exam.controller.user.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class UserRequestDTO extends BaseRequest {

    /**
     * 操作类型
     */
    private Integer options;
    /**
     * 分组id
     */
    private Long groupId;

    /**
     * 身份证号
     */
    private String idcard;

    /**
     * 姓名
     */
    private String name;

    /**
     * 用户id
     */
    private Long id;

    /**
     * 电话号码
     */
    private String phone;


    /**
     * 性别(1男，2女，3保密)
     */
    private Integer sex;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像地址
     */
    private String headImgUrl;

    /**
     * 备注
     */
    private String remark;

    /**
     * 密码
     */
    private String password;

    /**
     * 状态(1:正常，0:禁用)
     */
    private Integer status;

    /**
     * 组织名称
     */
    private String institutionName;

    /**
     * 组名称
     */
    private String groupName;

    /**
     * 用户id
     */
    private Long userId;

}
