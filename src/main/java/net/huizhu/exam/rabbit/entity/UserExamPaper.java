package net.huizhu.exam.rabbit.entity;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.examinee.assist.UsePaperAssist;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class UserExamPaper {

    private Long userId;

    private Long examId;

    private Long userExamInfoId;

    private Long paperId;

    private List<UsePaperAssist> usePaperList;

}
