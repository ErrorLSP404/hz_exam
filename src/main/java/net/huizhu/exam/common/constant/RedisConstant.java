package net.huizhu.exam.common.constant;

/**
 * Redis常量
 * Created by lsp on 2021/8/5.
 */
public class RedisConstant {

    public static final String RESOURCE_ROLES_MAP = "EXAM_AUTH:RESOURCE_ROLES_MAP";

    public static final String EXAM_ANSWER_MAP = "EXAM_ANSWER:EXAM_ANSWER_MAP";

    public static final String USER_ANSWER_MAP = "USER_ANSWER:USER_ANSWER_MAP";

    public static String getLOGIN(String key) {
        return RegisterConstant.PROJECT_NAME+":"+key+":login";
    }

    public static String getVERIFY(String key) {
        return RegisterConstant.PROJECT_NAME+":"+key+":verify";
    }

    public static String getForget(String key) {
        return RegisterConstant.PROJECT_NAME+":"+key+":forget";
    }

}
