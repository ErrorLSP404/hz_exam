package net.huizhu.exam.common.excetion;

import net.huizhu.exam.common.api.CommonResult;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * excel异常处理类
 */
@ControllerAdvice
public class ExcelExceptionHandler {

    @ExceptionHandler(ExcelException.class)
    @ResponseBody
    public CommonResult error(ExcelException e){
        return CommonResult.failed(e.getMessage());
    }

}
