package net.huizhu.exam.controller.examinee.vo;


import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HzPaperQuVo {


    private Long id;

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
     * 分值
     */
    private Double score;

    /**
     * 问题排序
     */
    private Integer sort;


    /**
     * 选项
     */
    private List<OptionVo> answerlist;

    /**
     * 是否已答
     */
    private Boolean answered = false;




}
