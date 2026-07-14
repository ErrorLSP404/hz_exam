package net.huizhu.exam.controller.group.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseRequest;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class SysGroupRequest extends BaseRequest {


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
