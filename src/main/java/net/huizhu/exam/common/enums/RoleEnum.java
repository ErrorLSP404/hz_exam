package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RoleEnum {

    ADMIN(1L,"管理员"),USER(2L,"普通用户"),ORGANIZER(3L,"组织创建者");

    private Long code;
    private String desc;
}
