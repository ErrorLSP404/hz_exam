package net.huizhu.exam.controller.question.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;
import net.huizhu.exam.controller.question.vo.AnswerVO;
import net.huizhu.exam.controller.question.vo.SubjectRequestVO;
import net.huizhu.exam.controller.subject.vo.SubjectVO;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class QuestionRequestDTO extends BaseRequest {

    /**
     *  操作类型：0.添加 1.修改
     */
    private Integer options;

    /**
     * 题目id
     */
    private  Long titleId;

    /**
     * 试题ids
     */
    private List<Long> titleIdList;

    /**
     * 题目类型:0单选1:多选2:判断
     */
    private Integer questionType;

    /**
     * 难度等级：0.普通  1.较难
     */
    private Integer difficulty;

    /**
     * 题库id
     */
    private List<SubjectRequestVO> subjectVOList;

    /**
     * 题目内容
     */
    private String title;

    /**
     * 整题解析
     */
    private String titleAnalysis;

    /**
     * 答案集合
     */
    private List<AnswerVO> answerVOList;

    /**
     * VIP等级
     */
    private Integer level;

    /**
     * 答案解析
     */
    private String analysis;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 图片后缀
     */
    private String ext;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 组码
     */
    private String groupCode;

    /**
     * 题库类型
     */
    private Integer subjectType;

    /**
     * 题库id
     */
    private Long subjectId;


    /**
     * 题库Id
     */
    private List<Integer> subjectIdList;
}
