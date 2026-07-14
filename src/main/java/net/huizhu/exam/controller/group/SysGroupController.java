package net.huizhu.exam.controller.group;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.group.dto.SysGroupRequest;
import net.huizhu.exam.controller.group.dto.SysGroupResponse;
import net.huizhu.exam.controller.group.vo.GroupVo;
import net.huizhu.exam.core.entity.HzExamAuth;
import net.huizhu.exam.core.entity.SysGroup;
import net.huizhu.exam.core.entity.SysUserGroup;
import net.huizhu.exam.core.service.IHzExamAuthService;
import net.huizhu.exam.core.service.ISysGroupService;
import net.huizhu.exam.core.service.ISysUserGroupService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/group")
public class SysGroupController {


    @Autowired
    private ISysGroupService sysGroupService;
    @Autowired
    private ISysUserGroupService sysUserGroupService;
    @Autowired
    private IHzExamAuthService examAuthService;


    /**
     * 添加组
     */
    @PostMapping(value = "/addGroup")
    public CommonResult<SysGroupResponse> addGroup(@RequestBody SysGroupRequest sysGroupRequest){

        String name = sysGroupRequest.getName();
        if(StrUtil.isBlank(name)){
            return CommonResult.failed("名称不能为空");
        }
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        String institutionId = userDetails.getInstitutionId();
        String institutionName = userDetails.getInstitutionName();
        SysGroup sysGroup = new SysGroup();
        sysGroup.setName(name);
        sysGroup.setInstitutionId(institutionId);
        sysGroup.setInstitutionName(institutionName);
        sysGroup.setAdmin(userId);
        sysGroup.setCreatetime(LocalDateTime.now());
        boolean save = sysGroupService.save(sysGroup);
        if(save){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 组详情
     */
    @PostMapping(value = "/viewGroupInfo")
    public CommonResult<SysGroupResponse> viewGroupInfo(@RequestBody SysGroupRequest sysGroupRequest){
        Long id = sysGroupRequest.getId();
        if(id == null){
            return CommonResult.failed("id不能为空");
        }
        SysGroup sysGroup = sysGroupService.getById(id);
        if(sysGroup == null){
            return CommonResult.failed("未找到此分组");
        }
        GroupVo groupVo = new GroupVo();
        BeanUtil.copyProperties(sysGroup,groupVo);
        SysGroupResponse sysGroupResponse = new SysGroupResponse();
        sysGroupResponse.setGroupVo(groupVo);
        return CommonResult.success(sysGroupResponse);
    }


    /**
     * 编辑组
     */
    @PostMapping(value = "/editGroup")
    public CommonResult<SysGroupResponse> editGroup(@RequestBody SysGroupRequest sysGroupRequest){
        Long id = sysGroupRequest.getId();
        if(id == null){
            return CommonResult.failed("id不能为空");
        }
        SysGroup sysGroup = sysGroupService.getById(id);
        if(sysGroup == null){
            return CommonResult.failed("未找到此分组");
        }
        String name = sysGroupRequest.getName();
        SysGroup sysGroupNew = new SysGroup();
        sysGroupNew.setId(sysGroup.getId());
        sysGroupNew.setName(name);
        boolean update = sysGroupService.updateById(sysGroupNew);
        // 修改关联数据
        QueryWrapper<SysUserGroup> sysUserGroupQueryWrapper = new QueryWrapper<>();
        sysUserGroupQueryWrapper.lambda().eq(SysUserGroup::getGroupId,id);
        List<SysUserGroup> sysUserGroupList = sysUserGroupService.list(sysUserGroupQueryWrapper);
        sysUserGroupList.forEach(sysUserGroup -> {
            sysUserGroup.setGroupName(name);
            sysUserGroup.setGroupId(sysGroup.getId());
            sysUserGroupService.updateById(sysUserGroup);
        });
        if(update){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 删除组
     */
    @PostMapping(value = "/deleteGroup")
    public CommonResult<SysGroupResponse> deleteGroup(@RequestBody SysGroupRequest sysGroupRequest){
        Long id = sysGroupRequest.getId();
        if(id == null){
            return CommonResult.failed("id不能为空");
        }
        QueryWrapper<SysUserGroup> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysUserGroup::getGroupId,id);
        int userGroupCount = sysUserGroupService.count(queryWrapper);
        if(userGroupCount > 0 ){
            return CommonResult.failed("该组下有未清除人员");
        }
        QueryWrapper<HzExamAuth> examAuthQueryWrapper = new QueryWrapper<>();
        examAuthQueryWrapper.lambda().eq(HzExamAuth::getValue,id).eq(HzExamAuth::getAuth,1);
        int examAuthCount = examAuthService.count(examAuthQueryWrapper);
        if(examAuthCount > 0){
            return CommonResult.failed("该组下有未清除考试");
        }
        boolean remove = sysGroupService.removeById(id);
        if(remove){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }



    /**
     * 组列表（分页）
     */
    @PostMapping(value = "/viewGroupList")
    public CommonResult<SysGroupResponse> viewGroupList(@RequestBody SysGroupRequest sysGroupRequest){
        Integer pageNo = sysGroupRequest.getPageNo();
        Integer pageSize = sysGroupRequest.getPageSize();
        String name = sysGroupRequest.getName();
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String institutionId = userDetails.getInstitutionId();
        Page<SysGroup> page = new Page<>(pageNo,pageSize);
        QueryWrapper<SysGroup> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysGroup::getInstitutionId,institutionId).like(SysGroup::getName,name);
        Page<SysGroup> sysGroupPage = sysGroupService.page(page, queryWrapper);
        long total = sysGroupPage.getTotal();
        long pages = sysGroupPage.getPages();
        List<SysGroup> records = sysGroupPage.getRecords();
        SysGroupResponse sysGroupResponse = new SysGroupResponse();
        sysGroupResponse.setTotalPages(pages);
        sysGroupResponse.setTotalCount(total);
        if(CollUtil.isNotEmpty(records)){
            List<GroupVo> groupVoList = new ArrayList<>();
            for (SysGroup sysGroup : records){
                GroupVo groupVo = new GroupVo();
                BeanUtil.copyProperties(sysGroup,groupVo);
                groupVoList.add(groupVo);
            }
            sysGroupResponse.setGroupVoList(groupVoList);
        }
        return CommonResult.success(sysGroupResponse);
    }

    /**
     * 组列表不分页
     */
    @PostMapping(value = "/getGroupList")
    public CommonResult<SysGroupResponse> getGroupList(@RequestBody SysGroupRequest sysGroupRequest) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String institutionId = userDetails.getInstitutionId();
        QueryWrapper<SysGroup> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysGroup::getInstitutionId,institutionId);
        List<SysGroup> sysGroups = sysGroupService.list(queryWrapper);
        SysGroupResponse sysGroupResponse = new SysGroupResponse();
        if(CollUtil.isNotEmpty(sysGroups)){
            List<GroupVo> groupVoList = new ArrayList<>();
            for (SysGroup sysGroup : sysGroups){
                GroupVo groupVo = new GroupVo();
                BeanUtil.copyProperties(sysGroup,groupVo);
                groupVoList.add(groupVo);
            }
            sysGroupResponse.setGroupVoList(groupVoList);
        }
        return CommonResult.success(sysGroupResponse);
    }

}
