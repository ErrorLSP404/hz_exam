package net.huizhu.exam.security.authorize;

import cn.hutool.core.convert.Convert;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.config.JWTConfig;
import net.huizhu.exam.common.constant.AuthConstant;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.util.IPUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.ConfigAttribute;
import org.springframework.security.access.SecurityConfig;
import org.springframework.security.web.FilterInvocation;
import org.springframework.security.web.access.intercept.FilterInvocationSecurityMetadataSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;


import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class UrlFilterInvocationSecurityMetadataSource implements FilterInvocationSecurityMetadataSource {
    @Autowired
    private AntPathMatcher antPathMatcher;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;


    @Override
    public Collection<ConfigAttribute> getAttributes(Object object) throws IllegalArgumentException {
        String requestUrl = ((FilterInvocation) object).getRequestUrl();
        HttpServletRequest request = ((FilterInvocation) object).getRequest();
        String ipAddress = IPUtils.getIpAddress(request);

        log.info("请求 [" + requestUrl + "]");

        String[] split = JWTConfig.antMatchers.split(",");
        if(Arrays.stream(split).anyMatch(s->requestUrl.startsWith(s))){
            return null;
        }
        if(ipAddress.startsWith("127")||ipAddress.startsWith("localhost")){
            return null;
        }

        // 匹配 url | 查找角色
        Object obj = redisTemplate.opsForHash().get(RedisConstant.RESOURCE_ROLES_MAP, requestUrl);
        List<String> authorities = Convert.toList(String.class,obj);
        authorities = authorities.stream().map(i -> i = AuthConstant.AUTHORITY_PREFIX + i).collect(Collectors.toList());

        if (!authorities.isEmpty()) {

            String[] roleNames = authorities.toArray(new String[authorities.size()]);

            log.info("资源 [" + requestUrl + "] 需要角色 " + Arrays.toString(roleNames));

            return SecurityConfig.createList(roleNames);
        }

        log.info("请求 [" + requestUrl + "] 未配置权限");

        return SecurityConfig.createList("ROLE_LOGIN");
    }

    @Override
    public Collection<ConfigAttribute> getAllConfigAttributes() {
        return null;
    }

    @Override
    public boolean supports(Class<?> aClass) {
        return FilterInvocation.class.isAssignableFrom(aClass);
    }

    @Bean
    public AntPathMatcher antPathMatcher() {
        return new AntPathMatcher();
    }
}

