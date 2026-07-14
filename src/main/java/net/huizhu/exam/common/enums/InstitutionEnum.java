package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InstitutionEnum {

    AUTOTROPHY(0,"自营"),OTHER(1,"第三方");

    private Integer code;
    private String desc;
}
