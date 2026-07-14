package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PassEnum {

    NOPASS(0,"未通过"),PASS(1,"通过");

    private Integer code;
    private String desc;

}
