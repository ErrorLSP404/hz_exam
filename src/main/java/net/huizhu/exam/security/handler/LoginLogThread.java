package net.huizhu.exam.security.handler;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.net.NetUtil;
import cz.mallat.uasparser.UserAgentInfo;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.util.IPEntity;
import net.huizhu.exam.common.util.IPUtils;
import net.huizhu.exam.common.util.SpringUtil;
import net.huizhu.exam.common.util.UserAgentUtil;
import net.huizhu.exam.core.entity.LoginLog;
import net.huizhu.exam.core.service.ILoginLogService;



@Slf4j
public class LoginLogThread extends Thread{

    private ILoginLogService iLoginLogService;

    private  String userAgent;

    private String ipAddress;

    private Long userid;

    private Integer source;

    public LoginLogThread(String userAgent,String ip,Long userid){
        this.userAgent = userAgent;
        this.ipAddress = ip;
        this.userid = userid;
        this.iLoginLogService = SpringUtil.getBean(ILoginLogService.class);
    }

    @Override
    public void run() {
        addloginlog();
    }

    public void addloginlog(){
        try {
            UserAgentInfo userAgentInfo = UserAgentUtil.uasParser.parse(userAgent);
            StringBuilder addresses = new StringBuilder();
            IPEntity ipMsg;
            if(NetUtil.isInnerIP(ipAddress)){
                ipMsg = new IPEntity();
                ipMsg.setCountryName("本地");
                ipMsg.setProvinceName("局域网");
                ipMsg.setCityName("访问");
            }else{
                ipMsg = IPUtils.getIPMsg(ipAddress);
            }
            addresses.append(ipMsg.getCountryName()).append("·");
            addresses.append(ipMsg.getProvinceName()).append("·");
            addresses.append(ipMsg.getCityName());
            LoginLog loginlog = new LoginLog();
            loginlog.setLogUserId(userid);
            loginlog.setLogIp(ipAddress);
            loginlog.setLogAddress(addresses.toString());
            loginlog.setLogTime(LocalDateTimeUtil.now());
            loginlog.setLogBrowserinfo(userAgentInfo.getUaFamily());
            String osName = userAgentInfo.getOsName();
            switch (osName){
                case "Android":
                    source = 2;
                    break;
                case "iOS":
                    source = 2;
                    break;
                default:
                    source = 1;
                    break;
            }
            loginlog.setLogSource(source);
            loginlog.setLogOsinfo(osName);
            loginlog.setLogDeviceType(userAgentInfo.getDeviceType());
            iLoginLogService.save(loginlog);
        }catch (Exception e){
            e.printStackTrace();
            log.error("登录记录线程出错",e);
        }
    }

}
