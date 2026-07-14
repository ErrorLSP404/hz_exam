package net.huizhu.exam.controller.exam.vo;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserExamVo {

    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名称
     */
    private String name;

    /**
     * 考试ID
     */
    private Long examId;

    /**
     * 考试名称
     */
    private String title;

    /**
     * 考试次数
     */
    private Integer tryCount;

    /**
     * 最高分数
     */
    private Double maxScore;

    /**
     * 是否通过
     */
    private Integer passed;

    /**
     * 延迟(分钟)
     */
    private Integer delay;

    private Integer totalTime;

    private String groupName = "";

    private LocalDateTime lastExam;

    private String lastExamView;

    public void setGroupName(String groupName) {
        if(StrUtil.isNotBlank(groupName)){
            this.groupName = groupName;
        }
    }

    public void setLastExam(LocalDateTime lastExam) {
        this.lastExam = lastExam;
        this.lastExamView = LocalDateTimeUtil.format(lastExam, DatePattern.NORM_DATETIME_PATTERN);;
    }
}
