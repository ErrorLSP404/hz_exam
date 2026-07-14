package net.huizhu.exam.controller.exam.assist;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ItemConfigAssist {

    /**
     * 题库ID
     */
    private Long itemPoolSubjectId;

    /**
     * 题库类型 0:公共题库1:私有题库
     */
    private Integer itemPoolType = 0;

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
