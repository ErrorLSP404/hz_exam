package net.huizhu.exam.controller.examinee.assist;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class UsePaperAssist {

    /**
     * 问题ID
     */
    private Long quId;

    /**
     * 用户回答
     */
    private String answer;

}
