package net.huizhu.exam.common.api;

/**
 * 封装API的错误码
 * Created by lsp on 2021/8/5.
 */
public interface IErrorCode {
    long getCode();

    String getMessage();
}
