package net.huizhu.exam.controller.subject.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.controller.subject.vo.SubjectVO;
import net.huizhu.exam.core.entity.HzSubject;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectResponseDTO extends BaseResponse {

    private List<SubjectVO> subjectVOList;

    private HzSubject subject;

    private Long total;
}
