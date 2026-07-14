package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.exam.assist.ItemConfigAssist;
import net.huizhu.exam.core.dao.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
public class HzExamServiceImpl extends ServiceImpl<HzExamDao, HzExam> implements IHzExamService {

    @Autowired
    private HzExamDao examDao;
    @Autowired
    private IHzExamService examService;
    @Autowired
    private IHzExamAuthService examAuthService;
    @Autowired
    private IHzPaperService paperService;
    @Autowired
    private ISysUserGroupService sysUserGroupService;
    @Autowired
    private IHzUserExamService userExamService;
    @Autowired
    private IHzPaperRuleService paperRuleService;
    @Autowired
    private ISysUserExtService sysUserExtService;
    @Autowired
    private IHzExamPaperService examPaperService;
    @Autowired
    private IHzPaperQuService paperQuService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean create(Long userId,HzExam hzExam,List<String> authvalues ,List<ItemConfigAssist> itemConfigAssistList) {
        //创建考试
        examService.save(hzExam);
        //创建考试权限
        Integer auth = hzExam.getAuth();
        switch (auth){
            case 1:
                //组开放
                for (String groupId:authvalues) {
                    HzExamAuth examAuth  = new HzExamAuth();
                    examAuth.setExamId(hzExam.getId());
                    examAuth.setAuth(hzExam.getAuth());
                    examAuth.setValue(groupId);
                    examAuthService.save(examAuth);
                    //创建本次考试人员
                    QueryWrapper<SysUserGroup> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(SysUserGroup::getGroupId,Integer.valueOf(groupId));
                    List<SysUserGroup> sysUserGroups = sysUserGroupService.list(queryWrapper);
                    if(CollUtil.isNotEmpty(sysUserGroups)){
                        List<HzUserExam> list = new ArrayList<>();
                        for (SysUserGroup sysUserGroup:sysUserGroups) {
                            Long id = sysUserGroup.getUserId();
                            HzUserExam userExam = new HzUserExam();
                            userExam.setUserId(id);
                            userExam.setExamId(hzExam.getId());
                            list.add(userExam);
                        }
                        userExamService.saveBatch(list);
                    }
                }
                break;
            case 2:
                //密码进入
                if(CollUtil.isNotEmpty(authvalues)){
                    String password = authvalues.get(0);
                    HzExamAuth examAuth  = new HzExamAuth();
                    examAuth.setExamId(hzExam.getId());
                    examAuth.setAuth(hzExam.getAuth());
                    examAuth.setValue(password);
                    examAuthService.save(examAuth);
                }
                break;
            default:
                //完全开放
                break;
        }
        //创建试卷&&配套规则
        if(CollUtil.isNotEmpty(itemConfigAssistList)){
            QueryWrapper<SysUserExt> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(SysUserExt::getUserId,userId);
            SysUserExt sysUserExt = sysUserExtService.getOne(queryWrapper);
            //创建试卷
            HzPaper paper = new HzPaper();
            paper.setTitle(hzExam.getTitle());
            paper.setMode(1);
            paper.setClassification(1);
            paper.setPoints(hzExam.getTotalScore());
            paper.setCreateTime(LocalDateTime.now());
            paper.setUserId(userId);
            paper.setName(sysUserExt.getName());
            paperService.save(paper);
            //创建考试&试题关系
            HzExamPaper examPaper = new HzExamPaper();
            examPaper.setExamId(hzExam.getId());
            examPaper.setPaperId(paper.getId());
            examPaperService.save(examPaper);
            //创建配套规则
            for (ItemConfigAssist itemConfigAssist:itemConfigAssistList) {
                Long itemPoolSubjectId = itemConfigAssist.getItemPoolSubjectId();
                Integer itemPoolType = itemConfigAssist.getItemPoolType();
                Integer radioCount = itemConfigAssist.getRadioCount();
                Double radioScore = itemConfigAssist.getRadioScore();
                Integer multiCount = itemConfigAssist.getMultiCount();
                Double multiScore = itemConfigAssist.getMultiScore();
                Integer judgeCount = itemConfigAssist.getJudgeCount();
                Double judgeScore = itemConfigAssist.getJudgeScore();
                HzPaperRule paperRule = new HzPaperRule();
                paperRule.setPaperId(paper.getId());
                paperRule.setItemPoolSubjectId(itemPoolSubjectId);
                paperRule.setItemPoolType(itemPoolType);
                paperRule.setRadioCount(radioCount);
                paperRule.setRadioScore(radioScore);
                paperRule.setMultiCount(multiCount);
                paperRule.setMultiScore(multiScore);
                paperRule.setJudgeCount(judgeCount);
                paperRule.setJudgeScore(judgeScore);
                paperRuleService.save(paperRule);
            }
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(HzExam hzExam, HzExam oldexam, List<String> authvalues, List<ItemConfigAssist> itemConfigAssistList) {
        Long id = oldexam.getId();
        examService.updateById(hzExam);
        //考试权限处理
        Integer auth_new = hzExam.getAuth();
        Integer auth_old = oldexam.getAuth();
        switch (auth_new){
            case 0:
                //删除原有权限
                if(auth_old != 0){
                    QueryWrapper<HzExamAuth> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(HzExamAuth::getExamId,id);
                    examAuthService.remove(queryWrapper);
                    if(auth_old == 1){
                        //删除原有考试人员
                        QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
                        userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,id);
                        userExamService.remove(userExamQueryWrapper);
                    }
                }
                break;
            case 1:
                //之前权限处理
                if(auth_old == 1){
                    QueryWrapper<HzExamAuth> examAuthQueryWrapper = new QueryWrapper<>();
                    examAuthQueryWrapper.lambda().eq(HzExamAuth::getExamId,id);
                    List<HzExamAuth> list = examAuthService.list(examAuthQueryWrapper);

                    int size = authvalues.size();
                    for (HzExamAuth examAuth:list) {
                        String groupId = examAuth.getValue();
                        if(authvalues.contains(groupId)){
                            authvalues.remove(groupId);
                        }else {
                            //删除对应组织权限
                            QueryWrapper<HzExamAuth> queryWrapper = new QueryWrapper<>();
                            queryWrapper.lambda().eq(HzExamAuth::getExamId,id).eq(HzExamAuth::getValue,groupId);
                            examAuthService.remove(queryWrapper);
                            //删除对应组织考试人员
                            QueryWrapper<SysUserGroup> sysUserGroupQueryWrapper = new QueryWrapper<>();
                            sysUserGroupQueryWrapper.lambda().eq(SysUserGroup::getGroupId,Integer.valueOf(groupId));
                            List<SysUserGroup> sysUserGroups = sysUserGroupService.list(sysUserGroupQueryWrapper);
                            List<Long> userids = sysUserGroups.stream().map(SysUserGroup::getUserId).collect(Collectors.toList());
                            userExamService.removeByIds(userids);
                        }
                    }
                    if(authvalues.size() == size){
                        QueryWrapper<HzExamAuth> queryWrapper = new QueryWrapper<>();
                        queryWrapper.lambda().eq(HzExamAuth::getExamId,id);
                        examAuthService.remove(queryWrapper);
                        //删除原有考试人员
                        QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
                        userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,id);
                        userExamService.remove(userExamQueryWrapper);
                    }
                }
                if(auth_old == 2){
                    QueryWrapper<HzExamAuth> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(HzExamAuth::getExamId,id);
                    examAuthService.remove(queryWrapper);
                }
                for (String groupId:authvalues) {
                    HzExamAuth examAuth  = new HzExamAuth();
                    examAuth.setExamId(hzExam.getId());
                    examAuth.setAuth(hzExam.getAuth());
                    examAuth.setValue(groupId);
                    examAuthService.save(examAuth);
                    //创建本次考试人员
                    QueryWrapper<SysUserGroup> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(SysUserGroup::getGroupId,Integer.valueOf(groupId));
                    List<SysUserGroup> sysUserGroups = sysUserGroupService.list(queryWrapper);
                    if(CollUtil.isNotEmpty(sysUserGroups)){
                        List<HzUserExam> list = new ArrayList<>();
                        for (SysUserGroup sysUserGroup:sysUserGroups) {
                            Long userId = sysUserGroup.getUserId();
                            HzUserExam userExam = new HzUserExam();
                            userExam.setUserId(userId);
                            userExam.setExamId(hzExam.getId());
                            list.add(userExam);
                        }
                        userExamService.saveBatch(list);
                    }
                }
                break;
            case 2:
                //删除原有权限
                if(auth_old != 0){
                    QueryWrapper<HzExamAuth> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(HzExamAuth::getExamId,id);
                    examAuthService.remove(queryWrapper);
                    if(auth_old == 1){
                        //删除原有考试人员
                        QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
                        userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,id);
                        userExamService.remove(userExamQueryWrapper);
                    }
                }
                //添加新权限
                String password = authvalues.get(0);
                HzExamAuth examAuth = new HzExamAuth();
                examAuth.setExamId(hzExam.getId());
                examAuth.setAuth(hzExam.getAuth());
                examAuth.setValue(password);
                examAuthService.save(examAuth
                );
                break;
        }
        if(CollUtil.isNotEmpty(itemConfigAssistList)){
            //调整出题规则
            QueryWrapper<HzExamPaper> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(HzExamPaper::getExamId,hzExam.getId());
            HzExamPaper examPaper = examPaperService.getOne(queryWrapper);
            Long paperId = examPaper.getPaperId();
            //创建试卷
            HzPaper paper = new HzPaper();
            paper.setId(paperId);
            paper.setTitle(hzExam.getTitle());
            paper.setMode(1);
            paper.setClassification(1);
            paper.setPoints(hzExam.getTotalScore());
            paper.setCreateTime(LocalDateTime.now());
            paperService.updateById(paper);
            //调整配套规则
            QueryWrapper<HzPaperRule> paperRuleQueryWrapper = new QueryWrapper<>();
            paperRuleQueryWrapper.lambda().eq(HzPaperRule::getPaperId,paperId);
            paperRuleService.remove(paperRuleQueryWrapper);
            for (ItemConfigAssist itemConfigAssist:itemConfigAssistList) {
                Long itemPoolSubjectId = itemConfigAssist.getItemPoolSubjectId();
                Integer itemPoolType = itemConfigAssist.getItemPoolType();
                Integer radioCount = itemConfigAssist.getRadioCount();
                Double radioScore = itemConfigAssist.getRadioScore();
                Integer multiCount = itemConfigAssist.getMultiCount();
                Double multiScore = itemConfigAssist.getMultiScore();
                Integer judgeCount = itemConfigAssist.getJudgeCount();
                Double judgeScore = itemConfigAssist.getJudgeScore();
                HzPaperRule paperRule = new HzPaperRule();
                paperRule.setPaperId(paper.getId());
                paperRule.setItemPoolSubjectId(itemPoolSubjectId);
                paperRule.setItemPoolType(itemPoolType);
                paperRule.setRadioCount(radioCount);
                paperRule.setRadioScore(radioScore);
                paperRule.setMultiCount(multiCount);
                paperRule.setMultiScore(multiScore);
                paperRule.setJudgeCount(judgeCount);
                paperRule.setJudgeScore(judgeScore);
                paperRuleService.save(paperRule);
            }
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(HzExam hzExam) {
        Long examId = hzExam.getId();
        Integer auth = hzExam.getAuth();
        if(auth == 1 || auth == 2){
            //删除关联
            QueryWrapper<HzExamAuth> examAuthQueryWrapper = new QueryWrapper<>();
            examAuthQueryWrapper.lambda().eq(HzExamAuth::getExamId,examId);
            examAuthService.remove(examAuthQueryWrapper);
        }
        //删除试卷
        QueryWrapper<HzExamPaper> examPaperQueryWrapper = new QueryWrapper<>();
        examPaperQueryWrapper.lambda().eq(HzExamPaper::getExamId,examId);
        HzExamPaper hzExamPaper = examPaperService.getOne(examPaperQueryWrapper);
        Long id = hzExamPaper.getId();
        Long paperId = hzExamPaper.getPaperId();
        QueryWrapper<HzPaperQu> paperQuQueryWrapper = new QueryWrapper<>();
        paperQuQueryWrapper.lambda().eq(HzPaperQu::getPaperId,paperId);
        paperQuService.remove(paperQuQueryWrapper);
        paperService.removeById(paperId);
        examPaperService.removeById(id);
        //删除规则
        QueryWrapper<HzPaperRule> paperRuleQueryWrapper = new QueryWrapper<>();
        paperRuleQueryWrapper.lambda().eq(HzPaperRule::getPaperId,paperId);
        paperRuleService.remove(paperRuleQueryWrapper);
        //删除考试
        boolean result = examService.removeById(examId);
        return result;
    }

    @Override
    public IPage<HzExam> getExamPage(IPage<HzExam> page, Wrapper<HzExam> queryWrapper) {
        return examDao.getExamPage(page,queryWrapper);
    }

    @Override
    public List<HzExam> getExamBygroupId(String groupid) {
        return examDao.getExamBygroupId(groupid);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean changeGruop(Long userId, Long oldGroupId, Long newGroupId) {
        List<HzExam> nsExamOld = examDao.getNSExamBygroupId(String.valueOf(oldGroupId));
        if(CollUtil.isNotEmpty(nsExamOld)){
            for (HzExam exam:nsExamOld) {
                Long id = exam.getId();
                //删除原有人员
                QueryWrapper<HzUserExam> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(HzUserExam::getUserId,userId).eq(HzUserExam::getExamId,id);
                userExamService.remove(queryWrapper);
            }
        }
        List<HzExam> nsExamNew = examDao.getNSExamBygroupId(String.valueOf(newGroupId));
        if(CollUtil.isNotEmpty(nsExamNew)){
            List<HzUserExam> list = new ArrayList<>();
            for (HzExam exam:nsExamNew) {
                HzUserExam userExam = new HzUserExam();
                userExam.setUserId(userId);
                userExam.setExamId(exam.getId());
                list.add(userExam);
            }
            boolean saveBatch = userExamService.saveBatch(list);
            if(saveBatch){
                return true;
            }
        }else {
            return true;
        }
        return false;
    }
}
