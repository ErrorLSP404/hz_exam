package net.huizhu.exam.core.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.core.dao.SysUserRoleDao;
import net.huizhu.exam.core.entity.SysUserRole;
import net.huizhu.exam.core.service.ISysUserRoleService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户与角色关系表 服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleDao, SysUserRole> implements ISysUserRoleService {

}
