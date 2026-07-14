package net.huizhu.exam.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SubjectEnum {

    PUBLIC_SUB(0,"公共题库"),PRIVATE_SUB(1,"私有题库");

    private Integer code;
    private String desc;

}
