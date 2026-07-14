package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 禁用状态
 */
@Getter
@AllArgsConstructor
public enum IsDelEnum {

    IS_DEL_YES(-1,"删除"),IS_DEL_NO(0,"正常"),IS_STOP(1,"停止");

    private Integer code;
    private String desc;

}
