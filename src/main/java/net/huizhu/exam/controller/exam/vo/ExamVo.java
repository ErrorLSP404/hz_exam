package net.huizhu.exam.controller.exam.vo;


import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.core.entity.HzPaperRule;
import net.huizhu.exam.core.entity.SysGroup;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExamVo {

    /**
     * 考试ID
     */
    private Long id;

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

    private String startTimeView;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    private String endTimeView;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    private String createTimeView;

    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;

    private String actualStartTimeView;

    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;


    private String actualEndTimeView;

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
     * 密码
     */
    private String password;

    private Long paperId;

    private Boolean paperExist = false;

    /**
     * 组列表
     */
    private List<SysGroup> sysGroupList;

    /**
     * 题库规则列表
     */
    private List<HzPaperRule> paperRuleList;

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
        this.startTimeView = LocalDateTimeUtil.format(startTime, DatePattern.NORM_DATETIME_PATTERN);
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        this.endTimeView = LocalDateTimeUtil.format(endTime, DatePattern.NORM_DATETIME_PATTERN);
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
        this.createTimeView = LocalDateTimeUtil.format(createTime, DatePattern.NORM_DATETIME_PATTERN);
    }

    public void setActualStartTime(LocalDateTime actualStartTime) {
        this.actualStartTime = actualStartTime;
        this.actualStartTimeView = LocalDateTimeUtil.format(actualStartTime, DatePattern.NORM_DATETIME_PATTERN);
    }

    public void setActualEndTime(LocalDateTime actualEndTime) {
        this.actualEndTime = actualEndTime;
        this.actualEndTimeView =  LocalDateTimeUtil.format(actualEndTime, DatePattern.NORM_DATETIME_PATTERN);
    }
}
