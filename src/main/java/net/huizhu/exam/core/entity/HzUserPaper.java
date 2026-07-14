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
* @since 2021-08-06
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class HzUserPaper implements Serializable {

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
     * 本次考试ID
     */
    private Long examInfoId;

    /**
     * 试卷ID
     */
    private Long paperId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 问题ID
     */
    private Long quId;

    /**
     * 用户回答
     */
    private String answer;

    /**
     * 是否正确0:不正确1:正确
     */
    private Integer isRight;

    /**
     * 得分
     */
    private Double score;



}
