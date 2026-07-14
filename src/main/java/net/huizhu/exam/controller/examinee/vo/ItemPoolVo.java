package net.huizhu.exam.controller.examinee.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemPoolVo {

    /**
     * 科目ID
     */
    private Long subjectId;

    /**
     * 题目
     */
    private String title;

    /**
     * 选择A
     */
    private String optionA;

    /**
     * 选择B
     */
    private String optionB;

    /**
     * 选择C
     */
    private String optionC;

    /**
     * 选择D
     */
    private String optionD;

    /**
     * 选择E
     */
    private String optionE;

    /**
     * 选择F
     */
    private String optionF;

    /**
     * 正确答案
     */
    private String answer;

    /**
     * 题目类型:0单选1:多选2:判断
     */
    private Integer type;

    /**
     * 题目解析
     */
    private String analysis;

    /**
     * 题目图片
     */
    private String imageUrl;

    /**
     * vip等级
     */
    private Integer level;

    // 扩展字段
    /**
     *  难度等级
     */
    private Integer difficulty;

    /**
     * 整体解析
     */
    private String titleAnalysis;

}
