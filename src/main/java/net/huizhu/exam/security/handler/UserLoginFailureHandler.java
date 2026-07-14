package net.huizhu.exam.security.handler;


import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.security.exception.InstitutionException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @Description 登录失败处理类
 * @Author Sans
 * @CreateTime 2019/10/3 9:06
 */
@Slf4j
@Component
public class UserLoginFailureHandler implements AuthenticationFailureHandler {
    /**
     * 登录失败返回结果
     * @Author Sans
     * @CreateTime 2019/10/3 9:12
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception){
        // 这些对于操作的处理类可以根据不同异常进行不同处理
        if (exception instanceof UsernameNotFoundException){
            log.info("【登录失败】"+exception.getMessage());
            CommonResult.responseJson(response,CommonResult.resultCode(500,"用户名不存在"));
        }
        if (exception instanceof LockedException){
            log.info("【登录失败】"+exception.getMessage());
            CommonResult.responseJson(response,CommonResult.resultCode(500,"用户被冻结"));
        }
        if (exception instanceof BadCredentialsException){
            log.info("【登录失败】"+exception.getMessage());
            CommonResult.responseJson(response,CommonResult.resultCode(500,"用户名密码不正确"));
        }
        if(exception instanceof InstitutionException){
            String message = exception.getMessage();
            switch (message){
                case "501":
                    CommonResult.responseJson(response,CommonResult.resultCode(200,"2001"));
                    break;
                case "502":
                    CommonResult.responseJson(response,CommonResult.resultCode(200,"2002"));
                    break;
                case "503":
                    CommonResult.responseJson(response,CommonResult.resultCode(200,"2003"));
                    break;
                case "504":
                    CommonResult.responseJson(response,CommonResult.resultCode(200,"2004",((InstitutionException) exception).getDate()));
                    break;
                case "506":
                    CommonResult.responseJson(response,CommonResult.resultCode(200,"2006"));
                    break;
                default:
                    CommonResult.responseJson(response,CommonResult.resultCode(200,"2005"));
                    break;
            }
        }
        CommonResult.responseJson(response,CommonResult.resultCode(500,"登录失败"));
    }
}