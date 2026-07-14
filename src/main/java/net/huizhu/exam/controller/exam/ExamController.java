package net.huizhu.exam.controller.exam;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.enums.ExamStateEnum;
import net.huizhu.exam.common.enums.ItemPoolEnum;
import net.huizhu.exam.common.enums.UserExamInfoEnum;
import net.huizhu.exam.controller.exam.assist.ItemConfigAssist;
import net.huizhu.exam.controller.exam.dto.ExamRequest;
import net.huizhu.exam.controller.exam.dto.ExamResponse;
import net.huizhu.exam.controller.exam.vo.ExamVo;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.controller.examinee.dto.ExamineeResposne;
import net.huizhu.exam.controller.examinee.vo.UserPaperVo;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.*;
import net.huizhu.exam.job.model.Job;
import net.huizhu.exam.job.service.RedisDelayQueueService;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/exam")
public class ExamController {

    @Autowired
    private IHzExamService examService;
    @Autowired
    private IHzExamAuthService examAuthService;
    @Autowired
    private ISysGroupService sysGroupService;
    @Autowired
    private IHzUserExamService userExamService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private IHzExamPaperService examPaperService;
    @Autowired
    private IHzPaperQuService paperQuService;
    @Autowired
    private RedisDelayQueueService redisDelayQueueService;
    @Autowired
    private IHzUserExamInfoService userExamInfoService;
    @Autowired
    private IHzUserPaperService userPaperService;
    @Autowired
    private IHzPaperRuleService paperRuleService;

    /**
     * 创建考试
     */
    @PostMapping(value = "/create")
    public CommonResult<ExamResponse> create(@RequestBody ExamRequest examRequest){
        String title = examRequest.getTitle();
        if(StrUtil.isBlank(title)){
            return CommonResult.failed("考试名称不能为空");
        }
        String content = examRequest.getContent();
        if(StrUtil.isBlank(content)){
            return CommonResult.failed("考试描述不能为空");
        }
        Integer type = examRequest.getType();
        Integer timeLimit = examRequest.getTimeLimit();

        Double totalScore = examRequest.getTotalScore();
        if(NumberUtil.compare(totalScore,0.00) == 0 ||
                NumberUtil.compare(totalScore,0) == -1){
            return CommonResult.failed("考试总分不能为0或负数");
        }
        Integer totalTime = examRequest.getTotalTime();
        if(NumberUtil.compare(totalTime,0) == 0){
            return CommonResult.failed("考试时长不能为空");
        }
        Double qualifyScore = examRequest.getQualifyScore();
        if(NumberUtil.compare(qualifyScore,0.00) == 0 ||
                NumberUtil.compare(qualifyScore,0.00) == -1 ){
            return CommonResult.failed("考试及格分不能为0或负数");
        }
        Integer result = examRequest.getResult();
        String note = examRequest.getNote();
        String thank = examRequest.getThank();
        Integer auth = examRequest.getAuth();
        List<String> authvalues = examRequest.getValues();

        List<ItemConfigAssist> itemConfigAssistList = examRequest.getItemConfigAssistList();
        if(CollUtil.isEmpty(itemConfigAssistList)){
            return CommonResult.failed("题库未设置");
        }
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String institutionId = userDetails.getInstitutionId();
        String institutionName = userDetails.getInstitutionName();
        Long userId = userDetails.getUserId();

        HzExam hzExam = new HzExam();
        hzExam.setInstitutionId(institutionId);
        hzExam.setInstitutionName(institutionName);
        hzExam.setTitle(title);
        hzExam.setContent(content);
        hzExam.setType(type);
        hzExam.setState(ExamStateEnum.NOTSTARTED.getCode());
        hzExam.setTimeLimit(timeLimit);
        if(NumberUtil.compare(timeLimit,1) == 0){
            String startTime = examRequest.getStartTime();
            LocalDateTime start = LocalDateTimeUtil.of(DateUtil.parse(startTime));
            String endTime = examRequest.getEndTime();
            LocalDateTime end = LocalDateTimeUtil.of(DateUtil.parse(endTime));
            hzExam.setStartTime(start);
            hzExam.setEndTime(end);
        }
        hzExam.setCreateTime(LocalDateTime.now());
        hzExam.setTotalScore(totalScore);
        hzExam.setTotalTime(totalTime);
        hzExam.setQualifyScore(qualifyScore);
        hzExam.setResult(result);
        hzExam.setNote(note);
        hzExam.setThank(thank);
        hzExam.setAuth(auth);

        Boolean flag = examService.create(userId,hzExam, authvalues, itemConfigAssistList);
        if(flag){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }


    /**
     * 编辑考试
     */
    @PostMapping(value = "/edit")
    public CommonResult<ExamResponse> edit(@RequestBody ExamRequest examRequest){
        Long id = examRequest.getId();
        QueryWrapper<HzExam> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(HzExam::getId,id);
        HzExam exam = examService.getOne(queryWrapper);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        if(exam.getState() != ExamStateEnum.NOTSTARTED.getCode()){
            return CommonResult.failed("本次考试正在进行或以结束");
        }
        String title = examRequest.getTitle();
        if(StrUtil.isBlank(title)){
            return CommonResult.failed("考试名称不能为空");
        }
        String content = examRequest.getContent();
        if(StrUtil.isBlank(content)){
            return CommonResult.failed("考试描述不能为空");
        }
        Integer type = examRequest.getType();
        Integer timeLimit = examRequest.getTimeLimit();

        Double totalScore = examRequest.getTotalScore();
        if(NumberUtil.compare(totalScore,0.00) == 0 ||
                NumberUtil.compare(totalScore,0) == -1){
            return CommonResult.failed("考试总分不能为0或负数");
        }
        Integer totalTime = examRequest.getTotalTime();
        if(NumberUtil.compare(totalTime,0) == 0){
            return CommonResult.failed("考试时长不能为空");
        }
        Double qualifyScore = examRequest.getQualifyScore();
        if(NumberUtil.compare(qualifyScore,0.00) == 0 ||
                NumberUtil.compare(qualifyScore,0.00) == -1 ){
            return CommonResult.failed("考试及格分不能为0或负数");
        }
        Integer result = examRequest.getResult();
        String note = examRequest.getNote();
        String thank = examRequest.getThank();
        Integer auth = examRequest.getAuth();
        List<String> authvalues = examRequest.getValues();

        List<ItemConfigAssist> itemConfigAssistList = examRequest.getItemConfigAssistList();
        if(CollUtil.isEmpty(itemConfigAssistList)){
            return CommonResult.failed("题库未设置");
        }

        HzExam hzExam = new HzExam();
        hzExam.setId(exam.getId());
        hzExam.setTitle(title);
        hzExam.setContent(content);
        hzExam.setType(type);
        hzExam.setTimeLimit(timeLimit);
        if(NumberUtil.compare(timeLimit,1) == 0){
            String startTime = examRequest.getStartTime();
            LocalDateTime start = LocalDateTimeUtil.of(DateUtil.parse(startTime));
            String endTime = examRequest.getEndTime();
            LocalDateTime end = LocalDateTimeUtil.of(DateUtil.parse(endTime));
            hzExam.setStartTime(start);
            hzExam.setEndTime(end);
        }
        hzExam.setTotalScore(totalScore);
        hzExam.setTotalTime(totalTime);
        hzExam.setQualifyScore(qualifyScore);
        hzExam.setResult(result);
        hzExam.setNote(note);
        hzExam.setThank(thank);
        hzExam.setAuth(auth);

        Boolean flag = examService.update(hzExam,exam,authvalues, itemConfigAssistList);
        if(flag){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 考试列表
     */
    @PostMapping(value = "/list")
    public CommonResult<ExamResponse> list(@RequestBody ExamRequest examRequest){
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String institutionId = userDetails.getInstitutionId();
        Integer pageNo = examRequest.getPageNo();
        Integer pageSize = examRequest.getPageSize();
        Integer auth = examRequest.getAuth();
        String startTime = examRequest.getStartTime();
        String endTime = examRequest.getEndTime();
        String title = examRequest.getTitle();
        Page<HzExam> page = new Page<>(pageNo,pageSize);
        QueryWrapper<HzExam> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(HzExam::getInstitutionId,institutionId);
        if(StrUtil.isNotBlank(title)){
            queryWrapper.lambda().like(HzExam::getTitle,title);
        }
        if(auth != null){
            queryWrapper.lambda().eq(HzExam::getAuth,auth);
        }
        if(StrUtil.isNotBlank(startTime)){
            LocalDateTime start = LocalDateTimeUtil.parse(startTime, DatePattern.NORM_DATETIME_PATTERN);
            queryWrapper.lambda().ge(HzExam::getStartTime,LocalDateTimeUtil.beginOfDay(start));
        }
        if(StrUtil.isNotBlank(endTime)){
            LocalDateTime end = LocalDateTimeUtil.parse(endTime,DatePattern.NORM_DATETIME_PATTERN);
            queryWrapper.lambda().le(HzExam::getEndTime,LocalDateTimeUtil.endOfDay(end));
        }
        IPage<HzExam> examPage = examService.getExamPage(page, queryWrapper);
        long total = examPage.getTotal();
        long pages = examPage.getPages();
        List<HzExam> records = examPage.getRecords();
        ExamResponse examResponse = new ExamResponse();
        examResponse.setTotalCount(total);
        examResponse.setTotalPages(pages);
        if(CollUtil.isNotEmpty(records)){
            List<ExamVo> examVoList = new ArrayList<>();
            for (HzExam exam:records) {
                Long paperId = exam.getPaperId();
                QueryWrapper<HzPaperQu> quQueryWrapper = new QueryWrapper<>();
                quQueryWrapper.lambda().eq(HzPaperQu::getPaperId,paperId);
                int count = paperQuService.count(quQueryWrapper);
                ExamVo examVo = new ExamVo();
                BeanUtil.copyProperties(exam,examVo);
                if(count > 0){
                    examVo.setPaperExist(true);
                }
                examVoList.add(examVo);
            }
            examResponse.setExamVoList(examVoList);

        }
        return CommonResult.success(examResponse);
    }

    /**
     * 考试详细信息
     */
    @PostMapping(value = "/info")
    public CommonResult<ExamResponse> info(@RequestBody ExamRequest examRequest){
        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        ExamResponse examResponse = new ExamResponse();
        ExamVo examVo = new ExamVo();
        BeanUtil.copyProperties(exam,examVo);
        Integer auth = exam.getAuth();
        if (auth == 1){
            QueryWrapper<HzExamAuth> examAuthQueryWrapper = new QueryWrapper<>();
            examAuthQueryWrapper.lambda().eq(HzExamAuth::getExamId,examId);
            List<HzExamAuth> list = examAuthService.list(examAuthQueryWrapper);
            List<Integer> groupIds = list.stream().map(HzExamAuth::getValue).map(Integer::parseInt).collect(Collectors.toList());
            List<SysGroup> sysGroups = sysGroupService.listByIds(groupIds);
            examVo.setSysGroupList(sysGroups);
        }else if(auth == 2){
            QueryWrapper<HzExamAuth> examAuthQueryWrapper = new QueryWrapper<>();
            examAuthQueryWrapper.lambda().eq(HzExamAuth::getExamId,examId);
            HzExamAuth examAuth = examAuthService.getOne(examAuthQueryWrapper);
            examVo.setPassword(examAuth.getValue());
        }
        QueryWrapper<HzExamPaper> hzExamPaperQueryWrapper = new QueryWrapper<>();
        hzExamPaperQueryWrapper.lambda().eq(HzExamPaper::getExamId,examId);
        HzExamPaper examPaper = examPaperService.getOne(hzExamPaperQueryWrapper);
        if(examPaper != null){
            Long paperId = examPaper.getPaperId();
            QueryWrapper<HzPaperRule> paperRuleQueryWrapper = new QueryWrapper<>();
            paperRuleQueryWrapper.lambda().eq(HzPaperRule::getPaperId,paperId);
            List<HzPaperRule> list = paperRuleService.list(paperRuleQueryWrapper);
            if(CollUtil.isNotEmpty(list)){
                examVo.setPaperRuleList(list);
            }else {
                examVo.setPaperRuleList(new ArrayList<>());
            }
        }
        examResponse.setExamVo(examVo);
        return CommonResult.success(examResponse);
    }


    /**
     * 删除考试
     */
    @PostMapping(value = "/delete")
    public CommonResult<ExamResponse> delete(@RequestBody ExamRequest examRequest){

        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        Integer state = exam.getState();
        if(state != ExamStateEnum.NOTSTARTED.getCode()){
            return CommonResult.failed("考试正在进行或以结束不可编辑/删除");
        }
        Boolean delete = examService.delete(exam);
        if(delete){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 延迟考试(全部)
     */
    @PostMapping(value = "/delayAll")
    public CommonResult<ExamResponse> delayAll(@RequestBody ExamRequest examRequest){

        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        Integer state = exam.getState();
        Integer timeLimit = exam.getTimeLimit();
        if(state != ExamStateEnum.STARTING.getCode()){
            return CommonResult.failed("此次考试以结束或未开始无法延迟");
        }
        if(timeLimit == 0){
            return CommonResult.failed("不限时考试不支持延迟功能");
        }
        Integer delay = examRequest.getDelay();
        UpdateWrapper<HzUserExam> userExamUpdateWrapper = new UpdateWrapper<>();
        userExamUpdateWrapper.lambda().eq(HzUserExam::getExamId,examId).set(HzUserExam::getDelay,delay);
        int count = userExamService.count(userExamUpdateWrapper);
        if(count <= 0){
            return CommonResult.failed("本场未有人参加无法设置延迟");
        }
        boolean update = userExamService.update(userExamUpdateWrapper);
        if(update){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 延迟考试(单个)
     */
    @PostMapping(value = "/delay")
    public CommonResult<ExamResponse> delay(@RequestBody ExamRequest examRequest){
        Long examId = examRequest.getExamId();
        Long userId = examRequest.getUserId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        Integer state = exam.getState();
        Integer timeLimit = exam.getTimeLimit();
        if(state != ExamStateEnum.STARTING.getCode()){
            return CommonResult.failed("此次考试以结束或未开始无法延迟");
        }
        if(timeLimit == 0){
            return CommonResult.failed("不限时考试不支持延迟功能");
        }
        Integer delay = examRequest.getDelay();
        UpdateWrapper<HzUserExam> userExamUpdateWrapper = new UpdateWrapper<>();
        userExamUpdateWrapper.lambda().eq(HzUserExam::getExamId,examId).eq(HzUserExam::getUserId,userId).set(HzUserExam::getDelay,delay);
        boolean update = userExamService.update(userExamUpdateWrapper);
        if(update){
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 考试概览
     */
    @PostMapping(value = "/examOverview")
    public CommonResult<ExamResponse> examOverview(@RequestBody ExamRequest examRequest){

        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        Integer pageNo = examRequest.getPageNo();
        Integer pageSize = examRequest.getPageSize();
        Page<UserExamVo> page = new Page<>(pageNo,pageSize);
        QueryWrapper<UserExamVo> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.eq("exam_id",examId);
        IPage<UserExamVo> userExamPage = userExamService.getUserExamPage(page, userExamQueryWrapper);
        long total = userExamPage.getTotal();
        long pages = userExamPage.getPages();
        List<UserExamVo> records = userExamPage.getRecords();
        ExamResponse examResponse = new ExamResponse();
        examResponse.setTotalPages(pages);
        examResponse.setTotalCount(total);
        if(CollUtil.isNotEmpty(records)){
            examResponse.setUserExamVoList(records);
        }
        return CommonResult.success(examResponse);
    }

    /**
     * 开始考试
     */
    @PostMapping(value = "/startExam")
    public CommonResult<ExamResponse> startExam(@RequestBody ExamRequest examRequest){
        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        Integer state = exam.getState();
        if(state != ExamStateEnum.NOTSTARTED.getCode()){
            return CommonResult.failed("此次考试已经开始或已经结束");
        }
        LocalDateTime now = LocalDateTime.now();
        exam.setActualStartTime(LocalDateTime.now());
        //读取试卷答案至缓存
        QueryWrapper<HzExamPaper> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(HzExamPaper::getExamId,examId);
        HzExamPaper examPaper = examPaperService.getOne(queryWrapper);
        if(examPaper != null){
            Long paperId = examPaper.getPaperId();
            QueryWrapper<HzPaperQu> quQueryWrapper = new QueryWrapper<>();
            quQueryWrapper.lambda().eq(HzPaperQu::getPaperId,paperId);
            List<HzPaperQu> list = paperQuService.list(quQueryWrapper);
            if(CollUtil.isNotEmpty(list)){
                Map<String,String> examAnswerMap = new HashMap<>();
                for (HzPaperQu paperQu:list) {
                    Long id = paperQu.getId();
                    String correctAnswer = paperQu.getCorrectAnswer();
                    String score = String.valueOf(paperQu.getScore());
                    String key = examId+"_"+paperId+"_"+id;
                    examAnswerMap.put(key,correctAnswer+"#"+score);
                }
                redisTemplate.opsForHash().putAll(RedisConstant.EXAM_ANSWER_MAP+"_"+examId, examAnswerMap);
                //时限考试处理
                if(exam.getTimeLimit() == 1){
                    LocalDateTime startTime = exam.getStartTime();
                    LocalDateTime endTime = exam.getEndTime();
                    if(now.isBefore(startTime)){
                        return CommonResult.failed("此次考试未到开始时间");
                    }
                    if(now.isAfter(endTime)){
                        return CommonResult.failed("此次考试超出结束时间");
                    }
                    //发送定时消息队列
                    Integer totalTime = exam.getTotalTime()+2;
                    Job job = new Job();
                    job.setJobId(UUID.randomUUID().toString());
                    job.setTopic("EXAM_END");
                    long delay = System.currentTimeMillis() + (totalTime*60*1000);
                    net.huizhu.exam.job.util.DateUtil.long2Str(delay);
                    job.setDelay(delay);
                    JSONObject jsonObject = JSONUtil.createObj().putOnce("examId", examId);
                    job.setBody(jsonObject.toString());
                    job.setUrl("http://127.0.0.1:8080/exam/stopExam");
                    redisDelayQueueService.addJob(job);
                }
                exam.setActualStartTime(now);
                exam.setState(ExamStateEnum.STARTING.getCode());
                examService.updateById(exam);
                return CommonResult.success();
            }
            return CommonResult.failed("考试试卷未找到");
        }
        return CommonResult.failed("考试试卷未设置");
    }


    /**
     * 结束考试
     */
    @PostMapping(value = "/stopExam")
    public CommonResult<ExamResponse> stopExam(@RequestBody ExamRequest examRequest){
        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        HzExam exam = examService.getById(examId);
        if(exam == null){
            return CommonResult.failed("未找到此次考试");
        }
        Integer state = exam.getState();
        if(state == ExamStateEnum.NOTSTARTED.getCode()){
            return CommonResult.failed("此次考试未开始");
        }
        if(examId != null){
            //清除缓存答案
            redisTemplate.expire(RedisConstant.EXAM_ANSWER_MAP+"_"+examId,1, TimeUnit.DAYS);
            //结束考试
            exam.setState(ExamStateEnum.END.getCode());
            exam.setActualEndTime(LocalDateTime.now());
            examService.updateById(exam);
            return CommonResult.success();
        }
        return CommonResult.failed();
    }

    /**
     * 查看考生考试记录
     */
    @PostMapping(value = "/viewUserExam")
    public CommonResult<ExamResponse> viewUserExam(@RequestBody ExamRequest examRequest){
        Long examId = examRequest.getExamId();
        String search = examRequest.getSearch();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }

        QueryWrapper<UserExamVo> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.eq("exam_id",examId);
        if(StrUtil.isNotBlank(search)){
            userExamQueryWrapper.like("name",search);
        }
        Integer pageNo = examRequest.getPageNo();
        Integer pageSize = examRequest.getPageSize();
        Page<UserExamVo> page = new Page<>(pageNo,pageSize);
        IPage<UserExamVo> userExamPage = userExamService.getUserExamPage(page, userExamQueryWrapper);
        long total = userExamPage.getTotal();
        long pages = userExamPage.getPages();
        ExamResponse examResponse = new ExamResponse();
        examResponse.setTotalPages(pages);
        examResponse.setTotalCount(total);
        List<UserExamVo> records = userExamPage.getRecords();
        if(CollUtil.isNotEmpty(records)){
            examResponse.setUserExamVoList(records);
        }
        return CommonResult.success(examResponse);
    }

    /**
     * 查看考生考试记录（全部）
     */
    @PostMapping(value = "/viewUserExamAll")
    public CommonResult<ExamResponse> viewUserExamAll(@RequestBody ExamRequest examRequest){
        Long examId = examRequest.getExamId();
        String search = examRequest.getSearch();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        QueryWrapper<UserExamVo> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.eq("exam_id",examId);
        if(StrUtil.isNotBlank(search)){
            userExamQueryWrapper.like("name",search);
        }
        List<UserExamVo> records = userExamService.getUserExamAll(userExamQueryWrapper);
        ExamResponse examResponse = new ExamResponse();
        if(CollUtil.isNotEmpty(records)){
            examResponse.setUserExamVoList(records);
        }
        return CommonResult.success(examResponse);
    }


    /**
     * 查看考生考试所有场次
     */
    @PostMapping(value = "/viewUserExamInfoList")
    public CommonResult<ExamResponse> viewUserExamInfoList(@RequestBody ExamRequest examRequest){

        Long examId = examRequest.getExamId();
        if(examId == null){
            return CommonResult.failed("id不能为空");
        }
        Long userId = examRequest.getUserId();
        if(userId == null){
            return CommonResult.failed("用户id不能为空");
        }
        QueryWrapper<HzUserExamInfo> userExamInfoQueryWrapper = new QueryWrapper<>();
        userExamInfoQueryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).eq(HzUserExamInfo::getUserId,userId);
        List<HzUserExamInfo> list = userExamInfoService.list(userExamInfoQueryWrapper);
        if(CollUtil.isNotEmpty(list)){
            List<UserExamInfoVo> userExamInfoVoList = new ArrayList<>();
            for (HzUserExamInfo userExamInfo:list) {
                UserExamInfoVo userExamInfoVo = new UserExamInfoVo();
                BeanUtil.copyProperties(userExamInfo,userExamInfoVo);
                userExamInfoVoList.add(userExamInfoVo);
            }
            ExamResponse examResponse = new ExamResponse();
            examResponse.setUserExamInfoVoList(userExamInfoVoList);
            return CommonResult.success(examResponse);
        }
        return CommonResult.success();
    }


    /**
     * 查看考生试卷详情
     */
    @PostMapping(value = "/viewUserExamPaer")
    public CommonResult<ExamineeResposne> viewUserExamPaer(@RequestBody ExamRequest examRequest){
        Long userExamInfoId = examRequest.getUserExamInfoId();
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
     * 标记本次考试考生状态(停止考生考试)
     */
    @PostMapping(value = "/setUserExaminfo")
    public CommonResult<ExamResponse> setUserExaminfo(@RequestBody ExamRequest examRequest){
        Long userExamInfoId = examRequest.getUserExamInfoId();
        if(userExamInfoId == null){
            return CommonResult.failed("本次考试id不能为空");
        }
        Integer status = examRequest.getStatus();
        if(status == null){
            return CommonResult.failed("状态不能为空");
        }
        String remarks = examRequest.getRemarks();
        HzUserExamInfo userExamInfo = userExamInfoService.getById(userExamInfoId);
        if(userExamInfo == null){
            return CommonResult.failed("未找到本场考试");
        }
        HzUserExamInfo hzUserExamInfo = new HzUserExamInfo();
        hzUserExamInfo.setId(userExamInfo.getId());
        hzUserExamInfo.setStatus(UserExamInfoEnum.STOPEXAM.getCode());
        LocalDateTime examTime = userExamInfo.getExamTime();
        LocalDateTime now = LocalDateTime.now();
        Duration between = LocalDateTimeUtil.between(examTime, now);
        long minutes = between.toMinutes();
        hzUserExamInfo.setUseTime((int) minutes);
        userExamInfoService.updateById(hzUserExamInfo);
        if(StrUtil.isNotBlank(remarks)){
            hzUserExamInfo.setRemarks(remarks);
        }
        return CommonResult.failed();
    }




}
