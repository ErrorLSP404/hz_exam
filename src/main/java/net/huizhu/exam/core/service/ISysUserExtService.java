package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.controller.user.vo.UserVO;
import net.huizhu.exam.core.entity.SysUserExt;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface ISysUserExtService extends IService<SysUserExt> {

    public List<UserVO> getUserList(Map<String,Object> map);

}
