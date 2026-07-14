package net.huizhu.exam.controller.institution.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.core.entity.SysInstitution;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class InstitutionResponseDTO extends BaseResponse {

    private List<SysInstitution> sysInstitutionList;


}
