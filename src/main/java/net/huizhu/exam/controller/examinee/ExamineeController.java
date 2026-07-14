package net.huizhu.exam.controller.examinee;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.enums.ExamStateEnum;
import net.huizhu.exam.common.enums.ItemPoolEnum;
import net.huizhu.exam.common.enums.UserExamInfoEnum;
import net.huizhu.exam.controller.exam.vo.ExamVo;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.controller.examinee.assist.UsePaperAssist;
import net.huizhu.exam.controller.examinee.dto.ExamineeRequest;
import net.huizhu.exam.controller.examinee.dto.ExamineeResposne;
import net.huizhu.exam.controller.examinee.vo.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.*;
import net.huizhu.exam.rabbit.RabbitSender;
import net.huizhu.exam.rabbit.entity.UserExamPaper;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/examinee")
public class ExamineeController {

    @Autowired
    private IHzExamPaperService examPaperService;
    @Autowired
    private IHzExamService examService;
    @Autowired
    private IHzExamAuthService examAuthService;
    @Autowired
    private IHzUserExamService userExamService;
    @Autowired
    private IHzUserExamInfoService userExamInfoService;
    @Autowired
    private ISysUserGroupService sysUserGroupService;
    @Autowired
    private IHzPaperQuService paperQuService;
    @Autowired
    private RabbitSender rabbitSender;
    @Autowired
    private IHzUserPaperService userPaperService;
    @Autowired
    private IHzUserBookService userBookService;
    @Autowired
    private IHzItemPoolService itemPoolService;
    @Autowired
    private IHzItemPoolCustomService itemPoolCustomService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 考生登录后显示参加考试列表
     */
    @PostMapping(value = "/joinExamlist")
    public CommonResult<ExamineeResposne> joinexamlist(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        String institutionId = userDetails.getInstitutionId();
        Collection<GrantedAuthority> authorities = userDetails.getAuthorities();
        List<GrantedAuthority> authentication = authorities.stream().collect(Collectors.toList());
        if(!authentication.stream().anyMatch(a->a.getAuthority().equals("ROLE_user"))){
            return CommonResult.failed("只有学生才能参加考试");
        }
        List<HzExam> hzExamList = new ArrayList<>();
        //用户组
        QueryWrapper<SysUserGroup> sysUserGroupQueryWrapper = new QueryWrapper<>();
        sysUserGroupQueryWrapper.lambda().eq(SysUserGroup::getUserId,userId);
        List<SysUserGroup> sysUserGroupList = sysUserGroupService.list(sysUserGroupQueryWrapper);
        List<Long> groupids = sysUserGroupList.stream().map(SysUserGroup::getGroupId).collect(Collectors.toList());
        //组考试
        List<HzExam> groups = new ArrayList<>();
        if(CollUtil.isNotEmpty(groupids)){
            for (Long groupid:groupids) {
                List<HzExam> examBygroupId = examService.getExamBygroupId(String.valueOf(groupid));
                if(CollUtil.isNotEmpty(examBygroupId)){
                    groups.addAll(examBygroupId);
                }
            }
            if(CollUtil.isNotEmpty(groups)){
                hzExamList.addAll(groups);
            }
        }
        //开放考试&&密码考试
        QueryWrapper<HzExam> examQueryWrapper = new QueryWrapper<>();
//        examQueryWrapper.lambda().select(HzExam::getTitle,HzExam::getType,HzExam::getState,HzExam::getAuth,HzExam::getTimeLimit,HzExam::getStartTime,HzExam::getEndTime,
//                HzExam::getTotalScore,HzExam::getTotalTime,HzExam::getQualifyScore)
//                .eq(HzExam::getInstitutionId,institutionId).eq(HzExam::getState, ExamStateEnum.STARTING.getCode()).ne(HzExam::getAuth,1);
        examQueryWrapper.lambda().select(HzExam::getId,HzExam::getTitle,HzExam::getType,HzExam::getState,HzExam::getAuth,HzExam::getTimeLimit,HzExam::getStartTime,HzExam::getEndTime,
                HzExam::getTotalScore,HzExam::getTotalTime,HzExam::getQualifyScore)
                .eq(HzExam::getInstitutionId,institutionId).ne(HzExam::getAuth,1);
        List<HzExam> examList = examService.list(examQueryWrapper);
        if(CollUtil.isNotEmpty(examList)){
            hzExamList.addAll(examList);
        }
        if(CollUtil.isNotEmpty(hzExamList)){
            List<ExamVo> examVoList = new ArrayList<>();
            for (HzExam hzExam:hzExamList) {
                ExamVo examVo = new ExamVo();
                BeanUtil.copyProperties(hzExam,examVo);
                examVoList.add(examVo);
            }
            ExamineeResposne examineeResposne = new ExamineeResposne();
            //examineeResposne.setExamVoList(examVoList);
            examineeResposne.setRecords(examVoList);
            return CommonResult.success(examineeResposne);
        }
        return CommonResult.success();
    }


    /**
     * 开始答题
     */
    @PostMapping(value = "/startAnswer")
    public CommonResult<ExamineeResposne> startanswer(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        Integer state = exam.getState();
        if(state == ExamStateEnum.NOTSTARTED.getCode() || state == ExamStateEnum.END.getCode()){
            return CommonResult.failed("此次考试未开始或已结束");
        }
        // 密码考试验证密码
        Integer auth = exam.getAuth();
        if(auth == 2){
            QueryWrapper<HzExamAuth> examAuthQueryWrapper = new QueryWrapper<>();
            examAuthQueryWrapper.lambda().eq(HzExamAuth::getExamId,examId);
            HzExamAuth examAuth = examAuthService.getOne(examAuthQueryWrapper);
            String password = examAuth.getValue();
            if(!examineeRequest.getPassword().equals(password)){
                return CommonResult.failed("考试密码错误");
            }
        }
        //查询考试记录
        QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,examId).eq(HzUserExam::getUserId,userId);
        HzUserExam userExam = userExamService.getOne(userExamQueryWrapper);
        QueryWrapper<HzUserExamInfo> userExamInfoQueryWrapper = new QueryWrapper<>();
        userExamInfoQueryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).eq(HzUserExamInfo::getUserId,userId);
        List<HzUserExamInfo> userExamInfoList = userExamInfoService.list(userExamInfoQueryWrapper);
        Integer timeLimit = exam.getTimeLimit();
        if(timeLimit == 1){
            //限时考试只能考一次
            if(userExam != null){
                if(CollUtil.isNotEmpty(userExamInfoList)){
                    HzUserExamInfo hzUserExamInfo = userExamInfoList.get(0);
                    Integer status = hzUserExamInfo.getStatus();
                    if(status == UserExamInfoEnum.EXAMING.getCode()){
                        Long id = hzUserExamInfo.getId();
                        ExamineeResposne examineeResposne = new ExamineeResposne();
                        examineeResposne.setUserExamInfoId(id);
                        return CommonResult.success(examineeResposne);
                    }else {
                        return CommonResult.failed("本次作答已结束");
                    }
                }else{
                    HzUserExamInfo hzUserExamInfo = new HzUserExamInfo();
                    hzUserExamInfo.setUserId(userId);
                    hzUserExamInfo.setExamId(examId);
                    hzUserExamInfo.setExamTime(LocalDateTime.now());
                    hzUserExamInfo.setStatus(UserExamInfoEnum.EXAMING.getCode());
                    userExamInfoService.save(hzUserExamInfo);
                    userExam.setTryCount(userExam.getTryCount()+1);
                    userExam.setLastExam(LocalDateTime.now());
                    userExamService.updateById(userExam);
                    Long id = hzUserExamInfo.getId();
                    ExamineeResposne examineeResposne = new ExamineeResposne();
                    examineeResposne.setUserExamInfoId(id);
                    return CommonResult.success(examineeResposne);
                }
            }else{
                userExam = new HzUserExam();
                userExam.setUserId(userId);
                userExam.setExamId(examId);
                userExam.setTryCount(1);
                userExam.setLastExam(LocalDateTime.now());
                userExamService.save(userExam);
                HzUserExamInfo hzUserExamInfo = new HzUserExamInfo();
                hzUserExamInfo.setUserId(userId);
                hzUserExamInfo.setExamId(examId);
                hzUserExamInfo.setExamTime(LocalDateTime.now());
                hzUserExamInfo.setStatus(UserExamInfoEnum.EXAMING.getCode());
                userExamInfoService.save(hzUserExamInfo);
                Long id = hzUserExamInfo.getId();
                ExamineeResposne examineeResposne = new ExamineeResposne();
                examineeResposne.setUserExamInfoId(id);
                return CommonResult.success(examineeResposne);
            }
        }else {
            //不限时考试
            if(userExam != null){
                //判断当前是否有正在进行考试
                QueryWrapper<HzUserExamInfo> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).eq(HzUserExamInfo::getUserId,userId)
                        .eq(HzUserExamInfo::getStatus,UserExamInfoEnum.EXAMING.getCode());
                HzUserExamInfo hzUserExamInfo = userExamInfoService.getOne(queryWrapper);
                if(hzUserExamInfo != null){
                    Long id = hzUserExamInfo.getId();
                    ExamineeResposne examineeResposne = new ExamineeResposne();
                    examineeResposne.setUserExamInfoId(id);
                    return CommonResult.success(examineeResposne);
                }else {
                    hzUserExamInfo = new HzUserExamInfo();
                    hzUserExamInfo.setUserId(userId);
                    hzUserExamInfo.setExamId(examId);
                    hzUserExamInfo.setExamTime(LocalDateTime.now());
                    hzUserExamInfo.setStatus(UserExamInfoEnum.EXAMING.getCode());
                    userExamInfoService.save(hzUserExamInfo);
                    userExam.setTryCount(userExam.getTryCount()+1);
                    userExam.setLastExam(LocalDateTime.now());
                    userExamService.updateById(userExam);
                    Long id = hzUserExamInfo.getId();
                    ExamineeResposne examineeResposne = new ExamineeResposne();
                    examineeResposne.setUserExamInfoId(id);
                    return CommonResult.success(examineeResposne);
                }
            }else{
                userExam = new HzUserExam();
                userExam.setUserId(userId);
                userExam.setExamId(examId);
                userExam.setTryCount(1);
                userExam.setLastExam(LocalDateTime.now());
                userExamService.save(userExam);
                HzUserExamInfo hzUserExamInfo = new HzUserExamInfo();
                hzUserExamInfo.setUserId(userId);
                hzUserExamInfo.setExamId(examId);
                hzUserExamInfo.setExamTime(LocalDateTime.now());
                hzUserExamInfo.setStatus(UserExamInfoEnum.EXAMING.getCode());
                userExamInfoService.save(hzUserExamInfo);
                Long id = hzUserExamInfo.getId();
                ExamineeResposne examineeResposne = new ExamineeResposne();
                examineeResposne.setUserExamInfoId(id);
                return CommonResult.success(examineeResposne);
            }
        }
    }

    /**
     * 获取试卷
     */
    @PostMapping(value = "/getExampaper")
    public CommonResult<ExamineeResposne> getexampaper(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam hzExam = examService.getById(examId);
        if(hzExam == null){
            return CommonResult.failed("未找到此次考试");
        }
        QueryWrapper<HzUserExamInfo> userExamInfoQueryWrapper = new QueryWrapper<>();
        userExamInfoQueryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).eq(HzUserExamInfo::getUserId,userId).
                eq(HzUserExamInfo::getStatus,UserExamInfoEnum.EXAMING.getCode());
        HzUserExamInfo hzUserExamInfo = userExamInfoService.getOne(userExamInfoQueryWrapper);
        if(hzUserExamInfo == null){
            return CommonResult.failed("考试详情为空");
        }
        Long userExamInfoId = hzUserExamInfo.getId();
        Integer timeLimit = hzExam.getTimeLimit();
        Integer totalTime = hzExam.getTotalTime();
        Long countDown = 0l;
        LocalDateTime now = LocalDateTime.now();
        if(timeLimit == 0){
            //不限时
            LocalDateTime examTime = hzUserExamInfo.getExamTime();
            LocalDateTime endtime = LocalDateTimeUtil.offset(examTime, totalTime, ChronoUnit.MINUTES);
            Duration between = LocalDateTimeUtil.between(now, endtime);
            countDown = between.toMillis();
        }else if(timeLimit == 1){
            //限时
            LocalDateTime actualStartTime = hzExam.getActualStartTime();
            //TODO 用户延时未添加
            LocalDateTime endtime = LocalDateTimeUtil.offset(actualStartTime, totalTime, ChronoUnit.MINUTES);
            Duration between = LocalDateTimeUtil.between(now, endtime);
            countDown = between.toMillis();
        }
        ExamineeResposne examineeResposne = new ExamineeResposne();
        examineeResposne.setTotalTime(countDown);
        examineeResposne.setActualStartTimeView(LocalDateTimeUtil.format(hzExam.getActualStartTime(), DatePattern.NORM_DATETIME_PATTERN));
        examineeResposne.setUserExamInfoId(userExamInfoId);
        QueryWrapper<HzExamPaper> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(HzExamPaper::getExamId,examId);
        HzExamPaper examPaper = examPaperService.getOne(queryWrapper);
        Long paperId = examPaper.getPaperId();
        examineeResposne.setPaperId(paperId);
        QueryWrapper<HzPaperQu> paperQuQueryWrapper = new QueryWrapper<>();
        paperQuQueryWrapper.lambda().select(HzPaperQu::getId,HzPaperQu::getPaperId,HzPaperQu::getTitle,HzPaperQu::getImageUrl,HzPaperQu::getType,
                HzPaperQu::getScore,HzPaperQu::getOption,HzPaperQu::getSort).eq(HzPaperQu::getPaperId,paperId);
        List<HzPaperQu> list = paperQuService.list(paperQuQueryWrapper);
        List<HzPaperQuVo> radioList = new ArrayList<>();
        List<HzPaperQuVo> multiList = new ArrayList<>();
        List<HzPaperQuVo> judgeList = new ArrayList<>();
        if(CollUtil.isNotEmpty(list)){
            //查找是否已答
            String useranswerkey = examId+"_"+userId+"_"+userExamInfoId;
            Map<String,String> useranswer_map = redisTemplate.opsForHash().entries(RedisConstant.USER_ANSWER_MAP + "_" + useranswerkey);
            for (HzPaperQu hzPaperQu:list){
                HzPaperQuVo hzPaperQuVo = new HzPaperQuVo();
                Long quId = hzPaperQu.getId();
                Integer type = hzPaperQu.getType();
                Integer sort = hzPaperQu.getSort();
                String answerkey = userId+"_"+paperId+"_"+quId+"_"+userExamInfoId;
                BeanUtil.copyProperties(hzPaperQu,hzPaperQuVo);
                String option = hzPaperQu.getOption();
                Map map = JSONObject.parseObject(option, Map.class);
                List<OptionVo> answerlist = new ArrayList<>();
                String answer = useranswer_map.get(answerkey);
                if(StrUtil.isNotBlank(answer)){
                    hzPaperQuVo.setAnswered(true);
                    answerlist = JSONUtil.toList(answer, OptionVo.class);
                }else {
                    String a = (String) map.get("A");
                    if(StrUtil.isNotBlank(a)){
                        OptionVo optionVo = new OptionVo();
                        optionVo.setId(UUID.randomUUID().toString());
                        optionVo.setAbc("A");
                        optionVo.setContent(a);
                        optionVo.setPaperId(paperId);
                        optionVo.setQuId(quId);
                        optionVo.setSort(sort);
                        answerlist.add(optionVo);
                    }
                    String b = (String) map.get("B");
                    if(StrUtil.isNotBlank(b)){
                        OptionVo optionVo = new OptionVo();
                        optionVo.setId(UUID.randomUUID().toString());
                        optionVo.setAbc("B");
                        optionVo.setContent(b);
                        optionVo.setPaperId(paperId);
                        optionVo.setQuId(quId);
                        optionVo.setSort(sort);
                        answerlist.add(optionVo);
                    }
                    String c = (String) map.get("C");
                    if(StrUtil.isNotBlank(c)){
                        OptionVo optionVo = new OptionVo();
                        optionVo.setId(UUID.randomUUID().toString());
                        optionVo.setAbc("C");
                        optionVo.setContent(c);
                        optionVo.setPaperId(paperId);
                        optionVo.setQuId(quId);
                        optionVo.setSort(sort);
                        answerlist.add(optionVo);
                    }
                    String d = (String) map.get("D");
                    if(StrUtil.isNotBlank(d)){
                        OptionVo optionVo = new OptionVo();
                        optionVo.setId(UUID.randomUUID().toString());
                        optionVo.setAbc("D");
                        optionVo.setContent(d);
                        optionVo.setPaperId(paperId);
                        optionVo.setQuId(quId);
                        optionVo.setSort(sort);
                        answerlist.add(optionVo);
                    }
                    String e = (String) map.get("E");
                    if(StrUtil.isNotBlank(e)){
                        OptionVo optionVo = new OptionVo();
                        optionVo.setId(UUID.randomUUID().toString());
                        optionVo.setAbc("E");
                        optionVo.setContent(e);
                        optionVo.setPaperId(paperId);
                        optionVo.setQuId(quId);
                        optionVo.setSort(sort);
                        answerlist.add(optionVo);
                    }
                    String f = (String) map.get("F");
                    if(StrUtil.isNotBlank(f)){
                        OptionVo optionVo = new OptionVo();
                        optionVo.setId(UUID.randomUUID().toString());
                        optionVo.setAbc("F");
                        optionVo.setContent(f);
                        optionVo.setPaperId(paperId);
                        optionVo.setQuId(quId);
                        optionVo.setSort(sort);
                        answerlist.add(optionVo);
                    }
                }
                hzPaperQuVo.setAnswerlist(answerlist);
                switch (type){
                    case 1:
                        radioList.add(hzPaperQuVo);
                        break;
                    case 2:
                        multiList.add(hzPaperQuVo);
                        break;
                    case 3:
                        judgeList.add(hzPaperQuVo);
                        break;
                }
            }

            radioList.sort((a,b)->Integer.compare(a.getSort(),b.getSort()));
            multiList.sort((a,b)->Integer.compare(a.getSort(),b.getSort()));
            judgeList.sort((a,b)->Integer.compare(a.getSort(),b.getSort()));
//            Map<Integer, List<HzPaperQu>> collect =
//                    list.stream().collect(Collectors.groupingBy(HzPaperQu::getType));
//            if(CollUtil.isNotEmpty(collect)){
//
//                examineeResposne.setRadioList(collect.get(ItemPoolEnum.RADIO.getCode()));
//                examineeResposne.setMultiList(collect.get(ItemPoolEnum.MULTI.getCode()));
//                examineeResposne.setJudgeList(collect.get(ItemPoolEnum.JUDGE.getCode()));
//                return CommonResult.success(examineeResposne);
//            }
        }
        examineeResposne.setRadioList(radioList);
        examineeResposne.setMultiList(multiList);
        examineeResposne.setJudgeList(judgeList);
        return CommonResult.success(examineeResposne);
    }

//    /**
//     * 获取试卷
//     */
//    @PostMapping(value = "/getExampaper")
//    public CommonResult<ExamineeResposne> getexampaper(@RequestBody ExamineeRequest examineeRequest){
//        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
//        Long userId = userDetails.getUserId();
//        Long examId = examineeRequest.getExamId();
//        if(examId == null){
//            return CommonResult.failed("id不能为空");
//        }
//        HzExam hzExam = examService.getById(examId);
//        if(hzExam == null){
//            return CommonResult.failed("未找到此次考试");
//        }
//        QueryWrapper<HzUserExamInfo> userExamInfoQueryWrapper = new QueryWrapper<>();
//        userExamInfoQueryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).eq(HzUserExamInfo::getUserId,userId).
//                eq(HzUserExamInfo::getStatus,UserExamInfoEnum.EXAMING.getCode());
//        HzUserExamInfo hzUserExamInfo = userExamInfoService.getOne(userExamInfoQueryWrapper);
//        if(hzUserExamInfo == null){
//            return CommonResult.failed("考试详情为空");
//        }
//        Long userExamInfoId = hzUserExamInfo.getId();
//        Integer timeLimit = hzExam.getTimeLimit();
//        Integer totalTime = hzExam.getTotalTime();
//        Long countDown = 0l;
//        LocalDateTime now = LocalDateTime.now();
//        if(timeLimit == 0){
//            //不限时
//            LocalDateTime examTime = hzUserExamInfo.getExamTime();
//            LocalDateTime endtime = LocalDateTimeUtil.offset(examTime, totalTime, ChronoUnit.MINUTES);
//            Duration between = LocalDateTimeUtil.between(now, endtime);
//            countDown = between.toMillis();
//        }else if(timeLimit == 1){
//            //限时
//            LocalDateTime actualStartTime = hzExam.getActualStartTime();
//            LocalDateTime endtime = LocalDateTimeUtil.offset(actualStartTime, totalTime, ChronoUnit.MINUTES);
//            Duration between = LocalDateTimeUtil.between(now, endtime);
//            countDown = between.toMillis();
//        }
//        ExamineeResposne examineeResposne = new ExamineeResposne();
//        examineeResposne.setTotalTime(countDown);
//        examineeResposne.setActualStartTimeView(LocalDateTimeUtil.format(hzExam.getActualStartTime(), DatePattern.NORM_DATETIME_PATTERN));
//        examineeResposne.setUserExamInfoId(userExamInfoId);
//        QueryWrapper<HzExamPaper> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().eq(HzExamPaper::getExamId,examId);
//        HzExamPaper examPaper = examPaperService.getOne(queryWrapper);
//        Long paperId = examPaper.getPaperId();
//        examineeResposne.setPaperId(paperId);
//        QueryWrapper<HzPaperQu> paperQuQueryWrapper = new QueryWrapper<>();
//        paperQuQueryWrapper.lambda().select(HzPaperQu::getId,HzPaperQu::getPaperId,HzPaperQu::getTitle,HzPaperQu::getImageUrl,HzPaperQu::getType,
//                HzPaperQu::getScore,HzPaperQu::getOption,HzPaperQu::getSort).eq(HzPaperQu::getPaperId,paperId);
//        List<HzPaperQu> list = paperQuService.list(paperQuQueryWrapper);
//        List<HzPaperQuVo> radioList = new ArrayList<>();
//        List<HzPaperQuVo> multiList = new ArrayList<>();
//        List<HzPaperQuVo> judgeList = new ArrayList<>();
//        if(CollUtil.isNotEmpty(list)){
//            //查找是否已答
//            String useranswerkey = examId+"_"+userId+"_"+userExamInfoId;
//            for (HzPaperQu hzPaperQu:list){
//                HzPaperQuVo hzPaperQuVo = new HzPaperQuVo();
//                Long quId = hzPaperQu.getId();
//                Integer type = hzPaperQu.getType();
//                Integer sort = hzPaperQu.getSort();
//                String answerkey = userId+"_"+paperId+"_"+quId+"_"+userExamInfoId;
//                BeanUtil.copyProperties(hzPaperQu,hzPaperQuVo);
//                String option = hzPaperQu.getOption();
//                Map map = JSONObject.parseObject(option, Map.class);
//                List<OptionVo> answerlist = new ArrayList<>();
//                String answer = (String) redisTemplate.opsForHash().get(RedisConstant.USER_ANSWER_MAP + "_" + useranswerkey, answerkey);
//                if(StrUtil.isNotBlank(answer)){
//                    hzPaperQuVo.setAnswered(true);
//                    answerlist = JSONUtil.toList(answer, OptionVo.class);
//                }else {
//                    String a = (String) map.get("A");
//                    if(StrUtil.isNotBlank(a)){
//                        OptionVo optionVo = new OptionVo();
//                        optionVo.setId(UUID.randomUUID().toString());
//                        optionVo.setAbc("A");
//                        optionVo.setContent(a);
//                        optionVo.setPaperId(paperId);
//                        optionVo.setQuId(quId);
//                        optionVo.setSort(sort);
//                        answerlist.add(optionVo);
//                    }
//                    String b = (String) map.get("B");
//                    if(StrUtil.isNotBlank(b)){
//                        OptionVo optionVo = new OptionVo();
//                        optionVo.setId(UUID.randomUUID().toString());
//                        optionVo.setAbc("B");
//                        optionVo.setContent(b);
//                        optionVo.setPaperId(paperId);
//                        optionVo.setQuId(quId);
//                        optionVo.setSort(sort);
//                        answerlist.add(optionVo);
//                    }
//                    String c = (String) map.get("C");
//                    if(StrUtil.isNotBlank(c)){
//                        OptionVo optionVo = new OptionVo();
//                        optionVo.setId(UUID.randomUUID().toString());
//                        optionVo.setAbc("C");
//                        optionVo.setContent(c);
//                        optionVo.setPaperId(paperId);
//                        optionVo.setQuId(quId);
//                        optionVo.setSort(sort);
//                        answerlist.add(optionVo);
//                    }
//                    String d = (String) map.get("D");
//                    if(StrUtil.isNotBlank(d)){
//                        OptionVo optionVo = new OptionVo();
//                        optionVo.setId(UUID.randomUUID().toString());
//                        optionVo.setAbc("D");
//                        optionVo.setContent(d);
//                        optionVo.setPaperId(paperId);
//                        optionVo.setQuId(quId);
//                        optionVo.setSort(sort);
//                        answerlist.add(optionVo);
//                    }
//                    String e = (String) map.get("E");
//                    if(StrUtil.isNotBlank(e)){
//                        OptionVo optionVo = new OptionVo();
//                        optionVo.setId(UUID.randomUUID().toString());
//                        optionVo.setAbc("E");
//                        optionVo.setContent(e);
//                        optionVo.setPaperId(paperId);
//                        optionVo.setQuId(quId);
//                        optionVo.setSort(sort);
//                        answerlist.add(optionVo);
//                    }
//                    String f = (String) map.get("F");
//                    if(StrUtil.isNotBlank(f)){
//                        OptionVo optionVo = new OptionVo();
//                        optionVo.setId(UUID.randomUUID().toString());
//                        optionVo.setAbc("F");
//                        optionVo.setContent(f);
//                        optionVo.setPaperId(paperId);
//                        optionVo.setQuId(quId);
//                        optionVo.setSort(sort);
//                        answerlist.add(optionVo);
//                    }
//                }
//                hzPaperQuVo.setAnswerlist(answerlist);
//                switch (type){
//                    case 1:
//                        radioList.add(hzPaperQuVo);
//                        break;
//                    case 2:
//                        multiList.add(hzPaperQuVo);
//                        break;
//                    case 3:
//                        judgeList.add(hzPaperQuVo);
//                        break;
//                }
//            }
//
//            radioList.sort((a,b)->Integer.compare(a.getSort(),b.getSort()));
//            multiList.sort((a,b)->Integer.compare(a.getSort(),b.getSort()));
//            judgeList.sort((a,b)->Integer.compare(a.getSort(),b.getSort()));
////            Map<Integer, List<HzPaperQu>> collect =
////                    list.stream().collect(Collectors.groupingBy(HzPaperQu::getType));
////            if(CollUtil.isNotEmpty(collect)){
////
////                examineeResposne.setRadioList(collect.get(ItemPoolEnum.RADIO.getCode()));
////                examineeResposne.setMultiList(collect.get(ItemPoolEnum.MULTI.getCode()));
////                examineeResposne.setJudgeList(collect.get(ItemPoolEnum.JUDGE.getCode()));
////                return CommonResult.success(examineeResposne);
////            }
//        }
//        examineeResposne.setRadioList(radioList);
//        examineeResposne.setMultiList(multiList);
//        examineeResposne.setJudgeList(judgeList);
//        return CommonResult.success(examineeResposne);
//    }

    /**
     * 保存答题
     */
    @PostMapping(value = "/saveAnswer")
    public CommonResult<ExamineeResposne> saveAnswer(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("考试ID为空");
        }
        Long paperId = examineeRequest.getPaperId();
        if(paperId == null){
            return CommonResult.failed("试卷ID为空");
        }
        Long quId = examineeRequest.getQuId();
        if(quId == null){
            return CommonResult.failed("问题ID为空");
        }
        Long userExamInfoId = examineeRequest.getUserExamInfoId();
        if(userExamInfoId == null){
            return CommonResult.failed("考试详情ID为空");
        }
        List<OptionVo> answerlist = examineeRequest.getAnswerlist();
        if(CollUtil.isNotEmpty(answerlist)){
            String useranswerkey = examId+"_"+userId+"_"+userExamInfoId;
            String answerkey = userId+"_"+paperId+"_"+quId+"_"+userExamInfoId;
            String answer = JSONUtil.toJsonStr(answerlist);
            redisTemplate.opsForHash().put(RedisConstant.USER_ANSWER_MAP+"_"+useranswerkey,answerkey,answer);
            redisTemplate.expire(RedisConstant.USER_ANSWER_MAP+"_"+useranswerkey,30, TimeUnit.DAYS);
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 读取答题(单个)
     */
    @PostMapping(value = "/getAnswer")
    public CommonResult<ExamineeResposne> getAnswer(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("考试ID为空");
        }
        Long paperId = examineeRequest.getPaperId();
        if(paperId == null){
            return CommonResult.failed("试卷ID为空");
        }
        Long quId = examineeRequest.getQuId();
        if(quId == null){
            return CommonResult.failed("问题ID为空");
        }
        Long userExamInfoId = examineeRequest.getUserExamInfoId();
        if(userExamInfoId == null){
            return CommonResult.failed("考试详情ID为空");
        }
        ExamineeResposne examineeResposne = new ExamineeResposne();
        String useranswerkey = examId+"_"+userId+"_"+userExamInfoId;
        String answerkey = userId+"_"+paperId+"_"+quId+"_"+userExamInfoId;
        String answer = (String) redisTemplate.opsForHash().get(RedisConstant.USER_ANSWER_MAP + "_" + useranswerkey, answerkey);
        if(StrUtil.isNotBlank(answer)){
            List<OptionVo> answerlist = JSONUtil.toList(answer, OptionVo.class);
            examineeResposne.setAnswerlist(answerlist);
        }
        return CommonResult.success(examineeResposne);
    }


    /**
     * 交卷
     */
    @PostMapping(value = "/paperSubmitted")
    public CommonResult<ExamineeResposne> paperSubmitted(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到考试");
        }
        Long userExamInfoId = examineeRequest.getUserExamInfoId();
        if(userExamInfoId == null){
            return CommonResult.failed("本场考试id不能为空");
        }
        HzUserExamInfo userExamInfo = userExamInfoService.getById(userExamInfoId);
        if(userExamInfo == null){
            return CommonResult.failed("未找到本场考试");
        }
        Integer status = userExamInfo.getStatus();
        ExamineeResposne examineeResposne = new ExamineeResposne();
        if(status != UserExamInfoEnum.EXAMING.getCode()){
            //return CommonResult.failed("试卷已经提交，无法重复提交");
            examineeResposne.setResubmit(true);
            return CommonResult.success(examineeResposne,"试卷已经提交，无法重复提交");
        }
        Long paperId = examineeRequest.getPaperId();
        if(paperId == null){
            return CommonResult.failed("考卷不能为空");
        }
        examineeResposne.setThank(exam.getThank());
        Integer state = exam.getState();
        Integer timeLimit = exam.getTimeLimit();
        //查看是否有延时设置
        QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,examId).eq(HzUserExam::getUserId,userId);
        HzUserExam userExam = userExamService.getOne(userExamQueryWrapper);
        Integer delay = userExam.getDelay();
        if(state == ExamStateEnum.END.getCode()){
            //考试结束
            if(timeLimit == 1){
                //限时考试
                if(delay != 0){
                    //延时清除
                    userExam.setDelay(0);
                    userExamService.updateById(userExam);
                    LocalDateTime actualStartTime = exam.getActualStartTime();
                    Integer totalTime = exam.getTotalTime();
                    Integer offset =  totalTime+delay;
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime end = LocalDateTimeUtil.offset(actualStartTime, offset, ChronoUnit.MINUTES);
                    if(now.isBefore(end)){
                        //在延时期限内可以交卷
                        List<UsePaperAssist> usePaperAssistList = examineeRequest.getUsePaperAssistList();
                        UserExamPaper userExamPaper = new UserExamPaper();
                        userExamPaper.setExamId(examId);
                        userExamPaper.setPaperId(paperId);
                        userExamPaper.setUserExamInfoId(userExamInfoId);
                        userExamPaper.setUserId(userId);
                        userExamPaper.setUsePaperList(usePaperAssistList);
                        try {
                            rabbitSender.sendTopic(userExamPaper);
                            //变更用时
                            LocalDateTime examTime = userExamInfo.getExamTime();
                            Duration between = LocalDateTimeUtil.between(examTime, now);
                            userExamInfo.setUseTime((int)between.toMinutes());
                            //变更本场考试状态
                            userExamInfo.setStatus(UserExamInfoEnum.CORRECT.getCode());
                            userExamInfoService.updateById(userExamInfo);
                            return CommonResult.success(examineeResposne);
                        }catch (Exception e){
                            return CommonResult.failed("交卷失败");
                        }
                    }else{
                        //延时未交卷
                        userExamInfo.setId(userExamInfoId);
                        userExamInfo.setStatus(UserExamInfoEnum.NOTPAPER.getCode());
                        userExamInfoService.updateById(userExamInfo);
                        return CommonResult.failed("考试已经结束禁止交卷");
                    }
                }else {
                    return CommonResult.failed("考试已经结束禁止交卷");
                }
            }else {
                return CommonResult.failed("考试已经结束禁止交卷");
            }
        }else {
            //正常交卷
            List<UsePaperAssist> usePaperAssistList = examineeRequest.getUsePaperAssistList();
            UserExamPaper userExamPaper = new UserExamPaper();
            userExamPaper.setExamId(examId);
            userExamPaper.setPaperId(paperId);
            userExamPaper.setUserExamInfoId(userExamInfoId);
            userExamPaper.setUserId(userId);
            userExamPaper.setUsePaperList(usePaperAssistList);
            try {
                rabbitSender.sendTopic(userExamPaper);
                //变更用时
                LocalDateTime examTime = userExamInfo.getExamTime();
                LocalDateTime now = LocalDateTime.now();
                Duration between = LocalDateTimeUtil.between(examTime, now);
                userExamInfo.setUseTime((int)between.toMinutes());
                //变更本场考试状态
                userExamInfo.setStatus(UserExamInfoEnum.CORRECT.getCode());
                userExamInfoService.updateById(userExamInfo);
                if(delay !=0 ){
                    //延时清除
                    userExam.setDelay(0);
                    userExamService.updateById(userExam);
                }
                //清除缓存答案
                String useranswerkey = examId+"_"+userId+"_"+userExamInfoId;
                redisTemplate.delete(RedisConstant.USER_ANSWER_MAP+"_"+useranswerkey);
                return CommonResult.success(examineeResposne);
            }catch (Exception e){
                e.printStackTrace();
                return CommonResult.failed("交卷失败");
            }
        }
    }

    /**
     * 查看参加的考试列表
     */
    @PostMapping(value = "/viewExamList")
    public CommonResult<ExamineeResposne> viewExamInfoList(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        Integer pageNo = examineeRequest.getPageNo();
        Integer pageSize = examineeRequest.getPageSize();
        Page<UserExamVo> page = new Page<>(pageNo,pageSize);
        QueryWrapper<UserExamVo> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.eq("user_id",userId);
        IPage<UserExamVo> examPage = userExamService.getExamPage(page, userExamQueryWrapper);
        long total = examPage.getTotal();
        long pages = examPage.getPages();
        ExamineeResposne examineeResposne = new ExamineeResposne();
        examineeResposne.setTotalCount(total);
        examineeResposne.setTotalPages(pages);
        List<UserExamVo> records = examPage.getRecords();
        if(CollUtil.isNotEmpty(records)){
            examineeResposne.setRecords(records);
        }
        return CommonResult.success(examineeResposne);
    }

    /**
     * 查看考试所有场次
     */
    @PostMapping(value = "/viewExaminfoList")
    public CommonResult<ExamineeResposne> viewExaminfoList(@RequestBody ExamineeRequest examineeRequest){
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        QueryWrapper<HzUserExamInfo> userExamInfoQueryWrapper = new QueryWrapper<>();
        userExamInfoQueryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).eq(HzUserExamInfo::getUserId,userId);
        List<HzUserExamInfo> list = userExamInfoService.list(userExamInfoQueryWrapper);
        if(CollUtil.isNotEmpty(list)) {
            List<UserExamInfoVo> userExamInfoVoList = new ArrayList<>();
            for (HzUserExamInfo userExamInfo : list) {
                UserExamInfoVo userExamInfoVo = new UserExamInfoVo();
                BeanUtil.copyProperties(userExamInfo, userExamInfoVo);
                userExamInfoVoList.add(userExamInfoVo);
            }
            ExamineeResposne examineeResposne = new ExamineeResposne();
            examineeResposne.setUserExamInfoVoList(userExamInfoVoList);
            return CommonResult.success(examineeResposne);
        }
        return CommonResult.success();
    }

    /**
     * 查看考卷
     */
    @PostMapping(value = "/viewPaper")
    public CommonResult<ExamineeResposne> viewPaper(@RequestBody ExamineeRequest examineeRequest){
        Long userExamInfoId = examineeRequest.getUserExamInfoId();
        if(userExamInfoId == null){
            return CommonResult.failed("id不能为空");
        }
        HzUserExamInfo userExamInfo = userExamInfoService.getById(userExamInfoId);
        if(userExamInfo == null){
            return CommonResult.failed("本场考试不存在");
        }
        Integer status = userExamInfo.getStatus();
        if(status != UserExamInfoEnum.ENDEXAM.getCode()){
            return CommonResult.failed("本场考试状态异常不可查看详情");
        }
        QueryWrapper<HzUserPaper> userPaperQueryWrapper = new QueryWrapper<>();
        userPaperQueryWrapper.lambda().eq(HzUserPaper::getExamInfoId,userExamInfoId);
        List<HzUserPaper> list = userPaperService.list(userPaperQueryWrapper);
        if(CollUtil.isNotEmpty(list)){
            ExamineeResposne examineeResposne = new ExamineeResposne();
            HzUserPaper userPaper = list.get(0);
            Long paperId = userPaper.getPaperId();
            //获取试卷
            QueryWrapper<HzPaperQu> paperQuQueryWrapper = new QueryWrapper<>();
            paperQuQueryWrapper.lambda().eq(HzPaperQu::getPaperId,paperId);
            List<HzPaperQu> paperQuList = paperQuService.list(paperQuQueryWrapper);
            if (CollUtil.isNotEmpty(paperQuList)) {
                List<UserPaperVo> userPaperVoList = new ArrayList<>();
                for (HzPaperQu hzPaperQu:paperQuList) {
                    Long id = hzPaperQu.getId();
                    UserPaperVo userPaperVo = new UserPaperVo();
                    BeanUtil.copyProperties(hzPaperQu,userPaperVo);
                    //查找考生答题
                    Optional<HzUserPaper> any = list.stream().filter(u -> u.getQuId().equals(id)).findAny();
                    if(any.isPresent()){
                        //存在
                        HzUserPaper userPaper1 = any.get();
                        String answer = userPaper1.getAnswer();
                        Integer isRight = userPaper1.getIsRight();
                        userPaperVo.setAnswer(answer);
                        userPaperVo.setIsRight(isRight);
                    }else{
                        userPaperVo.setAnswer("未作答");
                        userPaperVo.setIsRight(0);
                    }
                    userPaperVoList.add(userPaperVo);
                }

                Map<Integer, List<UserPaperVo>> collect =
                        userPaperVoList.stream().collect(Collectors.groupingBy(UserPaperVo::getType));
                if(CollUtil.isNotEmpty(collect)){
                    examineeResposne.setUserRadioList(collect.get(ItemPoolEnum.RADIO.getCode()));
                    examineeResposne.setUserMultiList(collect.get(ItemPoolEnum.MULTI.getCode()));
                    examineeResposne.setUserJudgeList(collect.get(ItemPoolEnum.JUDGE.getCode()));
                }
            }
            return CommonResult.success(examineeResposne);
        }
        return CommonResult.failed();
    }

    /**
     * 查看错题列表
     */
    @PostMapping(value = "/viewBook")
    public CommonResult<ExamineeResposne> viewBook(@RequestBody ExamineeRequest examineeRequest){
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        Integer pageNo = examineeRequest.getPageNo();
        Integer pageSize = examineeRequest.getPageSize();
        Page<HzUserBook> page = new Page<>(pageNo,pageSize);
        QueryWrapper<HzUserBook> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(HzUserBook::getExamId,examId);
        Page<HzUserBook> userBookPage = userBookService.page(page, queryWrapper);
        long total = userBookPage.getTotal();
        long pages = userBookPage.getPages();
        List<HzUserBook> records = userBookPage.getRecords();
        ExamineeResposne examineeResposne = new ExamineeResposne();
        examineeResposne.setTotalPages(pages);
        examineeResposne.setTotalCount(total);
        if(CollUtil.isNotEmpty(records)){
            List<UserBookVo> userBookVoList = new ArrayList<>();
            for (HzUserBook userBook:records) {
                UserBookVo userBookVo = new UserBookVo();
                BeanUtil.copyProperties(userBook,userBookVo);
                userBookVoList.add(userBookVo);
            }
            examineeResposne.setUserBookVoList(userBookVoList);
        }
        return CommonResult.success(examineeResposne);
    }

    /**
     * 查看错题详情
     */
    @PostMapping(value = "/viewBookInfo")
    public CommonResult<ExamineeResposne> viewBookInfo(@RequestBody ExamineeRequest examineeRequest){
        Long quId = examineeRequest.getQuId();
        if(quId == null){
            return CommonResult.failed("问题id不能为空");
        }
        HzPaperQu paperQu = paperQuService.getById(quId);
        Long itemPoolId = paperQu.getItemPoolId();
        Integer itemPoolType = paperQu.getItemPoolType();
        ExamineeResposne examineeResposne = new ExamineeResposne();
        switch (itemPoolType){
            case 0:
                //公共题库
                HzItemPool itemPool = itemPoolService.getById(itemPoolId);
                if(itemPool != null){
                    ItemPoolVo itemPoolVo = new ItemPoolVo();
                    BeanUtil.copyProperties(itemPool,itemPoolVo);
                    examineeResposne.setItemPoolVo(itemPoolVo);
                }
                break;
            case 1:
                //自有题库
                HzItemPoolCustom itemPoolCustom = itemPoolCustomService.getById(itemPoolId);
                if(itemPoolCustom != null){
                    ItemPoolVo itemPoolVo = new ItemPoolVo();
                    BeanUtil.copyProperties(itemPoolCustom,itemPoolVo);
                    examineeResposne.setItemPoolVo(itemPoolVo);
                }
                break;
            default:
                break;
        }
        return CommonResult.success(examineeResposne);
    }


    /**
     * 获取考试详情
     */
    @PostMapping(value = "/viewExamInfo")
    public CommonResult<ExamineeResposne> viewExamInfo(@RequestBody ExamineeRequest examineeRequest){
        Long examId = examineeRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        ExamineeResposne examineeResposne = new ExamineeResposne();
        if(exam != null){
            ExamVo examVo = new ExamVo();
            BeanUtil.copyProperties(exam,examVo);
            examineeResposne.setExamVo(examVo);
        }
        return CommonResult.success(examineeResposne);
    }

    /**
     * 获取用户所有参加考试信息
     */
    @PostMapping(value = "/viewUserExamInfoAll")
    public CommonResult<ExamineeResposne> viewUserExamInfoAll(@RequestBody ExamineeRequest examineeRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        QueryWrapper<HzUserExamInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(HzUserExamInfo::getUserId,userId);
        List<UserExamInfoVo> userExamInfoAll = userExamInfoService.getUserExamInfoAll(queryWrapper);
        ExamineeResposne examineeResposne = new ExamineeResposne();
        if(CollUtil.isNotEmpty(userExamInfoAll)){
            examineeResposne.setUserExamInfoVoList(userExamInfoAll);
        }
        return CommonResult.success(examineeResposne);
    }

}
