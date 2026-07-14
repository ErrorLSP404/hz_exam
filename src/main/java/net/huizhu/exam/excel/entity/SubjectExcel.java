package net.huizhu.exam.excel.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class SubjectExcel {

    /**
     * 试题类型
     */
    @ExcelProperty(value = "试题类型",index = 0)
    private Integer questionType;
    /**
     * 试题内容
     */
    @ExcelProperty(value = "试题内容",index = 1)
    private String title;
    /**
     * 选项A
     */
    @ExcelProperty(value = "选项A",index = 2)
    private String optionA;
    /**
     * 选项B
     */
    @ExcelProperty(value = "选项B",index = 3)
    private String optionB;
    /**
     * 选项C
     */
    @ExcelProperty(value = "选项C",index = 4)
    private String optionC;
    /**
     * 选项D
     */
    @ExcelProperty(value = "选项D",index = 5)
    private String optionD;
    /**
     * 选项E
     */
    @ExcelProperty(value = "选项E",index = 6)
    private String optionE;
    /**
     * 选项F
     */
    @ExcelProperty(value = "选项F",index = 7)
    private String optionF;
    /**
     * 正确答案
     */
    @ExcelProperty(value = "正确答案",index = 8)
    private String answer;
    /**
     * 答案解析
     */
    @ExcelProperty(value = "答案解析",index = 9)
    private String analysis;
    /**
     * 整题解析
     */
    @ExcelProperty(value = "整题解析",index = 10)
    private String titleAnalysis;
    /**
     * 难度等级
     */
    @ExcelProperty(value = "难度等级",index = 11)
    private Integer difficulty;

}
