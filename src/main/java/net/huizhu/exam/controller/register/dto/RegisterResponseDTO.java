package net.huizhu.exam.controller.register.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.core.entity.InstitutionLog;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegisterResponseDTO extends BaseResponse {

    /**
     * 机构码
     */
    private String organizationCode;

    /**
     * 审核对象
     */
    private InstitutionLog institutionLog;


}
