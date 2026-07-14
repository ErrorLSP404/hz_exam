package net.huizhu.exam.controller.paper;


import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.enums.ItemPoolEnum;
import net.huizhu.exam.controller.paper.builder.PaperConcreteBuilder;
import net.huizhu.exam.controller.paper.builder.PaperProduct;
import net.huizhu.exam.controller.paper.dto.PaperRequest;
import net.huizhu.exam.controller.paper.dto.PaperResponse;
import net.huizhu.exam.core.entity.HzPaperQu;
import net.huizhu.exam.core.entity.HzPaperRule;
import net.huizhu.exam.core.service.IHzExamService;
import net.huizhu.exam.core.service.IHzPaperQuService;
import net.huizhu.exam.core.service.IHzPaperRuleService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/paper")
public class PaperController {

    @Autowired
    private IHzPaperRuleService paperRuleService;
    @Autowired
    private IHzExamService examService;
    @Autowired
    private PaperConcreteBuilder paperConcreteBuilder;
    @Autowired
    private IHzPaperQuService paperQuService;
    @Autowired
    private RedissonClient redissonClient;


    /**
     * 随机出题
     */
    @PostMapping(value = "/random")
    public CommonResult<PaperResponse> random(@RequestBody PaperRequest paperRequest){
        Long paperId = paperRequest.getPaperId();
        if(paperId == null){
            return CommonResult.failed("试卷ID不能为空");
        }
        QueryWrapper<HzPaperRule> paperRuleQueryWrapper = new QueryWrapper<>();
        paperRuleQueryWrapper.lambda().eq(HzPaperRule::getPaperId,paperId);
        List<HzPaperRule> list = paperRuleService.list(paperRuleQueryWrapper);
        if(CollUtil.isNotEmpty(list)){
            List<HzPaperQu> radioAll = new ArrayList<>();
            List<HzPaperQu> multiAll = new ArrayList<>();
            List<HzPaperQu> judgeAll = new ArrayList<>();
            for (HzPaperRule paperRule:list) {
                Long itemPoolSubjectId = paperRule.getItemPoolSubjectId();
                Integer itemPoolType = paperRule.getItemPoolType();
                Integer radioCount = paperRule.getRadioCount();
                Double radioScore = paperRule.getRadioScore();
                Integer multiCount = paperRule.getMultiCount();
                Double multiScore = paperRule.getMultiScore();
                Integer judgeCount = paperRule.getJudgeCount();
                Double judgeScore = paperRule.getJudgeScore();
                PaperProduct paperProduct = paperConcreteBuilder.bulidRadio(paperId, radioCount, radioScore, itemPoolSubjectId, itemPoolType)
                        .bulidMulti(paperId, multiCount, multiScore, itemPoolSubjectId, itemPoolType)
                        .bulidJudge(paperId, judgeCount, judgeScore, itemPoolSubjectId, itemPoolType)
                        .build();
                List<HzPaperQu> radioList = paperProduct.getRadioList();
                if(CollUtil.isNotEmpty(radioList)){
                    radioAll.addAll(radioList);
                }
                List<HzPaperQu> multiList = paperProduct.getMultiList();
                if(CollUtil.isNotEmpty(multiList)){
                    multiAll.addAll(multiList);
                }
                List<HzPaperQu> judgeList = paperProduct.getJudgeList();
                if(CollUtil.isNotEmpty(judgeList)){
                    judgeAll.addAll(judgeList);
                }
            }
            PaperResponse paperResponse = new PaperResponse();
            paperResponse.setRadioList(radioAll);
            paperResponse.setMultiList(multiAll);
            paperResponse.setJudgeList(judgeAll);
            return CommonResult.success(paperResponse);
        }
        return CommonResult.failed();
    }

    /**
     * 存储试卷
     */
    @PostMapping(value = "/save")
    public CommonResult<PaperResponse> save(@RequestBody PaperRequest paperRequest){
        List<HzPaperQu> paperQuList = new ArrayList<>();
        List<HzPaperQu> radioList = paperRequest.getRadioList();
        int i = 0;
        if(CollUtil.isNotEmpty(radioList)){
            for (HzPaperQu hzPaperQu:radioList) {
                int size = paperQuList.size();
                hzPaperQu.setSort(i+1);
                i++;
            }
            paperQuList.addAll(radioList);
        }
        List<HzPaperQu> multiList = paperRequest.getMultiList();
        if(CollUtil.isNotEmpty(multiList)){
            for (HzPaperQu hzPaperQu:multiList) {
                int size = paperQuList.size();
                hzPaperQu.setSort(i+1);
                i++;
            }
            paperQuList.addAll(multiList);
        }
        List<HzPaperQu> judgeList = paperRequest.getJudgeList();
        if(CollUtil.isNotEmpty(judgeList)){
            for (HzPaperQu hzPaperQu:judgeList) {
                int size = paperQuList.size();
                hzPaperQu.setSort(i+1);
                i++;
            }
            paperQuList.addAll(judgeList);
        }
        if(CollUtil.isNotEmpty(paperQuList)){
            paperQuService.saveBatch(paperQuList);
            return CommonResult.success();
        }
        return CommonResult.failed();
    }


    /**
     * 预览试卷题目
     */
    @PostMapping(value = "/preview")
    public CommonResult<PaperResponse> preview(@RequestBody PaperRequest paperRequest){

        Long paperId = paperRequest.getPaperId();
        if(paperId == null){
            return CommonResult.failed("试卷ID不能为空");
        }
        QueryWrapper<HzPaperQu> paperQuQueryWrapper = new QueryWrapper<>();
        paperQuQueryWrapper.lambda().eq(HzPaperQu::getPaperId,paperId);
        List<HzPaperQu> list = paperQuService.list(paperQuQueryWrapper);
        Map<Integer, List<HzPaperQu>> collect =
                list.stream().collect(Collectors.groupingBy(HzPaperQu::getType));
        if(CollUtil.isNotEmpty(collect)){
            PaperResponse paperResponse = new PaperResponse();
            paperResponse.setRadioList(collect.get(ItemPoolEnum.RADIO.getCode()));
            paperResponse.setMultiList(collect.get(ItemPoolEnum.MULTI.getCode()));
            paperResponse.setJudgeList(collect.get(ItemPoolEnum.JUDGE.getCode()));
            return CommonResult.success(paperResponse);
        }
        return CommonResult.failed("试卷题目未设置");
    }

}
