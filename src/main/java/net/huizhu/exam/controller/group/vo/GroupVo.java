package net.huizhu.exam.controller.group.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GroupVo {

    private Long id;

    /**
     * 组名称
     */
    private String name;

    /**
     * 机构ID
     */
    private String institutionId;

    /**
     * 机构名称
     */
    private String institutionName;

    /**
     * 组类型0:默认
     */
    private Integer type;

    /**
     * 管理者ID
     */
    private Long admin;

    /**
     * 创建时间
     */
    private LocalDateTime createtime;

}
