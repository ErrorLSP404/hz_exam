package net.huizhu.exam.controller.menu.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class MenuRequestDTO extends BaseRequest {

    /**
     * 选项：0.添加 1.修改
     */
    private Integer option;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型(1：目录   2：菜单   3：按钮)
     */
    private Integer menuType;

    /**
     * 菜单排序
     */
    private Integer sort;

    /**
     * 备注
     */
    private String remark;

    /**
     * 路由路径
     */
    private String menuUrl;

    /**
     * 接口URL
     */
    private String apiUrl;

    /**
     * 菜单Id
     */
    private Long menuId;

    /**
     * 父ID
     */
    private Long parentId;

    /**
     * 角色Id
     */
    private List<Long> roleIds;

    /**
     * 菜单状态
     */
    private Integer status;

}
