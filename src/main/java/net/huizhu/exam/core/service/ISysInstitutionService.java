package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.register.dto.RegisterRequestDTO;
import net.huizhu.exam.controller.register.dto.RegisterResponseDTO;
import net.huizhu.exam.core.entity.SysInstitution;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface ISysInstitutionService extends IService<SysInstitution> {

    /**
     * 注册组织
     */
    public CommonResult<RegisterResponseDTO> registerOrganization(RegisterRequestDTO registerRequestDTO);

    /**
     * 个人线上注册
     */
    public CommonResult<Boolean> registerUser(RegisterRequestDTO registerRequestDTO);

    /**
     * Excel导入考生
     */
    public CommonResult<Boolean> registerByExcel(MultipartFile file,String institutionId,Long groupId);


    /**
     * 机构线下注册
     */
    public CommonResult<RegisterResponseDTO> registerOffline(RegisterRequestDTO registerRequestDTO);

    /**
     * 模板下载
     */
    public void downUserExcelFile(HttpServletRequest request,HttpServletResponse response);

    /**
     * 获取用户机构
     * @param userid
     * @return
     */
    public SysInstitution getInstitutionByuser(Long userid);

}
