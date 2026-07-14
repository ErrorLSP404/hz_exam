package net.huizhu.exam.excel.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class UserExcel {

    @ExcelProperty(value = "name",index = 0)
    private String name;

    @ExcelProperty(value = "idcard",index = 1)
    private String idcard;

    @ExcelProperty(value = "password",index = 2)
    private String  password;

    @ExcelProperty(value = "mobile",index = 3)
    private String  mobile;
}
