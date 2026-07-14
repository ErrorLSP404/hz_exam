package net.huizhu.exam.common.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Component
@ConfigurationProperties(prefix = "upload")
public class UploadConfig {

    //文件服务器地址
    public  static String fileUrl;

    // MTJ地址
    public static String mtjUrl;

    public void setMtjUrl(String mtjUrl) {
        UploadConfig.mtjUrl = mtjUrl;
    }

    public void setFileUrl(String fileUrl) {
        UploadConfig.fileUrl = fileUrl;
    }
}
