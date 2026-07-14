package net.huizhu.exam.job.service.Impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.enums.RedisQueueKey;
import net.huizhu.exam.common.enums.UserExamInfoEnum;
import net.huizhu.exam.core.entity.HzExam;
import net.huizhu.exam.core.entity.HzUserExam;
import net.huizhu.exam.core.entity.HzUserExamInfo;
import net.huizhu.exam.core.service.IHzExamService;
import net.huizhu.exam.core.service.IHzUserExamInfoService;
import net.huizhu.exam.core.service.IHzUserExamService;
import net.huizhu.exam.job.service.ConsumerService;
import net.huizhu.exam.job.util.RestTemplateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpHeaders.CONTENT_TYPE;

/**
 * 消费者类，对ReadyQueue中的消息进行消费
 *
 * @author 睁眼看世界
 * @date 2020年1月16日
 */
@Slf4j
@Service
public class ConsumerServiceImpl implements ConsumerService {

    @Autowired
    private RestTemplateUtils httpClient;
    @Autowired
    private IHzExamService examService;
    @Autowired
    private IHzUserExamInfoService userExamInfoService;
    @Autowired
    private IHzUserExamService userExamService;


    /**
     * 消费ReadyQueue的消息
     *
     * @param url  请求URL
     * @param body 消息内容
     * @return 执行结果
     */
    @Override
    public Boolean consumerMessage(String url, String body) {
        log.info("consumerMessage url is [{}], param is [{}]", url, body);
        try {

            JSONObject jsonObject = JSONUtil.parseObj(body);
            Integer object = (Integer) jsonObject.get("examId");
            Long examId = object.longValue();
            HzExam exam = examService.getById(examId);
            if(exam != null){
                Integer timeLimit = exam.getTimeLimit();
                QueryWrapper<HzUserExamInfo> userExamInfoQueryWrapper = new QueryWrapper<>();
                userExamInfoQueryWrapper.lambda().eq(HzUserExamInfo::getExamId,examId).
                        eq(HzUserExamInfo::getStatus, UserExamInfoEnum.EXAMING.getCode());
                List<HzUserExamInfo> list = userExamInfoService.list(userExamInfoQueryWrapper);
                if(CollUtil.isNotEmpty(list)){
                    for (HzUserExamInfo userExamInfo:list) {
                        if(timeLimit == 1){
                            Long userId = userExamInfo.getUserId();
                            QueryWrapper<HzUserExam> userExamQueryWrapper = new QueryWrapper<>();
                            userExamQueryWrapper.lambda().eq(HzUserExam::getExamId,examId).eq(HzUserExam::getUserId,userId);
                            HzUserExam userExam = userExamService.getOne(userExamQueryWrapper);
                            Integer delay = userExam.getDelay();
                            if(delay == 0){
                                userExamInfo.setStatus(UserExamInfoEnum.NOTPAPER.getCode());
                            }
                        }else {
                            userExamInfo.setStatus(UserExamInfoEnum.NOTPAPER.getCode());
                        }
                        userExamInfoService.updateById(userExamInfo);
                    }
                }
            }
            Map<String, String> headers = new HashMap<>();
            headers.put(CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            ResponseEntity<String> responseEntity = httpClient.post(url, headers, body, String.class);
            log.info("consumerMessage result is [{}]", responseEntity.getBody());
            HttpStatus statusCode = responseEntity.getStatusCode();
            String response = responseEntity.getBody();
            CommonResult commonResult = JSONUtil.toBean(response, CommonResult.class);
            long code = commonResult.getCode();
            return statusCode.is2xxSuccessful() && code == 200;
        } catch (Exception e) {
            log.error("consumerMessage error", e);
        }
        return Boolean.FALSE;
    }

}
