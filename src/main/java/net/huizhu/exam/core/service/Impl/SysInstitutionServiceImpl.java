package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.enums.*;
import net.huizhu.exam.common.util.NOUtil;
import net.huizhu.exam.controller.register.dto.RegisterRequestDTO;
import net.huizhu.exam.controller.register.dto.RegisterResponseDTO;
import net.huizhu.exam.core.dao.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.ISysInstitutionService;
import net.huizhu.exam.excel.entity.UserExcel;
import net.huizhu.exam.excel.listener.UserExcelListener;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class SysInstitutionServiceImpl extends ServiceImpl<SysInstitutionDao, SysInstitution> implements ISysInstitutionService {

    public static BCryptPasswordEncoder bCryptPasswordEncoder;
    {
        bCryptPasswordEncoder  = new BCryptPasswordEncoder();
    }
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private SysUserDao sysUserDao;
    @Autowired
    private SysUserExtDao sysUserExtDao;
    @Autowired
    private SysInstitutionDao sysInstitutionDao;
    @Autowired
    private SysGroupDao sysGroupDao;
    @Autowired
    private SysUserRoleDao sysUserRoleDao;
    @Autowired
    private SysUserGroupDao sysUserGroupDao;
    @Autowired
    private SysRoleDao sysRoleDao;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommonResult<RegisterResponseDTO> registerOrganization(RegisterRequestDTO registerRequestDTO) {

        String organizationName = registerRequestDTO.getInstitutionName();
        if (StrUtil.isBlank(organizationName)) {
            return CommonResult.failed("组织名称不能为空");
        }
        String phone = registerRequestDTO.getPhone();
        if (StrUtil.isBlank(phone)) {
            return CommonResult.failed("手机号不能为空");
        }

        // 获取身份证号
        String idcard = registerRequestDTO.getIdcard();
        if (StrUtil.isBlank(idcard)) {
            return CommonResult.failed("身份证号不能为空");
        }

        String verificationCode = registerRequestDTO.getVerificationCode();
        if (StrUtil.isBlank(verificationCode)) {
            return CommonResult.failed("短信验证码不能为空");
        }

        String password = registerRequestDTO.getPassword();
        if (StrUtil.isBlank(password)) {
            return CommonResult.failed("密码不能为空");
        }

        // 判断用户是否注册
        QueryWrapper<SysUser> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("idcard", idcard);
        SysUser sysUser = sysUserDao.selectOne(userQueryWrapper);
        if (sysUser != null) {
            return CommonResult.failed("身份号已被注册，请更换身份证号。");
        }

        // 判断手机号是否被注册
        QueryWrapper<SysUser> userQueryWrapperOne = new QueryWrapper<>();
        userQueryWrapperOne.lambda().eq(SysUser::getMobile,phone);
        SysUser sysUserOne = sysUserDao.selectOne(userQueryWrapperOne);
        if (sysUserOne != null) {
            return CommonResult.failed("手机号已被注册，请更换手机号。");
        }

        // 判断组织名称是否被使用
        QueryWrapper<SysInstitution> institutionQueryWrapper = new QueryWrapper<>();
        institutionQueryWrapper.eq("name",organizationName);
        SysInstitution sysInstitutionOne = sysInstitutionDao.selectOne(institutionQueryWrapper);
        if (sysInstitutionOne == null) {
            String code = (String) redisTemplate.opsForValue().get(RedisConstant.getVERIFY(phone));
            if (!StrUtil.isBlank(code)) {
                // 判断验证码是否正确
                if (code.equals(verificationCode)) {
                    // 注册用户信息
                    SysUser user = new SysUser();
                    Long userNo = NOUtil.getUserNo();
                    user.setUserNo("HZ" + userNo);
                    user.setPassword(bCryptPasswordEncoder.encode(password));
                    user.setStatus(StatusEnum.ACTIVATE.getCode());
                    user.setMobile(phone);
                    user.setIdcard(idcard);
                    if (sysUserDao.insert(user) <= 0) {
                        return CommonResult.failed("用户注册失败，请重新注册");
                    }
                    // 注册组织信息
                    SysInstitution sysInstitution = new SysInstitution();
                    String organizationCode = "HZ" + NOUtil.getInstitutionCode();
                    sysInstitution.setCode(organizationCode);
                    sysInstitution.setName(organizationName);
                    LocalDateTime now = LocalDateTime.now();
                    sysInstitution.setCreateTime(now);
                    sysInstitution.setEndTime(now);
                    sysInstitution.setType(InstitutionEnum.OTHER.getCode());
                    sysInstitution.setService(0);
                    sysInstitutionDao.insert(sysInstitution);
                    // 注册扩展信息
                    SysUserExt sysUserExt = new SysUserExt();
                    sysUserExt.setMobile(phone);
                    sysUserExt.setNickname(organizationName);
                    sysUserExt.setName(organizationName);
                    sysUserExt.setType(UserTypeEnum.CREATOR.getCode());
                    sysUserExt.setUserId(user.getId());
                    sysUserExt.setStatus(StatusEnum.ACTIVATE.getCode());
                    sysUserExt.setInstitutionId(organizationCode);
                    sysUserExt.setInstitutionName(organizationName);
                    if (sysUserExtDao.insert(sysUserExt) <= 0) {
                        return CommonResult.failed("用户扩展信息注册失败，请重新注册");
                    }
                    // 生成角色权限
                    SysUserRole sysUserRole = new SysUserRole();
                    sysUserRole.setUserId(user.getId());
                    sysUserRole.setRoleId(RoleEnum.ORGANIZER.getCode());
                    sysUserRoleDao.insert(sysUserRole);

                    RegisterResponseDTO registerResponseDTO = new RegisterResponseDTO();
                    registerResponseDTO.setOrganizationCode(organizationCode);
                    return CommonResult.success(registerResponseDTO);
                } else {
                    return CommonResult.failed("验证不正确");
                }
            } else {
                return CommonResult.failed("验证码已过期，请重新获取验证码");
            }
        }else {
            return CommonResult.failed("组织名称已被注册，请更换组织名");
        }

    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommonResult<Boolean> registerUser(RegisterRequestDTO registerRequestDTO) {
        String phone = registerRequestDTO.getPhone();
        if (StrUtil.isBlank(phone)) {
            return CommonResult.failed("手机号不能为空");
        }
        // 密码合法性判断
        if (StrUtil.isBlank(registerRequestDTO.getPassword())) {
            return CommonResult.failed("密码不能为空");
        }
        String organizationCode = registerRequestDTO.getOrganizationCode();
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("机构码不能为空");
        }

        String idcard = registerRequestDTO.getIdcard();
        if (StrUtil.isBlank(idcard)) {
            return CommonResult.failed("身份证号不能为空");
        }
        // 密码效验
        if (!registerRequestDTO.getRepassword().equals(registerRequestDTO.getPassword())) {
            return CommonResult.failed("2次输入的密码不一致");
        }

        String name = registerRequestDTO.getName();
        if (StrUtil.isBlank(name)) {
            return CommonResult.failed("用户姓名不能为空");
        }

        String verificationCode = registerRequestDTO.getVerificationCode();
        if (StrUtil.isBlank(verificationCode)) {
            return CommonResult.failed("短信验证码不能为空");
        }
        // 判断用户是否注册
        QueryWrapper<SysUser> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("idcard", idcard);
        SysUser sysUser = sysUserDao.selectOne(userQueryWrapper);
        if (sysUser != null) {
            return CommonResult.failed("身份证号已被注册，请跟换身份证号。");
        }

        // 判断手机号是否被注册
        QueryWrapper<SysUser> userQueryWrapperOne = new QueryWrapper<>();
        userQueryWrapperOne.lambda().eq(SysUser::getMobile,phone);
        SysUser sysUserOne = sysUserDao.selectOne(userQueryWrapperOne);
        if (sysUserOne != null) {
            return CommonResult.failed("手机号已被注册，请更换手机号。");
        }
        // 根据机构话获取机构信息
        QueryWrapper<SysInstitution> institutionQueryWrapper = new QueryWrapper<>();
        institutionQueryWrapper.eq("code",organizationCode);
        SysInstitution sysInstitution = sysInstitutionDao.selectOne(institutionQueryWrapper);
        if (sysInstitution != null) {
            // 获取当前组织下的所有人数
            Map<String, Object> map = new HashMap<>();
            map.put("institution_id", organizationCode);
            map.put("type", UserTypeEnum.STUDENT.getCode());
            List<SysUserExt> sysUserExts = sysUserExtDao.selectByMap(map);
            if (sysUserExts.size() < sysInstitution.getMaxUser()) {
                    // 效验验证码是否正确
                    String code = (String) redisTemplate.opsForValue().get(RedisConstant.getVERIFY(registerRequestDTO.getPhone()));
                if (!StrUtil.isBlank(code)) {
                    if (code.equals(verificationCode)) {
                        // 创建用户
                        SysUser user = new SysUser();
                        Long userNo = NOUtil.getUserNo();
                        user.setUserNo("HZ" + userNo);
                        user.setStatus(StatusEnum.ACTIVATE.getCode());
                        user.setMobile(phone);
                        user.setPassword(bCryptPasswordEncoder.encode(registerRequestDTO.getPassword()));
                        user.setIdcard(idcard);
                        if (sysUserDao.insert(user) <= 0) {
                            return CommonResult.failed("用户注册失败，请重新注册");
                        }

                        // 创建扩展信息
                        SysUserExt sysUserExt = new SysUserExt();
                        sysUserExt.setUserId(user.getId());
                        sysUserExt.setInstitutionId(organizationCode);
                        sysUserExt.setInstitutionName(sysInstitution.getName());
                        sysUserExt.setType(UserTypeEnum.STUDENT.getCode());
                        sysUserExt.setName(name);
                        sysUserExt.setMobile(phone);
                        sysUserExt.setStatus(StatusEnum.ACTIVATE.getCode());
                        if (sysUserExtDao.insert(sysUserExt) <= 0) {
                            return CommonResult.failed("用户扩展信息注册失败，请重新注册");
                        }
                        // 创建角色
                        SysUserRole sysUserRole = new SysUserRole();
                        sysUserRole.setUserId(user.getId());
                        sysUserRole.setRoleId(RoleEnum.USER.getCode());
                        if (sysUserRoleDao.insert(sysUserRole) <= 0) {
                            return CommonResult.failed("角色传输能成失败，请重新注册");
                        }
                        return CommonResult.success(true);

                    } else {
                        return CommonResult.failed("验证不正确");
                    }
                } else {
                    return CommonResult.failed("验证码已过期，请重新获取验证码");
            }
        }else {
                return CommonResult.failed("机构注册的人数已满，请联系管理员");
            }
        }else {
            return CommonResult.failed("您注册的机构不存在，请检查机构码");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommonResult<Boolean> registerByExcel(MultipartFile file,String institutionId,Long groupId) {
        try {
            List<Long> userNoList = new ArrayList<>();
            EasyExcel.read(file.getInputStream(), UserExcel.class,new UserExcelListener(sysUserDao,sysUserExtDao,sysUserRoleDao,bCryptPasswordEncoder,sysInstitutionDao,institutionId,userNoList,sysGroupDao,sysUserGroupDao,groupId)).sheet().headRowNumber(2).doRead();
            return CommonResult.success(true);
        } catch (IOException e) {
            e.printStackTrace();
            return CommonResult.failed();
        }

    }

    @Override
    public CommonResult<RegisterResponseDTO> registerOffline(RegisterRequestDTO registerRequestDTO) {
        String organizationName = registerRequestDTO.getInstitutionName();
        if (StrUtil.isBlank(organizationName)) {
            return CommonResult.failed("机构名称不能为空");
        }
        // 注册组织信息
        SysInstitution sysInstitution = new SysInstitution();
        String organizationCode = "HZ" + NOUtil.getInstitutionCode();
        sysInstitution.setCode(organizationCode);
        sysInstitution.setName(organizationName);
        LocalDateTime now = LocalDateTime.now();
        sysInstitution.setCreateTime(now);
        sysInstitution.setType(InstitutionEnum.OTHER.getCode());
        sysInstitution.setService(0);
        sysInstitutionDao.insert(sysInstitution);

        RegisterResponseDTO registerResponseDTO = new RegisterResponseDTO();
        registerResponseDTO.setOrganizationCode(organizationCode);
        return CommonResult.success(registerResponseDTO);
    }

    @Override
    public void downUserExcelFile(HttpServletRequest request,HttpServletResponse response) {
        ClassPathResource classPathResource = new ClassPathResource("excel/user.xlsx");
        try {
            if (classPathResource.getInputStream() != null) {
                String fileName = "user.xlsx";
                InputStream inputStream = classPathResource.getInputStream();
                response.reset();
                String userAgent = request.getHeader("User-Agent");
                if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
                    response.setHeader("Content-Disposition", "attachment;filename=\"" + URLEncoder.encode(fileName, "utf-8")+"\"");
                } else {
                    fileName = new String(fileName.getBytes("utf-8"),"ISO-8859-1"); // 下载的文件名显示编码处理
                    response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName+"\"");
                }
                response.addHeader("Access-Control-Allow-Origin", "*");
                response.addHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE");
                response.addHeader("Access-Control-Allow-Headers", "Content-Type");
                response.setContentType("application/x-msdownload;charset=UTF-8");
                response.setHeader("name", fileName);
                BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());

                byte[] buffer = new byte[2048];
                int readlength = 0;
                while((readlength = inputStream.read(buffer)) != -1){
                    bos.write(buffer,0,readlength);
                }
                inputStream.close();
                bos.flush();
                bos.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public SysInstitution getInstitutionByuser(Long userid) {
        return sysInstitutionDao.getInstitutionByuser(userid);
    }
}
