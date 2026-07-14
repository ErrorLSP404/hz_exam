package net.huizhu.exam.controller.subject.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import net.huizhu.exam.core.entity.HzSubject;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectVO {

    /**
     * 题库名称
     */
    private HzSubject hzSubject;

    /**
     * 单选题数量
     */
    private Integer radioCount;

    /**
     * 多选题数量
     */
    private Integer multiCount;

    /**
     * 判断题数量
     */
    private Integer judgeCount;

    /**
     * 创建时间
     */
    private String createDate;

    /**
     * 题库类型 0.公共  1.私有
     */
    private Integer subjectType;
}
