package net.huizhu.exam.controller.paper.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;
import net.huizhu.exam.core.entity.HzPaperQu;

import java.util.List;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PaperRequest extends BaseRequest {


    /**
     * 考试ID
     */
    private Long examId;

    /**
     * 试卷ID
     */
    private Long paperId;

    /**
     * 单选题集合
     */
    private List<HzPaperQu> radioList;

    /**
     * 多选题集合
     */
    private  List<HzPaperQu> multiList;

    /**
     * 判断题集合
     */
    private  List<HzPaperQu> judgeList;


}
