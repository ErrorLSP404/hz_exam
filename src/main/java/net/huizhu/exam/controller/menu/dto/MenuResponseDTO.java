package net.huizhu.exam.controller.menu.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.controller.menu.vo.MenuRoleVo;
import net.huizhu.exam.controller.menu.vo.MenuVO;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MenuResponseDTO extends BaseResponse {

    private List<MenuVO> menuVOList;

    private MenuRoleVo menuRoleVo;

}
