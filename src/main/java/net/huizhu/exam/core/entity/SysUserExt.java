package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* <p>
    * 
    * </p>
*
* @author lsp
* @since 2021-08-06
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysUserExt implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
    * 创建时间
    */
    private LocalDateTime gmtCreate;

    /**
    * 修改时间
    */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime gmtModified;

    /**
    * 用户编号
    */
    private Long userId;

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
    * 用户手机
    */
    private String mobile;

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
    * 状态(1:正常，0:禁用)
    */
    private Integer status;

    /**
    * 备注
    */
    private String remark;


}
