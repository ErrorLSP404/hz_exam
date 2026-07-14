package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InstitutionServiceEnum {

    NOSERVICE(0,"未开通"),EXAMSERVICE(1,"考试服务");

    private Integer code;
    private String desc;
}
