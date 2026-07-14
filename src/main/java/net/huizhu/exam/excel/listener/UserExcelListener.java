package net.huizhu.exam.excel.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.metadata.holder.ReadRowHolder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.enums.RoleEnum;
import net.huizhu.exam.common.enums.StatusEnum;
import net.huizhu.exam.common.enums.UserTypeEnum;
import net.huizhu.exam.common.excetion.ExcelException;
import net.huizhu.exam.common.util.NOUtil;
import net.huizhu.exam.core.dao.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.excel.entity.UserExcel;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@AllArgsConstructor
public class UserExcelListener extends AnalysisEventListener<UserExcel> {

    private SysUserDao sysUserDao;
    private SysUserExtDao sysUserExtDao;
    private SysUserRoleDao sysUserRoleDao;
    private BCryptPasswordEncoder bcryptPasswordEncoder;
    private SysInstitutionDao sysInstitutionDao;
    private String institutionId;
    private List<Long> userNoList;
    private SysGroupDao sysGroupDao;
    private SysUserGroupDao sysUserGroupDao;
    private Long groupId;




    //读取excel内容，一行一行进行读取
    @Override
    public void invoke(UserExcel userExcel, AnalysisContext context) {

        ReadRowHolder readRowHolder = context.readRowHolder();
        Integer rowIndexOne = readRowHolder.getRowIndex();
        int rowIndex = rowIndexOne + 1;


        if (userExcel != null) {
            // 判断参数
            String name = userExcel.getName();
            String idcard = userExcel.getIdcard();
            if (!StrUtil.isBlank(idcard)) {
                if (!StrUtil.isBlank(institutionId)) {
                    // 判断用户是否注册过
                    QueryWrapper<SysUser> sysUserQueryWrapper = new QueryWrapper<>();
                    sysUserQueryWrapper.eq("idcard",idcard);
                    SysUser user = sysUserDao.selectOne(sysUserQueryWrapper);
                    // 判断手机号是否被注册
                    QueryWrapper<SysUser> userQueryWrapperOne = new QueryWrapper<>();
                    userQueryWrapperOne.lambda().eq(SysUser::getMobile,userExcel.getMobile());
                    SysUser sysUserOne = sysUserDao.selectOne(userQueryWrapperOne);
                    if (sysUserOne == null) {
                        if (user == null) {
                            // 获取组织信息
                            QueryWrapper<SysInstitution> sysInstitutionQueryWrapper = new QueryWrapper<>();
                            sysInstitutionQueryWrapper.eq("code", institutionId);
                            SysInstitution sysInstitution =
                                    sysInstitutionDao.selectOne(sysInstitutionQueryWrapper);
                            if (sysInstitution != null) {
                                if (sysInstitution.getStatus().equals(0)) {
                                    if (sysInstitution.getService().equals(1)) {
                                        // 获取当前组织下的所有人数
                                        Map<String, Object> map = new HashMap<>();
                                        map.put("institution_id", institutionId);
                                        map.put("type", UserTypeEnum.STUDENT.getCode());
                                        List<SysUserExt> sysUserExts = sysUserExtDao.selectByMap(map);
                                        if (rowIndex + sysUserExts.size() - 2 <= sysInstitution.getMaxUser()) {
                                            Long userNo;
                                            while (true) {
                                                userNo = NOUtil.getUserNo();
                                                if (!userNoList.contains(userNo)) {
                                                    userNoList.add(userNo);
                                                    break;
                                                }
                                            }
                                            // 创建用户
                                            SysUser sysUser = new SysUser();
                                            sysUser.setUserNo("HZ" + userNo);
                                            sysUser.setIdcard(idcard);
                                            sysUser.setMobile(userExcel.getMobile().trim());
                                            sysUser.setPassword(bcryptPasswordEncoder.encode(userExcel.getPassword()));
                                            sysUser.setStatus(StatusEnum.ACTIVATE.getCode());
                                            sysUserDao.insert(sysUser);

                                            // 创建扩展信息
                                            SysUserExt sysUserExt = new SysUserExt();
                                            sysUserExt.setUserId(sysUser.getId());
                                            sysUserExt.setInstitutionId(institutionId);
                                            sysUserExt.setMobile(userExcel.getMobile().trim());
                                            sysUserExt.setInstitutionName(sysInstitution.getName());
                                            sysUserExt.setType(UserTypeEnum.STUDENT.getCode());
                                            if (!StrUtil.isBlank(name)) {
                                                sysUserExt.setName(name);
                                            }
                                            sysUserExt.setStatus(StatusEnum.ACTIVATE.getCode());
                                            sysUserExtDao.insert(sysUserExt);

                                            // 创建角色
                                            SysUserRole sysUserRole = new SysUserRole();
                                            sysUserRole.setUserId(sysUser.getId());
                                            sysUserRole.setRoleId(RoleEnum.USER.getCode());
                                            sysUserRoleDao.insert(sysUserRole);

                                            // 创建组关系
                                            if (groupId != 0) {
                                                // 获取组数据
                                                SysGroup sysGroup = sysGroupDao.selectById(groupId);
                                                if (sysGroup != null) {
                                                    // 创建组关系
                                                    SysUserGroup sysUserGroup = new SysUserGroup();
                                                    sysUserGroup.setUserId(sysUser.getId());
                                                    sysUserGroup.setGroupId(groupId);
                                                    sysUserGroup.setGroupName(sysGroup.getName());
                                                    sysUserGroupDao.insert(sysUserGroup);
                                                }
                                            }
                                        } else {
                                            throw new ExcelException("第" + rowIndex + "行导入失败，机构人数已满，请联系管理员");
                                        }
                                    } else {
                                        throw new ExcelException("第" + rowIndex + "行导入失败，机构未开通考试服务，请联系管理员");
                                    }
                                } else {
                                    throw new ExcelException("第" + rowIndex + "行导入失败，机构被冻结，请联系管理员");
                                }
                            } else {
                                throw new ExcelException("第" + rowIndex + "行导入失败，未找到机构信息，请检查机构Id填写是否正确");
                            }
                        }
                    }else {
                        throw new ExcelException("第"+rowIndex+"行导入失败，电话号码已经被注册，请更换对应行数的电话号码。");
                    }
                }else {
                    throw new ExcelException("第"+rowIndex+"行导入失败，原因机构Id属性异常");
                }
            }else {
                throw new ExcelException("第"+rowIndex+"行导入失败，原因身份证属性异常");
            }

        }else {
            throw new ExcelException("缺少excel数据");
        }

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {

    }
}
