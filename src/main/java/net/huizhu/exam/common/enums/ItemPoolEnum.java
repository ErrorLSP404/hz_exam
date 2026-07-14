package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ItemPoolEnum {

    //题目类型:0单选1:多选2:判断
    RADIO(1,"单选"),MULTI(2,"多选"),JUDGE(3,"判断");

    private Integer code;
    private String desc;
}
