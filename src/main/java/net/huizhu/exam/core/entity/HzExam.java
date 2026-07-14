package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
public class HzExam implements Serializable {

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
     * 用户机构ID
     */
    private String institutionId;

    /**
     * 用户机构名称
     */
    private String institutionName;

    /**
    * 考试名称
    */
    private String title;

    /**
    * 考试描述
    */
    private String content;

    /**
    * 考试类型 1:正式2:模拟
    */
    private Integer type;

    /**
    * 考试状态0:未开始1:进行中2:已结束
    */
    private Integer state;

    /**
    * 是否限时0:不限时1:限时
    */
    private Integer timeLimit;

    /**
    * 开始时间
    */
    private LocalDateTime startTime;

    /**
    * 结束时间
    */
    private LocalDateTime endTime;

    /**
    * 创建时间
    */
    private LocalDateTime createTime;

    /**
    * 实际开始时间
    */
    private LocalDateTime actualStartTime;

    /**
    * 实际结束时间
    */
    private LocalDateTime actualEndTime;

    /**
    * 总分数
    */
    private Double totalScore;

    /**
    * 总时长（分钟）
    */
    private Integer totalTime;

    /**
    * 及格分数
    */
    private Double qualifyScore;

    /**
    * 考试结果显示0:仅显示感谢文字1:感谢文字加成绩2:试卷明细
    */
    private Integer result;

    /**
    * 考前注意事项
    */
    private String note;

    /**
    * 考后感谢文字
    */
    private String thank;

    /**
    * 考试权限0:完全公开1:组开放2:密码进入
    */
    private Integer auth;

    /**
     * 试卷ID
     */
    @TableField(exist = false)
    private Long paperId;


}
