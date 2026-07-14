package net.huizhu.exam.controller.institution;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.enums.FormStatusEnum;
import net.huizhu.exam.controller.institution.dto.InstitutionRequestDTO;
import net.huizhu.exam.controller.institution.dto.InstitutionResponseDTO;
import net.huizhu.exam.core.entity.HzCombo;
import net.huizhu.exam.core.entity.InstitutionLog;
import net.huizhu.exam.core.entity.SysInstitution;
import net.huizhu.exam.core.service.IHzComboService;
import net.huizhu.exam.core.service.IInstitutionLogService;
import net.huizhu.exam.core.service.ISysInstitutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/institutionLog")
public class InstitutionLogController {

    @Autowired
    private ISysInstitutionService iSysInstitutionService;
    @Autowired
    private IInstitutionLogService iInstitutionLogService;
    @Autowired
    private IHzComboService iHzComboService;

    /**
     * 获取机构列表
     * @param institutionRequestDTO
     * @return
     */
    @PostMapping("/getInstitutionList")
    private CommonResult<InstitutionResponseDTO> getInstitutionList(@RequestBody InstitutionRequestDTO institutionRequestDTO) {
        Integer pageNo = institutionRequestDTO.getPageNo();
        Integer pageSize = institutionRequestDTO.getPageSize();
        String institutionName = institutionRequestDTO.getInstitutionName();

        QueryWrapper<SysInstitution> sysInstitutionQueryWrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(institutionName)) {
            sysInstitutionQueryWrapper.like("name",institutionName);
        }
        sysInstitutionQueryWrapper.eq("status",0).or().eq("status",1).orderByDesc("service");
        Page<SysInstitution> page = iSysInstitutionService.page(new Page<>(pageNo, pageSize), sysInstitutionQueryWrapper);
        List<SysInstitution> records = page.getRecords();
        long total = page.getTotal();
        InstitutionResponseDTO institutionResponseDTO = new InstitutionResponseDTO();
        institutionResponseDTO.setSysInstitutionList(records);
        institutionResponseDTO.setTotalCount(total);
        return CommonResult.success(institutionResponseDTO);
    }

    /**
     * 修改机构状态
     */
    @PostMapping("/updateInsStatus")
    private CommonResult<InstitutionResponseDTO> updateInsStatus(@RequestBody InstitutionRequestDTO institutionRequestDTO) {
        // 审核状态  -1 删除 0.正常1:停止
        Integer status = institutionRequestDTO.getStatus();
        Long id = institutionRequestDTO.getId();

        if (id == null) {
            return CommonResult.failed("机构Id不能为空");
        }
        if (status == null) {
            return CommonResult.failed("状态不能为空");
        }
        SysInstitution sysInstitution = iSysInstitutionService.getById(id);
        if (sysInstitution != null) {
            sysInstitution.setStatus(status);
            iSysInstitutionService.updateById(sysInstitution);
            return CommonResult.success();
        }else {
            return CommonResult.failed("组织数据获取异常");
        }

    }


    /**
     * 开通考试服务
     */
    @PostMapping("/updateInsService")
    private CommonResult<InstitutionResponseDTO> updateInsService(@RequestBody InstitutionRequestDTO institutionRequestDTO) {

        Integer pass = institutionRequestDTO.getPass();
        if (pass == null) {
            return CommonResult.failed("审核状态不能为空");
        }
        Long id = institutionRequestDTO.getId();
        //TODO 临时写死
        Long comboId = institutionRequestDTO.getComboId();

        if (id == null) {
            return CommonResult.failed("机构Id不能为空");
        }
        // 修改日志表
        SysInstitution sysInstitution = iSysInstitutionService.getById(id);
        if (sysInstitution != null) {
            QueryWrapper<InstitutionLog> institutionLogQueryWrapper = new QueryWrapper<>();
            institutionLogQueryWrapper.lambda().eq(InstitutionLog::getInstitutionId,sysInstitution.getCode());
            InstitutionLog institutionLog = iInstitutionLogService.getOne(institutionLogQueryWrapper);
            institutionLog.setStatus(FormStatusEnum.OPENED.getCode());
            institutionLog.setPass(pass);
            iInstitutionLogService.updateById(institutionLog);

            if (pass.equals(1)) {
                HzCombo hzCombo = iHzComboService.getById(comboId);
                LocalDateTime now = LocalDateTime.now();
                now = now.plusMonths(hzCombo.getDuration());
                sysInstitution.setService(1);
                sysInstitution.setEndTime(now);
                sysInstitution.setMaxUser(hzCombo.getUserCount());
                iSysInstitutionService.updateById(sysInstitution);
            }
            //
            return CommonResult.success();
        }else {
            return CommonResult.failed("组织数据获取异常");
        }
    }
}
