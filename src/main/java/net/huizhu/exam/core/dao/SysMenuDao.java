package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.huizhu.exam.controller.menu.vo.MenuVO;
import net.huizhu.exam.core.entity.SysMenu;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 权限表 Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface SysMenuDao extends BaseMapper<SysMenu> {

    /**
     * 获取所有菜单
     * @param map
     * @return
     */
    public List<MenuVO> getAllMenuList(Map<String,Object> map);

    /**
     * 获取用户对应菜单列表
     * @param userId
     * @return
     */
    public List<MenuVO> getMenuByRoleId(Long userId);

    /**
     * 获取对应菜单及子菜单
     * @param map
     * @return
     */
    public List<MenuVO> getMenuByIdAndPid(Map<String,Object> map);

}
