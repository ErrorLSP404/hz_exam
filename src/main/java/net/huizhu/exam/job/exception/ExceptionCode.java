package net.huizhu.exam.job.exception;

/**
 * 统一异常码接口定义
 *
 * @author 睁眼看世界
 * @date 2018/11/11
 */

public interface ExceptionCode {

    /**
     * 获取异常编码
     *
     * @return 异常码
     */
    int getCode();

    /**
     * 获取异常信息
     *
     * @return 异常信息
     */
    String getInfo();
}
