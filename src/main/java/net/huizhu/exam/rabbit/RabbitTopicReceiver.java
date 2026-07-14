package net.huizhu.exam.rabbit;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.config.RabbitConfig;
import net.huizhu.exam.common.constant.RedisConstant;
import net.huizhu.exam.common.enums.PassEnum;
import net.huizhu.exam.common.enums.RightEnum;
import net.huizhu.exam.common.enums.UserExamInfoEnum;
import net.huizhu.exam.controller.examinee.assist.UsePaperAssist;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.*;
import net.huizhu.exam.rabbit.entity.UserExamPaper;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.ParameterResolutionDelegate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Slf4j
@Component
public class RabbitTopicReceiver {

    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private IHzUserPaperService userPaperService;
    @Autowired
    private IHzUserExamService userExamService;
    @Autowired
    private IHzUserExamInfoService userExamInfoService;
    @Autowired
    private IHzUserBookService userBookService;
    @Autowired
    private IHzPaperQuService paperQuService;
    @Autowired
    private IHzExamService examService;




    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = RabbitConfig.TOPIC_QUEUE_NAME,
                    durable="true"),
            exchange = @Exchange(value = RabbitConfig.TOPIC_EXCHANGE_NAME,
                    durable="true",
                    type= "topic",
                    ignoreDeclarationExceptions = "true"),
            key = RabbitConfig.TOPIC_ROUTING_KEY
    )
    )
    @RabbitHandler
    public void onMessage(@Payload UserExamPaper userExamPaper, Channel channel, @Headers Map<String, Object> headers) throws Exception {
        Long examId = userExamPaper.getExamId();
        Long userExamInfoId = userExamPaper.getUserExamInfoId();
        Long userId = userExamPaper.getUserId();
        Long paperId = userExamPaper.getPaperId();
        List<UsePaperAssist> usePaperList = userExamPaper.getUsePaperList();
        Double userTotalScore = 0.00;
        Integer pass = 0;
        if(CollUtil.isNotEmpty(usePaperList)){
                List<HzUserPaper> userPaperList = new ArrayList<>();
            for (UsePaperAssist usePaperAssist:usePaperList) {
                Long quId = usePaperAssist.getQuId();
                String userAnswer = usePaperAssist.getAnswer();
                String answerkey = examId+"_"+paperId+"_"+quId;
                String value = (String) redisTemplate.opsForHash().get(RedisConstant.EXAM_ANSWER_MAP + "_" + examId, answerkey);
                if(StrUtil.isNotBlank(userAnswer) && StrUtil.isNotBlank(value)){
                    HzUserPaper userPaper = new HzUserPaper();
                    userPaper.setExamInfoId(userExamInfoId);
                    userPaper.setPaperId(paperId);
                    userPaper.setUserId(userId);
                    userPaper.setQuId(quId);
                    userPaper.setAnswer(userAnswer);
                    String[] split = value.split("#");
                    String rightAnswer = split[0];
                    Double socre = Double.valueOf(split[1]);
                    if(StrUtil.compareIgnoreCase(rightAnswer,userAnswer,true) == 0){
                        //正确 得分
                        userTotalScore = userTotalScore+socre;
                        userPaper.setIsRight(RightEnum.RIGHT.getCode());
                        userPaper.setScore(socre);
                    }else {
                        //错误 0分
                        userPaper.setIsRight(RightEnum.ERROR.getCode());
                        userPaper.setScore(0.00);
                        //记录错题集
                        QueryWrapper<HzUserBook> userBookQueryWrapper = new QueryWrapper<>();
                        userBookQueryWrapper.lambda().eq(HzUserBook::getUserId,userId).eq(HzUserBook::getExamId,examId).
                                eq(HzUserBook::getQuId,quId);
                        HzUserBook userBook = userBookService.getOne(userBookQueryWrapper);
                        if(userBook != null){
                            HzUserBook hzUserBook = new HzUserBook();
                            hzUserBook.setId(userBook.getId());
                            Integer wrongCount = userBook.getWrongCount();
                            hzUserBook.setWrongCount(wrongCount+1);
                            userBookService.updateById(hzUserBook);
                        }else {
                            HzPaperQu paperQu = paperQuService.getById(quId);
                            HzUserBook hzUserBook = new HzUserBook();
                            hzUserBook.setExamId(examId);
                            hzUserBook.setUserId(userId);
                            hzUserBook.setQuId(quId);
                            hzUserBook.setWrongCount(0);
                            hzUserBook.setTitle(paperQu.getTitle());
                            userBookService.save(hzUserBook);
                        }
                    }
                    userPaperList.add(userPaper);
                }
            }
            userPaperService.saveBatch(userPaperList);
            HzExam hzExam = examService.getById(examId);
            Double qualifyScore = hzExam.getQualifyScore();
            //更新本场考试状态
            HzUserExamInfo userExamInfo = new HzUserExamInfo();
            userExamInfo.setId(userExamInfoId);
            userExamInfo.setScore(userTotalScore);
            if(userTotalScore >= qualifyScore ){
                //通过
                pass = PassEnum.PASS.getCode();
                userExamInfo.setPassed(PassEnum.PASS.getCode());
            }else {
                userExamInfo.setPassed(PassEnum.NOPASS.getCode());
            }
            userExamInfo.setStatus(UserExamInfoEnum.ENDEXAM.getCode());
            userExamInfoService.updateById(userExamInfo);
        }else {
            //白卷/未交卷0分判定
            HzUserExamInfo userExamInfo = new HzUserExamInfo();
            userExamInfo.setId(userExamInfoId);
            userExamInfo.setStatus(UserExamInfoEnum.NOTPAPER.getCode());
            userExamInfoService.updateById(userExamInfo);
        }
        //更新考试信息
        QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
        userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,examId).eq(HzUserExam::getUserId,userId);
        HzUserExam userExam = userExamService.getOne(userExamQueryWrapper);
        if(userExam != null){
            HzUserExam hzUserExam = new HzUserExam();
            hzUserExam.setId(userExam.getId());
            hzUserExam.setLastExam(LocalDateTime.now());
            Double maxScore = userExam.getMaxScore();
            Integer passed = userExam.getPassed();
            if(userTotalScore > maxScore){
                hzUserExam.setMaxScore(userTotalScore);
            }
            if(passed == PassEnum.NOPASS.getCode() && pass == PassEnum.PASS.getCode()){
                hzUserExam.setPassed(PassEnum.PASS.getCode());
            }
            userExamService.updateById(hzUserExam);
        }
        //发送队列
        Long deliveryTag = (Long)headers.get(AmqpHeaders.DELIVERY_TAG);
        //手工ACK
        channel.basicAck(deliveryTag, false);
    }

//    @RabbitHandler
//    public void onMessage(@Payload Object object, Channel channel, @Headers Map<String, Object> headers) throws Exception {
//        System.out.println(object);
//        //发送队列
//        Long deliveryTag = (Long)headers.get(AmqpHeaders.DELIVERY_TAG);
//        //手工ACK
//        channel.basicAck(deliveryTag, false);
//    }

}
