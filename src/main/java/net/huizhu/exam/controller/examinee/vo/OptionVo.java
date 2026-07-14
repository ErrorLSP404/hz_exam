package net.huizhu.exam.controller.examinee.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OptionVo {

    private String id;

    private String abc;

    private Boolean checked = false;

    private String content;

    private Long paperId;

    private Long quId;

    private Integer sort;

}
