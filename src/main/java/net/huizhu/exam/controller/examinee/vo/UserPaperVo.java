package net.huizhu.exam.controller.examinee.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserPaperVo {

    /**
     * 试卷ID
     */
    private Long paperId;

    /**
     * 题目
     */
    private String title;

    /**
     * 题目图片
     */
    private String imageUrl;

    /**
     * 题目类型:0单选1:多选2:判断
     */
    private Integer type;

    /**
     * 问题排序
     */
    private Integer sort;

    /**
     * 分值
     */
    private Double score;

    /**
     * 正确答案
     */
    private String correctAnswer;

    /**
     * 题库ID
     */
    private Long itemPoolId;

    /**
     * 题库类型 0:公共题库1:自定义题库
     */
    private Integer itemPoolType;

    /**
     * 选项
     */
    @TableField("`option`")
    private String option;

    /**
     * 用户回答
     */
    private String answer;

    /**
     * 是否正确0:不正确1:正确
     */
    private Integer isRight;
}
