package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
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
public class HzPaper implements Serializable {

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
    * 试卷名称
    */
    private String title;

    /**
    * 组卷方式1:随机组卷2:抽题组卷3:选题组卷
    */
    private Integer mode;

    /**
    * 分类1:BIM
    */
    private Integer classification;

    /**
    * 分数
    */
    private Double points;

    /**
    * 创建时间
    */
    private LocalDateTime createTime;

    /**
    * 创建人
    */
    private Long userId;

    /**
    * 名称
    */
    private String name;


}
