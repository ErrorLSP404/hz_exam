package net.huizhu.exam.controller.exam.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.controller.exam.vo.ExamVo;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.core.entity.HzExam;

import java.util.List;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExamResponse extends BaseResponse {

    private ExamVo examVo;

    private List<UserExamVo> userExamVoList;

    private List<ExamVo> examVoList;

    private List<UserExamInfoVo> userExamInfoVoList;



}
