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
    * 权限表
    * </p>
*
* @author lsp
* @since 2021-08-06
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class SysMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * ID
    */
    @TableId(value = "id",type = IdType.INPUT)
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
    * 状态(1:正常，0:禁用)
    */
    private Integer statusId;

    /**
    * 排序
    */
    private Integer sort;

    /**
    * 父ID
    */
    private Long parentId;

    /**
    * 菜单名称
    */
    private String menuName;

    /**
    * 路由路径
    */
    private String menuUrl;

    /**
    * 接口URL
    */
    private String apiUrl;

    /**
    * 菜单图标
    */
    private String menuIcon;

    /**
    * 备注
    */
    private String remark;

    /**
    * 菜单类型(1：目录   2：菜单   3：按钮)
    */
    private Integer menuType;

    /**
    * 类型0:后台1:前端
    */
    private Integer type;


}
