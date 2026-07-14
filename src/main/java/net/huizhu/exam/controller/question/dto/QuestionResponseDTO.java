package net.huizhu.exam.controller.question.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.controller.question.vo.QuestionVO;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionResponseDTO extends BaseResponse {

    private List<QuestionVO> questionVOList;

    private QuestionVO questionVO;

    private Long total;



}
