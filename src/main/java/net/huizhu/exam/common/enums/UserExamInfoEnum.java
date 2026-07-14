package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserExamInfoEnum {

    //状态1:进行中2已考完3停止考试
    EXAMING(1,"进行中"),ENDEXAM(2,"已考完"),STOPEXAM(3,"停止考试"),NOTPAPER(4,"未交卷"),CORRECT(5,"阅卷中");



    private Integer code;
    private String desc;
}
