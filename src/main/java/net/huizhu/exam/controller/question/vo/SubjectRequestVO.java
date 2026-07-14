package net.huizhu.exam.controller.question.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectRequestVO {

    private Long subjectId;

    /**
     * 题库类型 0.公共  1.私有
     */
    private Integer subjectType;
}
