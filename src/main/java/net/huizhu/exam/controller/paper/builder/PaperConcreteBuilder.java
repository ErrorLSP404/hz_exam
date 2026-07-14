package net.huizhu.exam.controller.paper.builder;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import net.huizhu.exam.common.enums.ItemPoolEnum;
import net.huizhu.exam.core.entity.HzItemPool;
import net.huizhu.exam.core.entity.HzItemPoolCustom;
import net.huizhu.exam.core.entity.HzPaperQu;
import net.huizhu.exam.core.service.IHzItemPoolCustomService;
import net.huizhu.exam.core.service.IHzItemPoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ConcreteBuilder.java
 *  具体建造者
 */
@Component
public class PaperConcreteBuilder extends PaperBuilder{

    @Autowired
    private IHzItemPoolService itemPoolService;
    @Autowired
    private IHzItemPoolCustomService itemPoolCustomService;

    private PaperProduct paperProduct;
    public PaperConcreteBuilder() {
        paperProduct = new PaperProduct();
    }

    @Override
    public PaperProduct build() {
        return paperProduct;
    }

    @Override
    public PaperBuilder bulidRadio(Long paperId,Integer count,Double score,Long subjectId,Integer type) {
        if(count != 0){
            List<HzPaperQu> radioList = new ArrayList<>();
            if(type == 1){
                //私有题库
                radioList  = customPool(paperId,count,score, ItemPoolEnum.RADIO.getCode(),subjectId);
            }else {
                //共有题库
                radioList  = publicPool(paperId,count,score, ItemPoolEnum.RADIO.getCode(),subjectId);
            }
            paperProduct.setRadioList(radioList);
        }
        return this;
    }

    @Override
    public PaperBuilder bulidMulti(Long paperId,Integer count,Double score,Long subjectId,Integer type) {
        if(count != 0){
            List<HzPaperQu> multiList = new ArrayList<>();
            if(type == 1){
                multiList = customPool(paperId,count,score, ItemPoolEnum.MULTI.getCode(),subjectId);
            }else {
                multiList = publicPool(paperId,count,score, ItemPoolEnum.MULTI.getCode(),subjectId);
            }
            paperProduct.setMultiList(multiList);
        }
        return this;
    }

    @Override
    public PaperBuilder bulidJudge(Long paperId,Integer count,Double score,Long subjectId,Integer type) {
        if(count != 0){
            List<HzPaperQu> judgeList = new ArrayList<>();
            if(type == 1){
                judgeList = customPool(paperId,count,score, ItemPoolEnum.JUDGE.getCode(),subjectId);
            }else {
                judgeList = publicPool(paperId,count,score, ItemPoolEnum.JUDGE.getCode(),subjectId);
            }
            paperProduct.setJudgeList(judgeList);
        }
        return this;
    }

    //公有题库
    private List<HzPaperQu> publicPool(Long paperId,Integer count,Double score,Integer type,Long subjectId){
        Map<String,Object> map = new HashMap<>();
        map.put("type",type);
        map.put("count",count);
        map.put("subject_id",subjectId);
        List<HzItemPool> hzItemPools = itemPoolService.randomByType(map);
        if(CollUtil.isNotEmpty(hzItemPools)){
            List<HzPaperQu> paperQuList = new ArrayList<>();
            for (HzItemPool itemPool:hzItemPools) {
                HzPaperQu paperQu = new HzPaperQu();
                paperQu.setPaperId(paperId);
                paperQu.setTitle(itemPool.getTitle());
                paperQu.setImageUrl(itemPool.getImageUrl());
                paperQu.setType(itemPool.getType());
                paperQu.setScore(score);
                paperQu.setCorrectAnswer(itemPool.getAnswer());
                paperQu.setItemPoolId(itemPool.getId());
                paperQu.setItemPoolType(0);
                String optionA = itemPool.getOptionA();
                String optionB = itemPool.getOptionB();
                String optionC = itemPool.getOptionC();
                String optionD = itemPool.getOptionD();
                String optionE = itemPool.getOptionE();
                String optionF = itemPool.getOptionF();
                Map<String,String> optionMap = new HashMap<>();
                optionMap.put("A",optionA);
                optionMap.put("B",optionB);
                optionMap.put("C",optionC);
                optionMap.put("D",optionD);
                optionMap.put("E",optionE);
                optionMap.put("F",optionF);
                String jsonStr = JSONUtil.toJsonStr(optionMap);
                paperQu.setOption(jsonStr);
                paperQuList.add(paperQu);
            }
            return paperQuList;
        }
        return null;
    }

    //私有题库
    private List<HzPaperQu> customPool(Long paperId,Integer count,Double score,Integer type,Long subjectId){
        Map<String,Object> map = new HashMap<>();
        map.put("type",type);
        map.put("count",count);
        map.put("subject_id",subjectId);
        List<HzItemPoolCustom> hzItemPoolCustoms = itemPoolCustomService.randomByType(map);
        if(CollUtil.isNotEmpty(hzItemPoolCustoms)){
            List<HzPaperQu> paperQuList = new ArrayList<>();
            for (HzItemPoolCustom itemPoolCustom:hzItemPoolCustoms) {
                HzPaperQu paperQu = new HzPaperQu();
                paperQu.setPaperId(paperId);
                paperQu.setTitle(itemPoolCustom.getTitle());
                paperQu.setImageUrl(itemPoolCustom.getImageUrl());
                paperQu.setType(itemPoolCustom.getType());
                paperQu.setScore(score);
                paperQu.setCorrectAnswer(itemPoolCustom.getAnswer());
                paperQu.setItemPoolId(itemPoolCustom.getId());
                paperQu.setItemPoolType(0);
                String optionA = itemPoolCustom.getOptionA();
                String optionB = itemPoolCustom.getOptionB();
                String optionC = itemPoolCustom.getOptionC();
                String optionD = itemPoolCustom.getOptionD();
                String optionE = itemPoolCustom.getOptionE();
                String optionF = itemPoolCustom.getOptionF();
                Map<String,String> optionMap = new HashMap<>();
                optionMap.put("A",optionA);
                optionMap.put("B",optionB);
                optionMap.put("C",optionC);
                optionMap.put("D",optionD);
                optionMap.put("E",optionE);
                optionMap.put("F",optionF);
                String jsonStr = JSONUtil.toJsonStr(optionMap);
                paperQu.setOption(jsonStr);
                paperQuList.add(paperQu);
            }
            return paperQuList;
        }
        return null;
    }

}
