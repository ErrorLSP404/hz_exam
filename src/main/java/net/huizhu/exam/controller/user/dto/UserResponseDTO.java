package net.huizhu.exam.controller.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.controller.user.vo.UserExtVO;
import net.huizhu.exam.controller.user.vo.UserVO;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponseDTO extends BaseResponse {

    private UserVO userVO;

    private UserExtVO userExtVO;

    private List<UserVO> userVOList;

    private Long total;

}
