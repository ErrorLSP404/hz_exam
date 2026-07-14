package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.user.dto.UserRequestDTO;
import net.huizhu.exam.controller.user.vo.UserVO;
import net.huizhu.exam.core.entity.SysGroup;
import net.huizhu.exam.core.entity.SysUser;
import net.huizhu.exam.core.entity.SysUserExt;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-05
 */
public interface ISysUserService extends IService<SysUser> {

    public Boolean addOrUpdateUser(Integer options,String password,Long id,String idcard,SysUserExt sysUserExt,Long groupId);
}
