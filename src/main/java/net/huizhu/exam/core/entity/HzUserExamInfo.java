package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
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
* @since 2021-08-10
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hz_user_exam_info")
public class HzUserExamInfo implements Serializable {

    private static final long serialVersionUID = 1L;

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
    * 用户ID
    */
    private Long userId;

    /**
    * 考试ID
    */
    private Long examId;

    /**
    * 考试时间
    */
    private LocalDateTime examTime;

    /**
    * 用时(分)
    */
    private Integer useTime;

    /**
    * 本次分数
    */
    private Double score;

    /**
    * 是否通过
    */
    private Integer passed;

    /**
    * 考试状态1:进行中2已考完3停止考试
    */
    private Integer status;

    /**
    * 备注
    */
    private String remarks;


}
