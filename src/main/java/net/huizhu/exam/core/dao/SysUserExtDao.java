package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.huizhu.exam.controller.user.vo.UserVO;
import net.huizhu.exam.core.entity.SysUserExt;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface SysUserExtDao extends BaseMapper<SysUserExt> {

    public List<UserVO> getUserList(Map<String,Object> map);

}
