package net.huizhu.exam.controller.register;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.config.UploadConfig;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.enums.FormStatusEnum;
import net.huizhu.exam.common.util.UploadUtil;
import net.huizhu.exam.controller.register.dto.RegisterRequestDTO;
import net.huizhu.exam.controller.register.dto.RegisterResponseDTO;
import net.huizhu.exam.controller.user.dto.UserResponseDTO;
import net.huizhu.exam.core.entity.InstitutionLog;
import net.huizhu.exam.core.entity.SysInstitution;
import net.huizhu.exam.core.entity.SysUser;
import net.huizhu.exam.core.service.IInstitutionLogService;
import net.huizhu.exam.core.service.ISysInstitutionService;
import net.huizhu.exam.core.service.ISysUserService;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 注册控制器
 */
@RestController
@RequestMapping("/register")
@Slf4j
public class RegisterController {

    @Autowired
    private ISysInstitutionService iSysInstitutionService;
    @Autowired
    private ISysUserService iSysUserService;
    @Autowired
    private IInstitutionLogService iInstitutionLogService;
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    public static BCryptPasswordEncoder bCryptPasswordEncoder;
    {
        bCryptPasswordEncoder  = new BCryptPasswordEncoder();
    }
    /**
     * 组织注册
     */
    @PostMapping("/registerOrganization")
    public CommonResult<RegisterResponseDTO> registerOrganization(@RequestBody RegisterRequestDTO registerRequestDTO) {
        return iSysInstitutionService.registerOrganization(registerRequestDTO);
    }

    /**
     * 个人注册
     */
    @PostMapping("/registerUser")
    public CommonResult<Boolean> registerUser(@RequestBody RegisterRequestDTO registerRequestDTO) {
        return iSysInstitutionService.registerUser(registerRequestDTO);
    }

    /**
     * excel批量导入
     */
    @PostMapping("/registerByExcel")
    public CommonResult<Boolean> registerByExcel(MultipartFile file,String institutionId,Long groupId) {
        return iSysInstitutionService.registerByExcel(file,institutionId,groupId);
    }

    /**
     * excel下载
     */
    @PostMapping("/downUserExcelFile")
    public void downUserExcelFile(HttpServletRequest request, HttpServletResponse response) {
         iSysInstitutionService.downUserExcelFile(request,response);
    }

    /**
     * 审核机构
     */
    @PostMapping("/auditInstitution")
    public CommonResult<RegisterResponseDTO> auditInstitution(@RequestParam(value = "file",required = false) MultipartFile file,RegisterRequestDTO registerRequestDTO) {
        String institutionId = registerRequestDTO.getOrganizationCode();
        String institutionName = registerRequestDTO.getInstitutionName();
        String address = registerRequestDTO.getAddress();
        String description = registerRequestDTO.getDescription();
        String principalName = registerRequestDTO.getPrincipalName();
        String principalMobile = registerRequestDTO.getPrincipalMobile();

        if (StrUtil.isBlank(institutionName)) {
            return CommonResult.failed("机构名称不能为空");
        }
        if (StrUtil.isBlank(address)) {
            return CommonResult.failed("机构地址不能为空");
        }
        if (StrUtil.isBlank(principalName)) {
            return CommonResult.failed("负责人不能为空");
        }
        if (StrUtil.isBlank(principalMobile)) {
            return CommonResult.failed("负责人电话不能为空");
        }
        if (StrUtil.isBlank(institutionId)) {
            return CommonResult.failed("机构码不能为空");
        }
        // 判断机构是否存在
        QueryWrapper<SysInstitution> sysInstitutionQueryWrapper = new QueryWrapper<>();
        sysInstitutionQueryWrapper.lambda().eq(SysInstitution::getCode,institutionId);
        SysInstitution sysInstitution = iSysInstitutionService.getOne(sysInstitutionQueryWrapper);
        if (sysInstitution != null) {
            // 判断是否已提交申请
            QueryWrapper<InstitutionLog> institutionLogQueryWrapper = new QueryWrapper<>();
            institutionLogQueryWrapper.eq("institution_id",institutionId);
            InstitutionLog institutionLog = iInstitutionLogService.getOne(institutionLogQueryWrapper);
            if (institutionLog == null) {
                // 创建日志
                institutionLog = new InstitutionLog();
                BeanUtil.copyProperties(registerRequestDTO,institutionLog);
                if (file != null && !file.isEmpty()) {
                    String upload =
                            UploadUtil.upload("", file);
                    institutionLog.setImageUrl(upload);
                }
                institutionLog.setInstitutionId(institutionId);
                institutionLog.setStatus(FormStatusEnum.OPENING.getCode());
                institutionLog.setPass(-1);
                institutionLog.setDescription(description);
                iInstitutionLogService.save(institutionLog);

                return CommonResult.success();
            }else {
                return CommonResult.failed("您已提交审核表单，请耐心等待审核结果");
            }
        }else {
            return CommonResult.failed("机构未注册，请检查机构名称填写的是否正确");
        }
    }

    /**
     * Mtj
     */
//    @PostMapping("/uploadMtj")
//    public CommonResult<RegisterResponseDTO> uploadMtj(@RequestParam(value = "file",required = false) MultipartFile file) {
//        if (file != null && !file.isEmpty()) {
//            String ext = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
//            if (UploadUtil.extlsit.contains(ext)) {
//                String url = UploadUtil.uploadByMTJ(file);
//                log.info("上传成功，文件地址：" + UploadConfig.mtjUrl + url);
//                if (url.equals("0")) {
//                    return CommonResult.failed("文件上传失败。");
//                }
//            }else {
//                return CommonResult.failed("不支持上传后缀为：" +ext+"的文件");
//            }
//        }else {
//            return CommonResult.failed("请选择需要上传的文件。");
//        }
//        return CommonResult.success();
//    }

    /**
     * 获取审核状态
     */
    @PostMapping("/getAuditStatus")
    public CommonResult<RegisterResponseDTO> getAuditStatus(@RequestBody RegisterRequestDTO registerRequestDTO) {

        String institutionId = registerRequestDTO.getInstitutionId();
        // 获取审核状态
        RegisterResponseDTO registerResponseDTO = new RegisterResponseDTO();
        QueryWrapper<InstitutionLog> institutionLogQueryWrapper = new QueryWrapper<>();
        institutionLogQueryWrapper.lambda().eq(InstitutionLog::getInstitutionId,institutionId);
        InstitutionLog institutionLog = iInstitutionLogService.getOne(institutionLogQueryWrapper);
        if (institutionLog != null) {
            registerResponseDTO.setInstitutionLog(institutionLog);
            return CommonResult.success(registerResponseDTO);
        }else {
            return CommonResult.success();
        }
    }

    /**
     * 忘记密码
     */
    @PostMapping("/forgetPassword")
    public CommonResult<UserResponseDTO> forgetPassword(@RequestBody RegisterRequestDTO registerRequestDTO) {
        if (StrUtil.isBlank(registerRequestDTO.getPhone())) {
            return CommonResult.failed("手机号不能为空");
        }

        if (StrUtil.isBlank(registerRequestDTO.getPassword())) {
            return CommonResult.failed("新密码不能为空");
        }
        if (StrUtil.isBlank(registerRequestDTO.getRepassword())) {
            return CommonResult.failed("二次输入密码不能为空");
        }
        if (!registerRequestDTO.getPassword().equals(registerRequestDTO.getRepassword())) {
            return CommonResult.failed("2次输入的密码不一致");
        }

        // 效验验证码是否正确
        String passCode = (String)redisTemplate.opsForValue().get(RedisConstant.getForget(registerRequestDTO.getPhone()));

        if (StrUtil.isNotBlank(passCode)) {
             // 对比验证码
            if (registerRequestDTO.getCode().equals(passCode)) {
                // 修改密码
                QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("mobile",registerRequestDTO.getPhone());
                SysUser sysUser = iSysUserService.getOne(queryWrapper);

                if (sysUser != null) {
                    sysUser.setPassword(bCryptPasswordEncoder.encode(registerRequestDTO.getPassword()));
                    boolean b = iSysUserService.updateById(sysUser);
                    if (b) {
                        return CommonResult.success();
                    }else {
                        return CommonResult.failed("密码修改失败");
                    }
                }else {
                    return CommonResult.failed("用户不存在");
                }
            }else {
                return CommonResult.failed("验证码输入错误");
            }
        }else {
            return CommonResult.failed("验证码已失效，请重新改获取验证码！");
        }
    }


}
