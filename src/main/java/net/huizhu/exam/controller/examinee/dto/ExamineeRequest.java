package net.huizhu.exam.controller.examinee.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;
import net.huizhu.exam.controller.examinee.assist.UsePaperAssist;
import net.huizhu.exam.controller.examinee.vo.OptionVo;

import java.util.List;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ExamineeRequest extends BaseRequest {

    private Long examId;

    private Long quId;

    private String password;

    private Long userExamInfoId;

    private Long paperId;

    private List<UsePaperAssist> usePaperAssistList;

    private List<OptionVo> answerlist;
}
