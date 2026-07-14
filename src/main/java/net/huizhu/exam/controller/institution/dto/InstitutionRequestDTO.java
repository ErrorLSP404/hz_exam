package net.huizhu.exam.controller.institution.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class InstitutionRequestDTO extends BaseRequest {

    /**
     * 机构名称
     */
    private String institutionName;

    /**
     * 总数
     */
    private Long total;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 机构id
     */
    private Long id;

    /**
     * 套餐id
     */
    private Long comboId;

    /**
     * 是否通过:1 已通过  2.未通过
     */
    private Integer pass;

}
