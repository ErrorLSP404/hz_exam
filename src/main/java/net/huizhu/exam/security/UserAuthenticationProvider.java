package net.huizhu.exam.security;


import cn.hutool.core.collection.CollUtil;
import net.huizhu.exam.common.enums.InstitutionServiceEnum;
import net.huizhu.exam.common.enums.InstitutionStatusEnum;
import net.huizhu.exam.core.entity.SysInstitution;
import net.huizhu.exam.core.entity.SysRole;
import net.huizhu.exam.core.service.ISysInstitutionService;
import net.huizhu.exam.core.service.ISysRoleService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import net.huizhu.exam.security.exception.InstitutionException;
import net.huizhu.exam.security.service.SelfUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 自定义登录验证
 * @Author Sans
 * @CreateTime 2019/10/1 19:11
 */
@Component
public class UserAuthenticationProvider implements AuthenticationProvider {

    @Autowired
    private SelfUserDetailsService selfUserDetailsService;
    @Autowired
    private ISysRoleService sysRoleService;
    @Autowired
    private ISysInstitutionService sysInstitutionService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        // 获取request对象
        ServletRequestAttributes requestAttributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String source = requestAttributes.getRequest().getParameter("source");
        // 获取表单输入中返回的用户名
        String userName = (String) authentication.getPrincipal();
        // 获取表单中输入的密码
        String password = (String) authentication.getCredentials();
        // 查询用户是否存在
        SelfUserEntity userInfo = selfUserDetailsService.loadUserByUsername(userName);
        if (userInfo == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        // 我们还要判断密码是否正确，这里我们的密码使用BCryptPasswordEncoder进行加密的
        if (!new BCryptPasswordEncoder().matches(password, userInfo.getPassword())) {
            throw new BadCredentialsException("密码不正确");
        }
        // 还可以加一些其他信息的判断，比如用户账号已停用等判断
        if (userInfo.getStatus().equals("PROHIBIT")){
            throw new LockedException("该用户已被冻结");
        }
        //判断机构权限
        Long userId = userInfo.getUserId();
        SysInstitution institution = sysInstitutionService.getInstitutionByuser(userId);
        Integer service = institution.getService();
        if(service == InstitutionServiceEnum.NOSERVICE.getCode() || service == null  ){
            throw new InstitutionException("504",institution);
        }
        if(institution == null){
            throw new InstitutionException("501");
        }
        LocalDateTime endTime = institution.getEndTime();
        LocalDateTime now = LocalDateTime.now();
        if(now.isAfter(endTime)){
            throw new InstitutionException("502");
        }
        Integer status = institution.getStatus();
        if(status != InstitutionStatusEnum.NORMAL.getCode()){
            throw new InstitutionException("503");
        }
        // 角色集合
        Set<GrantedAuthority> authorities = new HashSet<>();
        // 查询用户角色
        List<SysRole> sysRoles = sysRoleService.selectSysRoleByUserId(userInfo.getUserId());
        if(CollUtil.isNotEmpty(sysRoles)){
            if(source.equals("0")){
                //管理平台
                boolean admin = sysRoles.stream().filter(x -> x.getRoleName().equals("admin")).findAny().isPresent();
                boolean organizer = sysRoles.stream().filter(x -> x.getRoleName().equals("organizer")).findAny().isPresent();
                if(!admin && !organizer){
                    throw new InstitutionException("506");
                }
            }
            if(source.equals("1")){
                //考试平台
                boolean user = sysRoles.stream().filter(x -> x.getRoleName().equals("user")).findAny().isPresent();
                if(!user){
                    throw new InstitutionException("506");
                }
            }
            for (SysRole sysRole: sysRoles){
                authorities.add(new SimpleGrantedAuthority("ROLE_" + sysRole.getRoleName()));
            }
        }

        userInfo.setAuthorities(authorities);
        // 进行登录
        return new UsernamePasswordAuthenticationToken(userInfo, password, authorities);
    }
    @Override
    public boolean supports(Class<?> authentication) {
        return true;
    }
}