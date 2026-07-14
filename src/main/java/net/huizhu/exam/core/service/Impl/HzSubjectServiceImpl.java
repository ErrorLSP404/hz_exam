package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.Constants;
import net.huizhu.exam.common.enums.InstitutionEnum;
import net.huizhu.exam.common.enums.RoleEnum;
import net.huizhu.exam.common.enums.SubjectEnum;
import net.huizhu.exam.controller.subject.dto.SubjectRequestDTO;
import net.huizhu.exam.controller.subject.dto.SubjectResponseDTO;
import net.huizhu.exam.controller.subject.vo.SubjectVO;
import net.huizhu.exam.core.dao.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.IHzSubjectService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class HzSubjectServiceImpl extends ServiceImpl<HzSubjectDao, HzSubject> implements IHzSubjectService {

    @Autowired
    private SysInstitutionDao sysInstitutionDao;
    @Autowired
    private HzSubjectDao hzSubjectDao;
    @Autowired
    private HzItemPoolDao hzItemPoolDao;
    @Autowired
    private HzItemPoolCustomDao hzItemPoolCustomDao;
    @Autowired
    private SysRoleDao sysRoleDao;


    @Override
    public CommonResult<SubjectResponseDTO> getSubjectList(SubjectRequestDTO subjectRequestDTO) {

        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();

        Integer pageNo = subjectRequestDTO.getPageNo();
        Integer pageSize = subjectRequestDTO.getPageSize();
        Long subjectId = subjectRequestDTO.getSubjectId();
        String subjectName = subjectRequestDTO.getSubjectName();
        String organizationCode = userDetails.getInstitutionId();
        Long userId = userDetails.getUserId();

        if (userId == null) {
            return CommonResult.failed("用户Id不能为空");
        }
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("机构码不能为空");
        }


        Map<String,Object> mapOne = new HashMap<>();
        mapOne.put("institution_id",organizationCode);
        if (subjectId != null) {
            mapOne.put("id",subjectId);
            mapOne.put("institution_id",subjectRequestDTO.getInstitutionId());
        }
        Page<HzSubject> page = new Page<>(pageNo,pageSize);
        QueryWrapper<HzSubject> hzSubjectQueryWrapper = new QueryWrapper<>();
        hzSubjectQueryWrapper.allEq(mapOne);
        if (StrUtil.isNotBlank(subjectName)) {
            hzSubjectQueryWrapper.like("name",subjectName);
        }
        Page<HzSubject> hzSubjectPage = hzSubjectDao.selectPage(page, hzSubjectQueryWrapper);
        List<HzSubject> records = hzSubjectPage.getRecords();
        List<SubjectVO> subjectVOList = new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        if(CollUtil.isNotEmpty(records)){
            records.forEach(item -> {

                int radioCount = 0;
                int multiCount = 0;
                int judgeCount = 0;
                // 封装数据
                SubjectVO subjectVO = new SubjectVO();
                subjectVO.setHzSubject(item);
                // 判断是否是公共题库
                if (item.getSubjectType().equals(0)) {
                    // 如果是管理员展示公共题库
                    subjectVO.setSubjectType(SubjectEnum.PUBLIC_SUB.getCode());
                    // 获取公共题库题目数量
                    map.put("subject_id",item.getId());
                    List<HzItemPool> hzItemPools = hzItemPoolDao.selectByMap(map);
                    if (CollUtil.isNotEmpty(hzItemPools)) {
                        for (HzItemPool hzItemPool:hzItemPools) {
                            switch (hzItemPool.getType()) {
                                case 1:
                                    radioCount++;
                                    break;
                                case 2:
                                    multiCount++;
                                    break;
                                case 3:
                                    judgeCount++;
                                    break;
                            }
                        }
                    }
                    subjectVO.setRadioCount(radioCount);
                    subjectVO.setMultiCount(multiCount);
                    subjectVO.setSubjectType(item.getSubjectType());
                    subjectVO.setJudgeCount(judgeCount);
                    subjectVO.setCreateDate(DateUtil.format(item.getGmtCreate(), Constants.DATE.YYYY_MM_DD_HH_MM_SS));
                } else {
                    subjectVO.setSubjectType(SubjectEnum.PRIVATE_SUB.getCode());
                    // 获取私有题库题目数量
                    map.put("subject_id",item.getId());
                    map.put("institution_id",item.getInstitutionId());
                    List<HzItemPoolCustom> hzItemPoolCustomList = hzItemPoolCustomDao.selectByMap(map);
                    if (CollUtil.isNotEmpty(hzItemPoolCustomList)) {
                        for (HzItemPoolCustom hzItemPoolCustom:hzItemPoolCustomList) {
                            switch (hzItemPoolCustom.getType()) {
                                case 1:
                                    radioCount++;
                                    break;
                                case 2:
                                    multiCount++;
                                    break;
                                case 3:
                                    judgeCount++;
                                    break;
                            }
                        }
                    }
                    subjectVO.setRadioCount(radioCount);
                    subjectVO.setSubjectType(item.getSubjectType());
                    subjectVO.setMultiCount(multiCount);
                    subjectVO.setJudgeCount(judgeCount);
                    subjectVO.setCreateDate(DateUtil.format(item.getGmtCreate(), Constants.DATE.YYYY_MM_DD_HH_MM_SS));
                }
                subjectVOList.add(subjectVO);

            });

        }
        SubjectResponseDTO subjectResponseDTO = new SubjectResponseDTO();
        subjectResponseDTO.setSubjectVOList(subjectVOList);
        subjectResponseDTO.setTotal(hzSubjectPage.getTotal());
        return CommonResult.success(subjectResponseDTO);
    }

    @Override
    public CommonResult<Boolean> addSubject(SubjectRequestDTO subjectRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Integer options = subjectRequestDTO.getOptions();
        String organizationCode = userDetails.getInstitutionId();
        String subjectName = subjectRequestDTO.getSubjectName();
        String remark = subjectRequestDTO.getRemark();
        Long subjectId = subjectRequestDTO.getSubjectId();
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("机构码不能为空");
        }
        if (StrUtil.isBlank(subjectName)) {
            return CommonResult.failed("题库名称不能为空");
        }
        if (options == null) {
            return CommonResult.failed("操作类型不能为空");
        }else {
            if (options.equals(1) && subjectId == null) {
                return CommonResult.failed("题库Id不能为空");
            }
        }

        // 判断题库名称是否存在
        Map<String,Object> map = new HashMap<>();
        map.put("name",subjectName);
        map.put("institution_id",organizationCode);
        QueryWrapper<HzSubject> subjectQueryWrapper = new QueryWrapper<>();
        subjectQueryWrapper.allEq(map);
        HzSubject hzSubjectOne = hzSubjectDao.selectOne(subjectQueryWrapper);
        if (options.equals(1)) {
            hzSubjectOne = null;
        }
        if (hzSubjectOne == null) {
            // 判断组织信息
            QueryWrapper<SysInstitution> sysInstitutionQueryWrapper = new QueryWrapper<>();
            sysInstitutionQueryWrapper.eq("code", organizationCode);
            SysInstitution sysInstitution = sysInstitutionDao.selectOne(sysInstitutionQueryWrapper);
            if (sysInstitution != null) {
                // 创建题库
                HzSubject hzSubject = new HzSubject();
                hzSubject.setInstitutionId(organizationCode);
                hzSubject.setInstitutionName(sysInstitution.getName());
                hzSubject.setName(subjectName);
                if (StrUtil.isNotBlank(remark)) {
                    hzSubject.setRemark(remark);
                }
                switch (options) {
                    case 0:
                        hzSubject.setSubjectType(1);
                        hzSubjectDao.insert(hzSubject);
                        break;
                    case 1:
                        hzSubjectDao.updateById(hzSubject.setId(subjectId));
                        break;
                }
                return CommonResult.success(true);
            } else {
                return CommonResult.failed("题库创建失败，机构信息获取异常");
            }
        }else {
            return CommonResult.failed("题库名称已存在，请更换题库名称");
        }
    }

    @Override
    public CommonResult<Boolean> removeSubject(SubjectRequestDTO subjectRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long subjectId = subjectRequestDTO.getSubjectId();
        String organizationCode = userDetails.getInstitutionId();
        Long userId = userDetails.getUserId();

        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("组织Id不能为空");
        }
        if (subjectId == null) {
            return CommonResult.failed("题库Id不能为空");
        }
        if (userId == null) {
            return CommonResult.failed("用户Id不能为空");
        }

        // 获取题库信息
        HzSubject hzSubject = hzSubjectDao.selectById(subjectId);
        if (!hzSubject.getSubjectType().equals(SubjectEnum.PUBLIC_SUB.getCode())) {
            Map<String,Object> map = new HashMap<>();
            map.put("subject_id",subjectId);
            map.put("institution_id",organizationCode);
            // 判断题库下面是否有试题
            QueryWrapper<HzItemPoolCustom> queryWrapper = new QueryWrapper<>();
            queryWrapper.allEq(map);
            List<HzItemPoolCustom> hzItemPoolCustomList = hzItemPoolCustomDao.selectList(queryWrapper);
            if (CollUtil.isEmpty(hzItemPoolCustomList)) {
                hzSubjectDao.deleteById(subjectId);
                return CommonResult.success(true);
            }else {
                return CommonResult.failed("请先删除题库中对应的试题");
            }
        }else {
            return CommonResult.failed("公共题库不能删除");
        }
    }

    @Override
    public CommonResult<SubjectResponseDTO> getSubjectBySubId(SubjectRequestDTO subjectRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long subjectId = subjectRequestDTO.getSubjectId();
        String organizationCode = userDetails.getInstitutionId();

        if (subjectId == null) {
            return CommonResult.failed("题库Id不能为空");
        }
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("组织Id不能为空");
        }
        Map<String,Object> map = new HashMap<>();
        map.put("institution_id",organizationCode);
        map.put("id",subjectId);
        QueryWrapper<HzSubject> hzSubjectQueryWrapper = new QueryWrapper<>();
        hzSubjectQueryWrapper.allEq(map);
        HzSubject hzSubject = hzSubjectDao.selectOne(hzSubjectQueryWrapper);
        SubjectResponseDTO subjectResponseDTO = new SubjectResponseDTO();
        if (hzSubject != null) {
            subjectResponseDTO.setSubject(hzSubject);
            return CommonResult.success(subjectResponseDTO);
        }else {
            return CommonResult.failed("题库数据获取失败");
        }
    }

    @Override
    public CommonResult<SubjectResponseDTO> getSubjectListByRid(SubjectRequestDTO subjectRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String organizationCode = userDetails.getInstitutionId();
        // 0.获取所有题库 1.获取对应题库
        Integer options = subjectRequestDTO.getOptions();
        if (options == null) {
            return CommonResult.failed("options属性不能未空");
        }

        Long userId = userDetails.getUserId();
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("机构码不能为空");
        }
        if (userId == null) {
            return CommonResult.failed("用户Id不能为空");
        }

        Map<String,Object> map = new HashMap<>();
        map.put("institution_id",organizationCode);
        map.put("subject_type",1);
        // 获取所有私有题库
        QueryWrapper<HzSubject> subjectQueryWrapper = new QueryWrapper<>();
        subjectQueryWrapper.allEq(map);
        // 判断是否是管理员
        List<SysRole> sysRoles = sysRoleDao.selectSysRoleByUserId(userId);
        List<Long> collect = sysRoles.stream().map(SysRole::getId).collect(Collectors.toList());

        List<HzSubject> hzSubjects = hzSubjectDao.selectList(subjectQueryWrapper);
        if (options.equals(0) || collect.contains(RoleEnum.ADMIN.getCode())) {
            // 获取公共题库
            QueryWrapper<HzSubject> subjectQueryWrapperOne = new QueryWrapper<>();
            subjectQueryWrapperOne.eq("subject_type",0);
            HzSubject hzSubject = hzSubjectDao.selectOne(subjectQueryWrapperOne);
            if (hzSubject != null) {
                hzSubjects.add(0,hzSubject);
            }
        }

        List<SubjectVO> subjectVOList = new ArrayList<>();
        hzSubjects.forEach(hzSubject -> {
            SubjectVO subjectVO = new SubjectVO();
            subjectVO.setHzSubject(hzSubject);
            subjectVO.setSubjectType(hzSubject.getSubjectType());
            subjectVOList.add(subjectVO);
        });
        SubjectResponseDTO subjectResponseDTO = new SubjectResponseDTO();
        subjectResponseDTO.setSubjectVOList(subjectVOList);
        return CommonResult.success(subjectResponseDTO);
    }
}
