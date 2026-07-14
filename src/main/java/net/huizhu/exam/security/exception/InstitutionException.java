package net.huizhu.exam.security.exception;

import org.springframework.security.core.AuthenticationException;


public class InstitutionException extends AuthenticationException {

    private Object date;

    public InstitutionException(String msg) {
        super(msg);
    }

    public InstitutionException(String msg,Object date) {
        super(msg);
        this.date = date;
    }

    public Object getDate() {
        return date;
    }

    public InstitutionException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
