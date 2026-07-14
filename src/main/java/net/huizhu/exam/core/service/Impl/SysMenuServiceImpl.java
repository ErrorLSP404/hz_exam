package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.enums.StatusEnum;
import net.huizhu.exam.common.util.tree.TreeUtils;
import net.huizhu.exam.controller.menu.dto.MenuRequestDTO;
import net.huizhu.exam.controller.menu.dto.MenuResponseDTO;
import net.huizhu.exam.controller.menu.vo.MenuRoleVo;
import net.huizhu.exam.controller.menu.vo.MenuVO;
import net.huizhu.exam.core.dao.SysMenuDao;
import net.huizhu.exam.core.dao.SysMenuRoleDao;
import net.huizhu.exam.core.dao.SysRoleDao;
import net.huizhu.exam.core.dao.SysUserRoleDao;
import net.huizhu.exam.core.entity.SysMenu;
import net.huizhu.exam.core.entity.SysMenuRole;
import net.huizhu.exam.core.entity.SysRole;
import net.huizhu.exam.core.service.ISysMenuService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 权限表 服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuDao, SysMenu> implements ISysMenuService {

    @Autowired
    private SysMenuDao sysMenuDao;
    @Autowired
    private SysRoleDao sysRoleDao;
    @Autowired
    private SysMenuRoleDao sysMenuRoleDao;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Override
    public CommonResult<MenuResponseDTO> getAllMenuList(MenuRequestDTO menuRequestDTO) {
        // 获取菜单名称
        String menuName = menuRequestDTO.getMenuName();

        Map<String,Object> searchMap = new HashMap<>();
        List<MenuVO> collect = new ArrayList<>();
        MenuResponseDTO menuResponseDTO = new MenuResponseDTO();
        if (StrUtil.hasBlank(menuName)) {
            // 获取所有菜单列表
            List<MenuVO> allMenuList = sysMenuDao.getAllMenuList(searchMap);
            // 转树形结构
            List<MenuVO> menuVos = TreeUtils.listToTree(0L, allMenuList);
            // 排序
            collect  = menuVos.stream().sorted(Comparator.comparing(MenuVO::getSort)).collect(Collectors.toList());
            menuResponseDTO.setMenuVOList(collect);
        }else {
            // 获取搜索的菜单列表及子列表
            QueryWrapper<SysMenu> sysMenuQueryWrapper = new QueryWrapper<>();
            sysMenuQueryWrapper.eq("menu_name",menuName);
            List<SysMenu> sysMenus = sysMenuDao.selectList(sysMenuQueryWrapper);
            if (sysMenus.size() > 1) {
                return CommonResult.failed("出现重复菜单选项，请检查数据库");
            }
            if (CollUtil.isNotEmpty(sysMenus)) {
                SysMenu sysMenu = sysMenus.get(0);
                searchMap.put("id",sysMenu.getId());
                searchMap.put("pid",sysMenu.getId());
                List<MenuVO> menuVOList = sysMenuDao.getMenuByIdAndPid(searchMap);
                // 转树形结构
                List<MenuVO> menuVos = TreeUtils.listToTree(sysMenu.getParentId(), menuVOList);
                collect  = menuVos.stream().sorted(Comparator.comparing(MenuVO::getSort)).collect(Collectors.toList());
                menuResponseDTO.setMenuVOList(menuVos);
            }
        }

        return CommonResult.success(menuResponseDTO);
    }

    @Override
    public CommonResult<MenuResponseDTO> getMenuByRoleId(MenuRequestDTO sysMenuRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        if (userId == null) {
            return CommonResult.failed("用户Id不能为空");
        }
        List<MenuVO> menuByRoleId = sysMenuDao.getMenuByRoleId(userId);
        List<MenuVO> collect = new ArrayList<>();
        MenuResponseDTO menuResponseDTO = new MenuResponseDTO();
        if (CollUtil.isNotEmpty(menuByRoleId)) {
            // 转树形结构
            List<MenuVO> menuVos = TreeUtils.listToTree(0L, menuByRoleId);
            // 排序
            collect  = menuVos.stream().sorted(Comparator.comparing(MenuVO::getSort)).collect(Collectors.toList());
        }
        menuResponseDTO.setMenuVOList(collect);
        return CommonResult.success(menuResponseDTO);
    }


    @Override
    public CommonResult<Boolean> initializeMenu() {
        Map<String, List<String>> resourceRolesMap = new TreeMap<>();
        List<SysMenu> sysMenus = sysMenuDao.selectList(null);
        if (CollUtil.isNotEmpty(sysMenus)) {
            sysMenus.forEach(sysMenu -> {
                String apiUrl = sysMenu.getApiUrl();
                if (!apiUrl.equals("#") && !StrUtil.hasBlank(apiUrl)) {
                    Long menuId = sysMenu.getId();
                    List<SysRole> sysRoles = sysRoleDao.selectByMenu(menuId);
                    if (CollUtil.isNotEmpty(sysRoles)) {
                        List<String> roles = new ArrayList<>();
                        for (SysRole role : sysRoles) {
                            roles.add(role.getRoleName());
                        }
                        resourceRolesMap.put(apiUrl, roles);
                    }
                }
            });
        }
        redisTemplate.opsForHash().putAll(RedisConstant.RESOURCE_ROLES_MAP, resourceRolesMap);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> addMenu(MenuRequestDTO menuRequestDTO) {
        Integer option = menuRequestDTO.getOption();  // 0 添加  1 修改
        if (option == null) {
            return CommonResult.failed("操作类型不能为空");
        }
        Integer menuType = menuRequestDTO.getMenuType();

        String menuName = menuRequestDTO.getMenuName();


        int sort = menuRequestDTO.getSort() == null ? 1 : menuRequestDTO.getSort();

        long id= 1000L;
        LocalDateTime now = LocalDateTime.now();

        SysMenu sysMenu = new SysMenu();

        if (option.equals(1)) {
            // 修改操作
            Long menuId = menuRequestDTO.getMenuId();
            if (menuId == null) {
                return CommonResult.failed("菜单Id不能为空");
            }
            sysMenu = sysMenuDao.selectById(menuId);

            if (sysMenu !=null) {
                if (!StrUtil.hasBlank(menuRequestDTO.getApiUrl())) {
                    // 查询数据比对
                    if (!sysMenu.getApiUrl().equals(menuRequestDTO.getApiUrl())) {
                        if (redisTemplate.opsForHash().hasKey(RedisConstant.RESOURCE_ROLES_MAP, sysMenu.getApiUrl())) {
                            // 删除redis中的键值对
                            redisTemplate.opsForHash().delete(RedisConstant.RESOURCE_ROLES_MAP, sysMenu.getApiUrl());
                        }
                    }
                }
            }else {
                return CommonResult.failed("菜单数据不存在");
            }
        }else {
            if (menuType == null) {
                return CommonResult.failed("菜单类型不能为空");
            }
            if (StrUtil.hasBlank(menuName)) {
                return CommonResult.failed("菜单名称不能为空");
            }
        }
        if (menuType != null) {
            sysMenu.setMenuType(menuType);
        }
        if (!StrUtil.hasBlank(menuName)) {
            sysMenu.setMenuName(menuName);
        }
        sysMenu.setSort(sort);
        if (menuRequestDTO.getStatus() != null) {
            sysMenu.setStatusId(menuRequestDTO.getStatus());
        }else {
            sysMenu.setStatusId(StatusEnum.ACTIVATE.getCode());
        }
        if (menuRequestDTO.getParentId() == null || menuRequestDTO.getParentId().equals(0L)) {
            if (option.equals(0)) {
                for (; ; ) {
                    SysMenu sysMenu1 = sysMenuDao.selectById(id);
                    if (sysMenu1 != null) {
                        id += 1000L;
                    }else {
                        break;
                    }

                }
                sysMenu.setId(id);
            }
            sysMenu.setParentId(0L);
        }else {
            if (option.equals(0)) {
                long menuId = menuRequestDTO.getParentId() + 1L;
                for (; ; ) {
                    SysMenu sysMenu1 = sysMenuDao.selectById(menuId);
                    if (sysMenu1 != null) {
                        menuId += 1L;
                    } else {
                        break;
                    }
                }
                sysMenu.setId(menuId);
            }

            sysMenu.setParentId(menuRequestDTO.getParentId());
        }
        if (!StrUtil.hasBlank(menuRequestDTO.getMenuUrl())) {
            sysMenu.setMenuUrl(menuRequestDTO.getMenuUrl());
        }else {
            sysMenu.setMenuUrl("");
        }
        if (!StrUtil.hasBlank(menuRequestDTO.getApiUrl())) {
            sysMenu.setApiUrl(menuRequestDTO.getApiUrl());
        }else {
            sysMenu.setApiUrl("#");
        }
        switch (option) {
            case 0:
                sysMenu.setGmtCreate(now);  // 修改不需要动时间
                sysMenu.setGmtModified(now);
                sysMenuDao.insert(sysMenu);
                break;
            case 1:
                sysMenu.setGmtModified(now);
                sysMenuDao.updateById(sysMenu);
                break;
            default:
                CommonResult.failed("操作异常");
        }
        // 获取角色id
        List<Long> roleIds = menuRequestDTO.getRoleIds();

        // 判断是否要更改角色表
        if (CollUtil.isNotEmpty(roleIds)) {
            if (option.equals(1)) {
                // 删除权限
                QueryWrapper<SysMenuRole> sysMenuRoleQueryWrapper = new QueryWrapper<>();
                sysMenuRoleQueryWrapper.eq("menu_id", sysMenu.getId());
                sysMenuRoleDao.delete(sysMenuRoleQueryWrapper);
            }

            for (Long roleId : roleIds) {
                SysMenuRole sysMenuRole = new SysMenuRole();
                sysMenuRole.setSort(1);
                sysMenuRole.setGmtCreate(now);
                sysMenuRole.setGmtModified(now);
                sysMenuRole.setStatusId(StatusEnum.ACTIVATE.getCode());
                sysMenuRole.setMenuId(sysMenu.getId());
                sysMenuRole.setRoleId(roleId);
                sysMenuRoleDao.insert(sysMenuRole);
            }
        }
        // 初始化权限
        initializeMenu();
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> deleteMenuById(MenuRequestDTO menuRequestDTO) {
        // 获取菜单ID
        Long menuId = menuRequestDTO.getMenuId();
        if (menuId == null) {
            return CommonResult.failed("菜单Id不能为空");
        }

        SysMenu sysMenu = sysMenuDao.selectById(menuId);
        if (sysMenu != null) {
            // 递归删除
            deleteMenus(sysMenu.getId());
        }


        initializeMenu();
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<MenuResponseDTO> getMenuVoByMId(MenuRequestDTO sysMenuRequestDTO) {
        Long menuId = sysMenuRequestDTO.getMenuId();
        if (menuId == null) {
            return CommonResult.failed("菜单Id不能为空");
        }
        // 获取菜单信息
        SysMenu sysMenu = sysMenuDao.selectById(menuId);
        if (sysMenu != null) {
            MenuRoleVo menuRoleVo = new MenuRoleVo();
            menuRoleVo.setMenuId(sysMenu.getId());
            menuRoleVo.setMenuName(sysMenu.getMenuName());
            menuRoleVo.setMenuType(sysMenu.getMenuType());
            menuRoleVo.setParentId(sysMenu.getParentId());
            if (!StrUtil.hasBlank(sysMenu.getMenuUrl())) {
                menuRoleVo.setMenuUrl(sysMenu.getMenuUrl());
            }
            if (!StrUtil.hasBlank(sysMenu.getApiUrl()) && !sysMenu.getApiUrl().equals("#")) {
                menuRoleVo.setApiUrl(sysMenu.getApiUrl());
            }
            menuRoleVo.setGmtCreate(sysMenu.getGmtCreate());
            menuRoleVo.setGmtModified(sysMenu.getGmtModified());
            menuRoleVo.setSort(sysMenu.getSort());
            if (!StrUtil.hasBlank(sysMenu.getRemark())) {
                menuRoleVo.setRemark(sysMenu.getRemark());
            }

            // 角色绑定
            QueryWrapper<SysMenuRole> sysMenuRoleQueryWrapper = new QueryWrapper<>();
            sysMenuRoleQueryWrapper.eq("menu_id",menuId);
            List<SysMenuRole> sysMenuRoles = sysMenuRoleDao.selectList(sysMenuRoleQueryWrapper);
            List<Long> roleIds = sysMenuRoles.stream().map(SysMenuRole::getRoleId).collect(Collectors.toList());
            // 获取角色信息
            if (CollUtil.isNotEmpty(roleIds)) {
                List<SysRole> sysRoles = sysRoleDao.selectBatchIds(roleIds);
                if (CollUtil.isNotEmpty(sysRoles)) {
                    menuRoleVo.setRoleIds(sysRoles);
                }else {
                    menuRoleVo.setRoleIds(new ArrayList<>());
                }
            }else {
                menuRoleVo.setRoleIds(new ArrayList<>());
            }
            MenuResponseDTO menuResponseDTO = new MenuResponseDTO();
            menuResponseDTO.setMenuRoleVo(menuRoleVo);
            return CommonResult.success(menuResponseDTO);
        }else  {
            return CommonResult.failed("查询失败，未找到菜单信息");
        }
    }

    private void deleteMenus(Long id) {

        // 获取所有子集合
        QueryWrapper<SysMenu> sysMenuQueryWrapper = new QueryWrapper<>();
        sysMenuQueryWrapper.eq("parent_id",id).or().eq("id",id);
        List<SysMenu> sysMenus = sysMenuDao.selectList(sysMenuQueryWrapper);

        // 删除角色权限
        QueryWrapper<SysMenuRole> sysMenuRoleQueryWrapper = new QueryWrapper<>();
        sysMenuRoleQueryWrapper.eq("menu_id",id);
        sysMenuRoleDao.delete(sysMenuRoleQueryWrapper);

        if (CollUtil.isEmpty(sysMenus)) {
            return;
        }else {
            sysMenuDao.delete(sysMenuQueryWrapper);
        }
        sysMenus.forEach(sysMenu -> {
            deleteMenus(sysMenu.getId());
        });

    }


    @PostConstruct
    public void initData() {
        // 初始化权限
        initializeMenu();
    }
}
