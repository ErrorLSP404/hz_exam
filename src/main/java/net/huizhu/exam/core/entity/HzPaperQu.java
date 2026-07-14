package net.huizhu.exam.core.entity;


import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* <p>
    * 
    * </p>
*
* @author lsp
* @since 2021-08-06
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HzPaperQu implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
    * 创建时间
    */
    private LocalDateTime gmtCreate;

    /**
    * 修改时间
    */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime gmtModified;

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


}
