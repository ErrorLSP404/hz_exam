package net.huizhu.exam.controller.question.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuestionVO implements Serializable {

    private Long questionId;

    private String groupCode;

    private Integer questionType;

    private String title;

    private String createDate;

    /**
     * 题库类型 0.公共  1.私有
     */
    private Integer subjectType;
    /**
     * 难度等级：0.普通  1.较难
     */
    private Integer difficulty;
    /**
     * 题库集合
     */
    private List<SubjectRequestVO> subjectVOList;
    /**
     * 答案集合
     */
    private List<AnswerVO> answerVOList;
    /**
     * VIP等级
     */
    private Integer level;
    /**
     * 图片地址
     */
    private String imageUrl;
    /**
     * 整题解析
     */
    private String titleAnalysis;
    /**
     * 答案解析
     */
    private String analysis;

}
