package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.enums.RoleEnum;
import net.huizhu.exam.common.enums.UserTypeEnum;
import net.huizhu.exam.common.excetion.ExcelException;
import net.huizhu.exam.common.util.NOUtil;
import net.huizhu.exam.controller.user.dto.UserRequestDTO;
import net.huizhu.exam.controller.user.vo.UserVO;
import net.huizhu.exam.core.dao.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.IHzExamService;
import net.huizhu.exam.core.service.ISysUserService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-05
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserDao, SysUser> implements ISysUserService {

    @Autowired
    private SysUserDao sysUserDao;
    @Autowired
    private SysUserExtDao sysUserExtDao;
    @Autowired
    private SysUserRoleDao sysUserRoleDao;
    @Autowired
    private SysGroupDao sysGroupDao;
    @Autowired
    private SysUserGroupDao sysUserGroupDao;
    @Autowired
    private IHzExamService iHzExamService;

    public static BCryptPasswordEncoder bCryptPasswordEncoder;
    {
        bCryptPasswordEncoder  = new BCryptPasswordEncoder();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean addOrUpdateUser(Integer options, String password,Long id,String idcard,SysUserExt sysUserExt,Long groupId) {

        SysUser user = null;
        SysUserExt userExt= null;
        if (options.equals(1) && id != null) {
            user = sysUserDao.selectById(id);
            // 获取人员信息
            Map<String,Object> map = new HashMap<>();
            map.put("user_id",id);
            map.put("institution_id",sysUserExt.getInstitutionId());
            QueryWrapper<SysUserExt> sysUserExtQueryWrapper = new QueryWrapper<>();
            sysUserExtQueryWrapper.allEq(map);
            userExt = sysUserExtDao.selectOne(sysUserExtQueryWrapper);
        }else if (options.equals(0)){
            user = new SysUser();
            userExt = new SysUserExt();
        }else {
            return false;
        }
        user.setIdcard(idcard);
        user.setUserNo("HZ" + NOUtil.getUserNo());
        user.setMobile(sysUserExt.getMobile());
        if (StrUtil.isNotBlank(password)) {
            user.setPassword(bCryptPasswordEncoder.encode(password));
        }
        if (options.equals(0)) {
            if (StrUtil.isNotBlank(password)) {
                QueryWrapper<SysUser> sysUserQueryWrapper = new QueryWrapper<>();
                sysUserQueryWrapper.eq("idcard",idcard);
                SysUser sysUser = sysUserDao.selectOne(sysUserQueryWrapper);
                // 判断是否存在
                if (sysUser == null) {
                    sysUserDao.insert(user);
                    SysUserRole sysUserRole = new SysUserRole();
                    sysUserRole.setUserId(user.getId());
                    sysUserRole.setRoleId(RoleEnum.USER.getCode());
                    sysUserRoleDao.insert(sysUserRole);
                }else {
                    throw new ExcelException("身份证号已被注册，请更换身份证号");
                }
            }else {
                return false;
            }
        }else {
            sysUserDao.updateById(user);
        }
        userExt.setName(sysUserExt.getName());
        userExt.setMobile(sysUserExt.getMobile());
        if (options.equals(0)) {
            userExt.setType(UserTypeEnum.STUDENT.getCode());
            userExt.setUserId(user.getId());
            userExt.setInstitutionId(sysUserExt.getInstitutionId());
            userExt.setInstitutionName(sysUserExt.getInstitutionName());
            sysUserExtDao.insert(userExt);
        }else {
            sysUserExtDao.updateById(userExt);
        }
        if (groupId != null) {
            SysUserGroup sysUserGroup;
            // 获取组信息
            SysGroup sysGroup = sysGroupDao.selectById(groupId);
            if (sysGroup != null) {
                if (options.equals(0)) {
                    sysUserGroup = new SysUserGroup();
                    // 创建组关联
                    sysUserGroup.setGroupId(groupId);
                    sysUserGroup.setUserId(user.getId());
                    sysUserGroup.setGroupName(sysGroup.getName());
                    sysUserGroupDao.insert(sysUserGroup);
                }else {
                    QueryWrapper<SysUserGroup> sysUserGroupQueryWrapper = new QueryWrapper<>();
                    sysUserGroupQueryWrapper.eq("user_id",id);
                    sysUserGroup = sysUserGroupDao.selectOne(sysUserGroupQueryWrapper);
                    if (sysUserGroup != null) {
                            sysUserGroup.setGroupId(groupId);
                            sysUserGroup.setGroupName(sysGroup.getName());
                            iHzExamService.changeGruop(id, sysUserGroup.getGroupId(), groupId);
                            sysUserGroupDao.updateById(sysUserGroup);
                    }else {
                        sysUserGroup = new SysUserGroup();
                        sysUserGroup.setGroupId(groupId);
                        sysUserGroup.setUserId(user.getId());
                        sysUserGroup.setGroupName(sysGroup.getName());
                        sysUserGroupDao.insert(sysUserGroup);
                    }
                }
            }
        }
        return true;
    }
}
