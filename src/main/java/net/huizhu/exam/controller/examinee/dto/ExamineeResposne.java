package net.huizhu.exam.controller.examinee.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.controller.exam.vo.ExamVo;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.controller.examinee.vo.*;
import net.huizhu.exam.core.entity.HzPaperQu;

import java.util.List;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExamineeResposne extends BaseResponse {

    private Boolean resubmit = false;

    private ExamVo examVo;

    private List<ExamVo> examVoList;

    private List<UserExamVo> userExamVoList;

    private List<UserExamInfoVo> userExamInfoVoList;

    private Long userExamInfoId;

    private Long paperId;

    private Long totalTime;

    private String actualStartTimeView;

    /**
     * 单选题集合
     */
    private  List<HzPaperQuVo> radioList;

    /**
     * 多选题集合
     */
    private  List<HzPaperQuVo> multiList;

    /**
     * 判断题集合
     */
    private  List<HzPaperQuVo> judgeList;


    private List<UserPaperVo> userRadioList;

    private List<UserPaperVo> userMultiList;

    private List<UserPaperVo> userJudgeList;
    /**
     * 考后感谢文字
     */
    private String thank;

    private List<UserBookVo> userBookVoList;

    /**
     * 题库
     */
    private ItemPoolVo itemPoolVo;


    private List<OptionVo> answerlist;

    public void setTotalTime(Long totalTime) {
        this.totalTime = totalTime/1000;
    }
}
