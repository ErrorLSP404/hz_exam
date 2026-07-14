package net.huizhu.exam.core.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.controller.user.vo.UserVO;
import net.huizhu.exam.core.dao.SysUserExtDao;
import net.huizhu.exam.core.entity.SysUserExt;
import net.huizhu.exam.core.service.ISysUserExtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class SysUserExtServiceImpl extends ServiceImpl<SysUserExtDao, SysUserExt> implements ISysUserExtService {

    @Autowired
    private SysUserExtDao sysUserExtDao;

    @Override
    public List<UserVO> getUserList(Map<String, Object> map) {
        return sysUserExtDao.getUserList(map);
    }
}
