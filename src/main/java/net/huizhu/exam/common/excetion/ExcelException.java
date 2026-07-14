package net.huizhu.exam.common.excetion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExcelException extends RuntimeException{
    
    private String message;

}
