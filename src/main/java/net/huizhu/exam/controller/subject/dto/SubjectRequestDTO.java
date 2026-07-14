package net.huizhu.exam.controller.subject.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class SubjectRequestDTO extends BaseRequest {


    /**
     * 试题Id
     */
    private Long subjectId;

    /**
     * 操作选项 0添加 1修改
     */
    private Integer options;

    /**
     * 题库名称
     */
    private String subjectName;

    /**
     * 题库备注
     */
    private String remark;

    /**
     * 题库ID
     */
    private List<Long> subjectIdList;

    /**
     * 机构码
     */
    private String institutionId;

}
