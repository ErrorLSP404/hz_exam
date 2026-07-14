package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
* @since 2021-08-11
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class HzPaperRule implements Serializable {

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

    private Long paperId;

    /**
    * 题库ID
    */
    private Long itemPoolSubjectId;

    /**
    * 题库类型 0:公共题库1:私有题库
    */
    private Integer itemPoolType;

    /**
    * 单选题数量
    */
    private Integer radioCount;

    /**
    * 单选题分数
    */
    private Double radioScore;

    /**
    * 多选题数量
    */
    private Integer multiCount;

    /**
    * 多选题分数
    */
    private Double multiScore;

    /**
    * 判断题数量
    */
    private Integer judgeCount;

    /**
    * 判断题分数
    */
    private Double judgeScore;


}
