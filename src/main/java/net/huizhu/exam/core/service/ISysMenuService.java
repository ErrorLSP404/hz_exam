package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.menu.dto.MenuRequestDTO;
import net.huizhu.exam.controller.menu.dto.MenuResponseDTO;
import net.huizhu.exam.controller.menu.vo.MenuRoleVo;
import net.huizhu.exam.core.entity.SysMenu;

import java.util.List;

/**
 * <p>
 * 权限表 服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface ISysMenuService extends IService<SysMenu> {

    /**
     * 获取菜单列表
     */
    public CommonResult<MenuResponseDTO> getAllMenuList(MenuRequestDTO menuRequestDTO);

    /**
     * 根据角色获取菜单列表
     */
    public CommonResult<MenuResponseDTO> getMenuByRoleId(MenuRequestDTO sysMenuRequestDTO);

    /**
     * 初始化权限
     */
    public CommonResult<Boolean> initializeMenu();

    /**
     * 添加/编辑菜单
     */
    public CommonResult<Boolean> addMenu(MenuRequestDTO menuRequestDTO);

    /**
     * 删除菜单
     */
    public CommonResult<Boolean> deleteMenuById(MenuRequestDTO menuRequestDTO);

    /**
     * 获取菜单回填信息
     */
    public CommonResult<MenuResponseDTO> getMenuVoByMId(MenuRequestDTO sysMenuRequestDTO);
}
