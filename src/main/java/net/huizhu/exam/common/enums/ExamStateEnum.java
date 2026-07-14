package net.huizhu.exam.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExamStateEnum {

    //考试状态0:未开始1:进行中2:已结束
    NOTSTARTED(0,"未开始"),STARTING(1,"进行中"),END(2,"以结束");


    private Integer code;
    private String desc;
}
