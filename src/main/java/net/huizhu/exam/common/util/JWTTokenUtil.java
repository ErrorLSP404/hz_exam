package net.huizhu.exam.common.util;

import com.alibaba.fastjson.JSON;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.config.JWTConfig;
import net.huizhu.exam.security.entity.SelfUserEntity;

import java.util.Date;

/**
 * JWT工具类
 * @Author lsp
 * @CreateTime 2021/8/5 7:42
 */
@Slf4j
public class JWTTokenUtil {

    /**
     * 私有化构造器
     */
    private JWTTokenUtil(){}

    /**
     * 生成Token
     * @Author lsp
     * @CreateTime 2021/8/5 12:16
     * @Param  selfUserEntity 用户安全实体
     * @Return Token
     */
    public static String createAccessToken(SelfUserEntity selfUserEntity){
        // 登陆成功生成JWT
        String token = Jwts.builder()
                // 放入用户名和用户ID
                .setId(selfUserEntity.getUserId()+"")
                // 主题
                .setSubject(selfUserEntity.getIdCard())
                // 签发时间
                .setIssuedAt(new Date())
                // 签发者
                .setIssuer("hz")
                // 自定义属性 放入用户拥有权限
                .claim("authorities", JSON.toJSONString(selfUserEntity.getAuthorities()))
                // 自定义属性 放入用户状态
                .claim("status",selfUserEntity.getStatus())
                // 自定义属性 放入组织码
                .claim("institutionId",selfUserEntity.getInstitutionId())
                // 自定义属性 放入组织名称
                .claim("institutionName",selfUserEntity.getInstitutionName())
                // 失效时间
                .setExpiration(new Date(System.currentTimeMillis() + JWTConfig.expiration))
                // 签名算法和密钥
                .signWith(SignatureAlgorithm.HS512, JWTConfig.secret)
                .compact();
        return token;
    }
}