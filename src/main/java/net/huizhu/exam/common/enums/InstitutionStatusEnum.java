package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InstitutionStatusEnum {

    DELETE(-1,"删除"),NORMAL(0,"正常"),STOP(1,"停止");

    private Integer code;
    private String desc;
}
