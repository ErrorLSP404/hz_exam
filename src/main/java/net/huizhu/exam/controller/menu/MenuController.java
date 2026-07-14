package net.huizhu.exam.controller.menu;

import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.menu.dto.MenuRequestDTO;
import net.huizhu.exam.controller.menu.dto.MenuResponseDTO;
import net.huizhu.exam.controller.menu.vo.MenuRoleVo;
import net.huizhu.exam.core.service.ISysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/menuService")
public class MenuController {


    @Autowired
    private ISysMenuService iSysMenuService;

    /**
     * 获取所有菜单列表
     */
    @PostMapping("/getAllMenuList")
    public CommonResult<MenuResponseDTO> getAllMenuList(@RequestBody MenuRequestDTO sysMenuRequestDTO) {
        return iSysMenuService.getAllMenuList(sysMenuRequestDTO);
    }

    /**
     * 根据角色获取菜单
     */
    @PostMapping("/getMenuByRoleId")
    public CommonResult<MenuResponseDTO> getMenuByRoleId(@RequestBody MenuRequestDTO sysMenuRequestDTO) {
        return  iSysMenuService.getMenuByRoleId(sysMenuRequestDTO);
    }

    /**
     * 初始化菜单
     * @return
     */
    @PostMapping("/initializeMenu")
    public CommonResult<Boolean> initializeMenu() {
        return iSysMenuService.initializeMenu();
    }

    /**
     * 添加/编辑菜单
     */
    @PostMapping("/addMenu")
    public CommonResult<Boolean> addMenu(@RequestBody MenuRequestDTO menuRequestDTO) {
        return iSysMenuService.addMenu(menuRequestDTO);
    }

    /**
     * 删除菜单
     */
    @PostMapping("/removeMenu")
    public CommonResult<Boolean> removeMenu(@RequestBody MenuRequestDTO menuRequestDTO) {
        return iSysMenuService.deleteMenuById(menuRequestDTO);
    }

    /**
     * 获取菜单回填信息
     */
    @PostMapping("/getMenuVoByMId")
    public CommonResult<MenuResponseDTO> getMenuVoByMId(@RequestBody MenuRequestDTO sysMenuRequestDTO) {
        return iSysMenuService.getMenuVoByMId(sysMenuRequestDTO);
    }

}
