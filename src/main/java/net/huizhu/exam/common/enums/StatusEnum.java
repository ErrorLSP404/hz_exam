package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StatusEnum {

    ACTIVATE(1,"正常"),FORBIDDEN(0,"禁用");

    private Integer code;
    private String desc;
}
