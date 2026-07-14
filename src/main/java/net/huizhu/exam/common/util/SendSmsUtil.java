package net.huizhu.exam.common.util;


import cn.hutool.json.JSONUtil;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 短信服务工具类
 */
@Slf4j
public class SendSmsUtil {

    public static boolean sendCode(String template,String mobile,Map<String,Object> map,String accessKeyId,String accessKeySecret,String singName) throws Exception {
        Client client = createClient(accessKeyId, accessKeySecret);


        SendSmsRequest sendSmsRequest = new SendSmsRequest()
                .setPhoneNumbers(mobile)
                .setSignName(singName)
                .setTemplateCode(template)
                .setTemplateParam(JSONUtil.toJsonStr(map));

        SendSmsResponse sendSmsResponse = client.sendSms(sendSmsRequest);
        String code = sendSmsResponse.getBody().getCode();
        if (code != null && code.equals("OK")) {
            // 短信发送成功
            log.debug(code);
            return true;
        }else {
            log.debug("发送失败，code={},message={}", code, sendSmsResponse.getBody().getMessage());
            return false;
        }

    }


    private static Client createClient(String accessKeyId, String accessKeySecret) throws Exception {
        Config config = new Config()
                // 您的AccessKey ID
                .setAccessKeyId(accessKeyId)
                // 您的AccessKey Secret
                .setAccessKeySecret(accessKeySecret);
        // 访问的域名
        config.endpoint = "dysmsapi.aliyuncs.com";
        return new Client(config);
    }



}
