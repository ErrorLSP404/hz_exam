package net.huizhu.exam.controller.exam.vo;


import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserExamInfoVo {

    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 考试ID
     */
    private Long examId;

    /**
     * 考试名称
     */
    private String title;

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
     * 考试状态1:进行中2已考完3停止考试4未交卷5阅卷中
     */
    private Integer status;

    /**
     * 备注
     */
    private String remarks;

    private String examTimeView;

    public void setExamTime(LocalDateTime examTime) {
        this.examTime = examTime;
        this.examTimeView =  LocalDateTimeUtil.format(examTime, DatePattern.NORM_DATETIME_PATTERN);
    }
}
