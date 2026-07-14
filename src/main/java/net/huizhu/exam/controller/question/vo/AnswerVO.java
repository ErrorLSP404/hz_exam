package net.huizhu.exam.controller.question.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnswerVO {

    /**
     * 答案Id
     */
    private Integer id;

    /**
     * 答案内容
     */
    private String answerContent;

    /**
     * 是否是答案:0.是答案  1.不是答案
     */
    private Integer isAnalysis;

}
