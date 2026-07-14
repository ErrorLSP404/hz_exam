package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RightEnum {

    ERROR(0,"错误"),RIGHT(1,"正确");

    private Integer code;
    private String desc;

}
