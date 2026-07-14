package net.huizhu.exam.controller.menu.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.core.entity.SysRole;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MenuRoleVo {

    private Integer menuType;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    private String menuName;

    private String menuUrl;

    private String apiUrl;

    private Integer sort;

    private String remark;

    private Long menuId;

    private Long parentId;

    private Integer type;

    private List<SysRole> roleIds;

}
