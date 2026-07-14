package net.huizhu.exam.core.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.core.dao.SysRoleDao;
import net.huizhu.exam.core.entity.SysRole;
import net.huizhu.exam.core.service.ISysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 角色表 服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleDao, SysRole> implements ISysRoleService {

    @Autowired
    private SysRoleDao sysRoleDao;

    @Override
    public List<SysRole> selectSysRoleByUserId(Long userid) {
        return sysRoleDao.selectSysRoleByUserId(userid);
    }
}
