package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FormStatusEnum {

    OPENING(1,"审核中"),OPENED(2,"已审核");

    private Integer code;
    private String desc;

}
