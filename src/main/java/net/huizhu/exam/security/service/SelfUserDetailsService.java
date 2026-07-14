package net.huizhu.exam.security.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import net.huizhu.exam.core.entity.SysUser;
import net.huizhu.exam.core.entity.SysUserExt;
import net.huizhu.exam.core.service.ISysUserExtService;
import net.huizhu.exam.core.service.ISysUserService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * SpringSecurity用户的业务实现
 * @Author Sans
 * @CreateTime 2019/10/1 17:21
 */
@Component
public class SelfUserDetailsService implements UserDetailsService {

    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysUserExtService sysUserExtService;

    /**
     * 查询用户信息
     * @Author Sans
     * @CreateTime 2019/9/13 17:23
     * @Param  username  用户名
     * @Return UserDetails SpringSecurity用户信息
     */
    @Override
    public SelfUserEntity loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户信息
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper();
        queryWrapper.lambda().eq(SysUser::getIdcard,username);
        SysUser sysUser = sysUserService.getOne(queryWrapper);
        if (sysUser!=null){
            QueryWrapper<SysUserExt> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.lambda().eq(SysUserExt::getUserId,sysUser.getId());
            SysUserExt sysUserExt = sysUserExtService.getOne(queryWrapper1);
            // 组装参数
            SelfUserEntity selfUserEntity = new SelfUserEntity();
            selfUserEntity.setUserId(sysUser.getId());
            selfUserEntity.setUsername(sysUser.getMobile());
            selfUserEntity.setPassword(sysUser.getPassword());
            selfUserEntity.setIdCard(sysUser.getIdcard());
            Integer status = sysUser.getStatus();
            selfUserEntity.setStatus(status == 1?"NORMAL":"PROHIBIT");
            selfUserEntity.setInstitutionId(sysUserExt.getInstitutionId());
            selfUserEntity.setInstitutionName(sysUserExt.getInstitutionName());
            return selfUserEntity;
        }
        return null;
    }
}