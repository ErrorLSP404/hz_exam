package net.huizhu.exam.controller.user.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import net.huizhu.exam.core.entity.SysRole;
import net.huizhu.exam.core.entity.SysUserRole;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserExtVO {

    private Long id;

    /**
     * 手机号码
     */
    private String mobile;

    /**
     * 身份证号
     */
    private String idcard;

    /**
     * 状态(1:正常，0:禁用)
     */
    private Integer status;

    /**
     * 用户机构ID
     */
    private String institutionId;

    /**
     * 用户机构名称
     */
    private String institutionName;

    /**
     * 用户类型(0:管理员1:创建者2:普通用户)
     */
    private Integer type;

    /**
     * 名称
     */
    private String name;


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
     * 角色集合
     */
    private List<String>  roles;

    /**
     * 分组id
     */
    private Long groupId;

    /**
     * 分组名称
     */
    private String groupName;
}

