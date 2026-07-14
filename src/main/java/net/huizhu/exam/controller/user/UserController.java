package net.huizhu.exam.controller.user;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.enums.StatusEnum;
import net.huizhu.exam.common.enums.UserTypeEnum;
import net.huizhu.exam.controller.user.dto.UserRequestDTO;
import net.huizhu.exam.controller.user.dto.UserResponseDTO;
import net.huizhu.exam.controller.user.vo.UserExtVO;
import net.huizhu.exam.controller.user.vo.UserVO;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.*;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private ISysUserService iSysUserService;
    @Autowired
    private ISysUserExtService iSysUserExtService;
    @Autowired
    private ISysUserGroupService iSysUserGroupService;
    @Autowired
    private ISysRoleService iSysRoleService;
    @Autowired
    private ISysGroupService iSysGroupService;
    public static BCryptPasswordEncoder bCryptPasswordEncoder;
    {
        bCryptPasswordEncoder  = new BCryptPasswordEncoder();
    }

    /**
     * 添加用户
     * @return
     */
    @PostMapping("/addUser")
    public CommonResult<UserResponseDTO> addUser(@RequestBody UserRequestDTO userRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
            if (StrUtil.isBlank(userRequestDTO.getIdcard())) {
            return CommonResult.failed("身份证号不能为空");
        }
        if (StrUtil.isBlank(userRequestDTO.getName())) {
            return CommonResult.failed("用户姓名不能为空");
        }
        Integer options = userRequestDTO.getOptions();
        if (options == null) {
            return CommonResult.failed("操作类型不能为空");
        }
        String phone = userRequestDTO.getPhone();
        if (StrUtil.isBlank(phone)) {
            return CommonResult.failed("电话号码不能为空");
        }

        Long id = userRequestDTO.getId();
        if (id != null) {
            // 获取用户信息
            SysUser sysUser = iSysUserService.getById(id);
            if (sysUser != null) {
                if (!sysUser.getIdcard().equals(userRequestDTO.getIdcard())) {
                    // 判断用户是否注册
                    QueryWrapper<SysUser> userQueryWrapper = new QueryWrapper<>();
                    userQueryWrapper.eq("idcard", userRequestDTO.getIdcard());
                    SysUser sysUserOne = iSysUserService.getOne(userQueryWrapper);
                    if (sysUserOne != null) {
                        return CommonResult.failed("身份号已被注册，请更换身份证号。");
                    }
                }
                if (!sysUser.getMobile().equals(phone)) {
                    // 判断手机号是否被注册
                    QueryWrapper<SysUser> userQueryWrapperOne = new QueryWrapper<>();
                    userQueryWrapperOne.lambda().eq(SysUser::getMobile,phone);
                    SysUser sysUserOne = iSysUserService.getOne(userQueryWrapperOne);
                    if (sysUserOne != null) {
                        return CommonResult.failed("电话号码已被注册，请更换电话号码。");
                    }
                }
            }
        }else {
            // 判断用户是否注册
            QueryWrapper<SysUser> userQueryWrapper = new QueryWrapper<>();
            userQueryWrapper.eq("idcard", userRequestDTO.getIdcard());
            SysUser sysUser = iSysUserService.getOne(userQueryWrapper);
            if (sysUser != null) {
                return CommonResult.failed("身份号已被注册，请更换身份证号。");
            }
            // 判断手机号是否被注册
            QueryWrapper<SysUser> userQueryWrapperOne = new QueryWrapper<>();
            userQueryWrapperOne.lambda().eq(SysUser::getMobile,phone);
            SysUser sysUserOne = iSysUserService.getOne(userQueryWrapperOne);
            if (sysUserOne != null) {
                return CommonResult.failed("电话号码已被注册，请更换电话号码。");
            }
        }
        SysUserExt sysUserExt = new SysUserExt();
        sysUserExt.setName(userRequestDTO.getName());
        sysUserExt.setInstitutionId(userDetails.getInstitutionId());
        sysUserExt.setInstitutionName(userDetails.getInstitutionName());
        sysUserExt.setMobile(phone);
        Boolean aBoolean = iSysUserService.addOrUpdateUser(options, userRequestDTO.getPassword(), id, userRequestDTO.getIdcard(), sysUserExt,userRequestDTO.getGroupId());
        if (aBoolean) {
            return CommonResult.success();
        }else {
            return CommonResult.failed();
        }

    }

    /**
     * 用户修改数据回填
     */
    @PostMapping("/getUserInfoByUid")
    public CommonResult<UserResponseDTO> getUserInfoByUid(@RequestBody UserRequestDTO userRequestDTO) {
        Long userId = userRequestDTO.getId();
        SysUser sysUser = iSysUserService.getById(userId);
      
        QueryWrapper<SysUserExt> sysUserExtQueryWrapper = new QueryWrapper<>();
        sysUserExtQueryWrapper.eq("user_id",userId);
        SysUserExt sysUserExt = iSysUserExtService.getOne(sysUserExtQueryWrapper);

        QueryWrapper<SysUserGroup> sysGroupQueryWrapper = new QueryWrapper<>();
        sysGroupQueryWrapper.eq("user_id",userId);
        SysUserGroup sysUserGroup = iSysUserGroupService.getOne(sysGroupQueryWrapper);

        UserVO userVO = new UserVO();
        userVO.setUserName(sysUserExt.getName());
        if (sysUserGroup != null) {
            userVO.setGroupId(sysUserGroup.getId());
            userVO.setGroupName(sysUserGroup.getGroupName());
        }
        userVO.setIdcard(sysUser.getIdcard());
        userVO.setPassword("");
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setUserVO(userVO);
        return CommonResult.success(userResponseDTO);
    }

    /**
     * 获取用户列表
     */
    @PostMapping("/getUserList")
    public CommonResult<UserResponseDTO> getUserList(@RequestBody UserRequestDTO userRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();

        String institutionId = userDetails.getInstitutionId();
        int pageNo = userRequestDTO.getPageNo();
        int pageSize = userRequestDTO.getPageSize();
        String name = userRequestDTO.getName();
        String idcard = userRequestDTO.getIdcard();
        String groupName = userRequestDTO.getGroupName();

        Map<String,Object> map = new HashMap<>();
        map.put("institutionId", institutionId);
        map.put("type", UserTypeEnum.STUDENT.getCode());

        if (StrUtil.isNotBlank(idcard)) {
            map.put("idcard",idcard);
        }
        if (StrUtil.isNotBlank(name)) {
            map.put("name",name);
        }
        if (StrUtil.isNotBlank(groupName)) {
            map.put("groupName",groupName);
        }
        PageHelper.startPage(pageNo,pageSize);
        List<UserVO> userList = iSysUserExtService.getUserList(map);
        PageInfo<UserVO> pageInfo = new PageInfo<>(userList);
        List<UserVO> list = pageInfo.getList();
        list.forEach(userVO -> {
            switch (userVO.getStatus()) {
                case 0:
                    userVO.setStatusName(StatusEnum.FORBIDDEN.getDesc());
                    break;
                case 1:
                    userVO.setStatusName(StatusEnum.ACTIVATE.getDesc());
                    break;
            }
            if (StrUtil.isBlank(userVO.getGroupName())) {
                userVO.setGroupName("");
            }
        });
        long total = pageInfo.getTotal();
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setTotal(total);
        userResponseDTO.setUserVOList(list);
        return CommonResult.success(userResponseDTO);
    }

    /**
     * 冻结账号
     */
    @PostMapping("/frozenAccount")
    public CommonResult<Boolean> frozenAccount(@RequestBody UserRequestDTO userRequestDTO) {
        Integer status = userRequestDTO.getStatus();
        if (status == null) {
            return CommonResult.failed("状态不能为空");
        }

        Long id = userRequestDTO.getId();
        if (id == null) {
            return CommonResult.failed("账户Id不能为空");
        }
        SysUser sysUser = iSysUserService.getById(id);
        if (sysUser != null) {
            // 修改账号状态
            switch (status) {
                case 0:
                    sysUser.setStatus(StatusEnum.FORBIDDEN.getCode());
                    break;
                case 1:
                    sysUser.setStatus(StatusEnum.ACTIVATE.getCode());
                    break;
            }
            boolean b = iSysUserService.updateById(sysUser);
            if (b) {
                // 修改扩展表信息
                QueryWrapper<SysUserExt> userExtQueryWrapper = new QueryWrapper<>();
                userExtQueryWrapper.eq("user_id",id);
                SysUserExt sysUserExt = iSysUserExtService.getOne(userExtQueryWrapper);
                if (sysUserExt != null) {
                    switch (status) {
                        case 0:
                            sysUserExt.setStatus(StatusEnum.FORBIDDEN.getCode());
                            break;
                        case 1:
                            sysUserExt.setStatus(StatusEnum.ACTIVATE.getCode());
                            break;
                    }
                    boolean b1 = iSysUserExtService.updateById(sysUserExt);

                    if (b1) {
                        return CommonResult.success(true);
                    } else {
                        return CommonResult.failed("账号冻结失败");
                    }
                }else {
                    return CommonResult.failed("用户拓展信息获取失败");
                }
            }else {
                return CommonResult.failed("用户信息获取失败");
            }
        }else {
            return CommonResult.failed("账号不存在");
        }

    }

    /**
     * 获取用户信息
     * @param userRequestDTO
     * @return
     */
    @PostMapping("/getUserInfo")
    public  CommonResult<UserResponseDTO> getUserInfo(@RequestBody UserRequestDTO userRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();

        // 获取用户数据
        SysUser sysUser = iSysUserService.getById(userId);
        UserExtVO userExtVO = new UserExtVO();
        if (sysUser != null) {
            BeanUtil.copyProperties(sysUser,userExtVO);
        }
        // 获取扩展数据
        QueryWrapper<SysUserExt> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        SysUserExt sysUserExt = iSysUserExtService.getOne(queryWrapper);
        if (sysUserExt != null) {
            BeanUtil.copyProperties(sysUserExt,userExtVO);
        }
        // 获取角色数据
        List<SysRole> sysRoles = iSysRoleService.selectSysRoleByUserId(userId);
        List<String> collect = sysRoles.stream().map(SysRole::getRoleName).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(sysRoles)) {
            userExtVO.setRoles(collect);
        }
        // 获取组数据
        QueryWrapper<SysUserGroup> sysUserGroupQueryWrapper = new QueryWrapper<>();
        sysUserGroupQueryWrapper.lambda().eq(SysUserGroup::getUserId,userId);
        SysUserGroup sysUserGroup = iSysUserGroupService.getOne(sysUserGroupQueryWrapper);
        if (sysUserGroup != null) {
            SysGroup sysGroup = iSysGroupService.getById(sysUserGroup.getGroupId());
            if (sysGroup != null) {
                userExtVO.setGroupId(sysGroup.getId());
                userExtVO.setGroupName(sysGroup.getName());
            }
        }

        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setUserExtVO(userExtVO);
        return  CommonResult.success(userResponseDTO);
    }

    /**
     * 后台获取用户信息
     */
    @PostMapping("/getUserInfoOnList")
    public CommonResult<UserResponseDTO> getUserInfoOnList(@RequestBody UserRequestDTO userRequestDTO) {
        Long userId = userRequestDTO.getUserId();
        if (userId == null) {
            return CommonResult.failed("用户Id能为空");
        }
        // 获取用户数据
        SysUser sysUser = iSysUserService.getById(userId);
        UserExtVO userExtVO = new UserExtVO();
        if (sysUser != null) {
            BeanUtil.copyProperties(sysUser,userExtVO);
        }
        // 获取扩展数据
        QueryWrapper<SysUserExt> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        SysUserExt sysUserExt = iSysUserExtService.getOne(queryWrapper);
        if (sysUserExt != null) {
            BeanUtil.copyProperties(sysUserExt,userExtVO);
            if (sysUser != null) {
                userExtVO.setId(sysUser.getId());
            }
        }
        // 获取角色数据
        List<SysRole> sysRoles = iSysRoleService.selectSysRoleByUserId(userId);
        List<String> collect = sysRoles.stream().map(SysRole::getRoleName).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(sysRoles)) {
            userExtVO.setRoles(collect);
        }
        // 获取分组信息
        QueryWrapper<SysUserGroup> sysUserGroupQueryWrapper = new QueryWrapper<>();
        sysUserGroupQueryWrapper.lambda().eq(SysUserGroup::getUserId,userId);
        SysUserGroup sysUserGroup = iSysUserGroupService.getOne(sysUserGroupQueryWrapper);
        if (sysUserGroup != null) {
            userExtVO.setGroupId(sysUserGroup.getGroupId());
            userExtVO.setGroupName(sysUserGroup.getGroupName());
        }

        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setUserExtVO(userExtVO);
        return  CommonResult.success(userResponseDTO);
    }


    /**
     * 修改密码
     */
    @PostMapping("/updatePassword")
    public CommonResult<UserResponseDTO> updatePassword(@RequestBody UserRequestDTO userRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        String password = userRequestDTO.getPassword();
        //获取用户信息
        SysUser sysUser = iSysUserService.getById(userId);
         if (sysUser != null) {
            if (StrUtil.isNotBlank(password)) {
                sysUser.setPassword(bCryptPasswordEncoder.encode(password));
                iSysUserService.updateById(sysUser);
            }
         }
        return CommonResult.success();
    }

}
