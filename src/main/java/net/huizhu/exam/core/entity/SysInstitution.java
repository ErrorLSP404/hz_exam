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
public class SysInstitution implements Serializable {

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
    * 机构ID
    */
    private String code;

    /**
    * 机构名称
    */
    private String name;

    /**
    * 机构级别0.普通1.VIP2.白金3.钻石
    */
    private Integer level;

    /**
    * 机构注册时间
    */
    private LocalDateTime createTime;

    /**
    * 可容纳用户最大数量
    */
    private Integer maxUser;

    /**
    * 到期时间
    */
    private LocalDateTime endTime;

    /**
    * 机构积分
    */
    private Double credits;

    /**
    * 机构图标
    */
    private String ico;

    /**
    * 机构类型0:自营1:第三方
    */
    private Integer type;

    /**
    * 状态：-1:删除 0:正常 1:停止
    */
    private Integer status;

    /**
     * 开通服务
     */
    private Integer service;

}
