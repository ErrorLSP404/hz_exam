package net.huizhu.exam.controller.exam.dto;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;
import net.huizhu.exam.controller.exam.assist.ItemConfigAssist;

import java.util.List;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ExamRequest extends BaseRequest {

    /**
     * 考试ID
     */
    private Long examId;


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
    private Integer type = 1;

    /**
     * 是否限时0:不限时1:限时
     */
    private Integer timeLimit = 0;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 总分数
     */
    private Double totalScore = 0.00;

    /**
     * 总时长（分钟）
     */
    private Integer totalTime = 0;

    /**
     * 及格分数
     */
    private Double qualifyScore =  0.00;

    /**
     * 考试结果显示0:仅显示感谢文字1:感谢文字加成绩2:试卷明细
     */
    private Integer result = 0;

    /**
     * 考前注意事项
     */
    private String note;

    /**
     * 考后感谢文字
     */
    private String thank = "感谢您的作答！";

    /**
     * 考试权限0:完全公开1:组开放2:密码进入
     */
    private Integer auth = 0;

    /**
     * 数值
     */
    private List<String> values;


    /**
     * 题库设置
     */
    private List<ItemConfigAssist> itemConfigAssistList;


    /**
     * 延迟(分钟)
     */
    private Integer delay;

    /**
     * 考生ID
     */
    private Long userId;

    /**
     * 本场考试ID
     */
    private Long userExamInfoId;

    /**
     * 状态 考试状态1:进行中 2已考完 3停止考试
     */
    private Integer  status;

    /**
     * 备注
     */
    private String  remarks;

    private String search;
}
