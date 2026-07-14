package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserTypeEnum {

    ADMIN(0,"管理员"),CREATOR(1,"创建者"),STUDENT(2,"普通用户");

    private Integer code;
    private String desc;

}
