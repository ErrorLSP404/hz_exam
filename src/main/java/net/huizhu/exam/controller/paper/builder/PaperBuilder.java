package net.huizhu.exam.controller.paper.builder;

/**
 *  试卷建造者
 */
public abstract class PaperBuilder {
    //单选
    public abstract PaperBuilder bulidRadio(Long paperId,Integer count,Double score,Long subjectId,Integer type);
    //多选
    public abstract PaperBuilder bulidMulti(Long paperId,Integer count,Double score,Long subjectId,Integer type);
    //判断
    public abstract PaperBuilder bulidJudge(Long paperId,Integer count,Double score,Long subjectId,Integer type);
    //获取试卷
    public abstract PaperProduct build();

}
