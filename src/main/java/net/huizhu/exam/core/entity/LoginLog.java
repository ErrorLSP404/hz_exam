package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* <p>
    * 
    * </p>
*
* @author lsp
* @since 2021-08-06
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class LoginLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
    * 登录用户id
    */
    private Long logUserId;

    /**
    * 登录ip
    */
    private String logIp;

    /**
    * ip归属
    */
    private String logAddress;

    /**
    * 登陆时间
    */
    private LocalDateTime logTime;

    /**
    * 来源1.网页2.APP
    */
    private Integer logSource;

    /**
    * 浏览器信息
    */
    @TableField("log_browserInfo")
    private String logBrowserinfo;

    /**
    * 操作系统信息
    */
    @TableField("log_osInfo")
    private String logOsinfo;

    /**
    * 设备类型
    */
    private String logDeviceType;


}
