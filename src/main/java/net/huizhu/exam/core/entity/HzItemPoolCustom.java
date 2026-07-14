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
    * 考试题目表
    * </p>
*
* @author lsp
* @since 2021-08-06
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class HzItemPoolCustom implements Serializable {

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
     * 机构码
     */
    private String institutionId;

    /**
     * 机构名称
     */
    private String institutionName;

    /**
     * 难度等级
     */
    private Integer difficulty;

    /**
     * 整体解析
     */
    private String titleAnalysis;

    /**
     * 分组码
     */
    private String groupCode;

}
