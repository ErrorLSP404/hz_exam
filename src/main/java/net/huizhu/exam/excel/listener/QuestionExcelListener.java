package net.huizhu.exam.excel.listener;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.metadata.holder.ReadRowHolder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.huizhu.exam.common.enums.SubjectEnum;
import net.huizhu.exam.common.excetion.ExcelException;
import net.huizhu.exam.common.util.NOUtil;
import net.huizhu.exam.core.dao.HzItemPoolCustomDao;
import net.huizhu.exam.core.dao.HzItemPoolDao;
import net.huizhu.exam.core.entity.HzItemPool;
import net.huizhu.exam.core.entity.HzItemPoolCustom;
import net.huizhu.exam.core.entity.HzSubject;
import net.huizhu.exam.excel.entity.SubjectExcel;

import java.util.List;


@Slf4j
@AllArgsConstructor
public class QuestionExcelListener extends AnalysisEventListener<SubjectExcel> {

    private HzItemPoolDao hzItemPoolDao;
    private HzItemPoolCustomDao hzItemPoolCustomDao;
    private HzSubject hzSubject;
    private List<Long> questionList;


    //读取excel内容，一行一行进行读取
    @Override
    public void invoke(SubjectExcel subjectExcel, AnalysisContext context) {
        if (subjectExcel != null) {
            ReadRowHolder readRowHolder = context.readRowHolder();
            Integer rowIndexOne = readRowHolder.getRowIndex();
            int rowIndex = rowIndexOne + 1;
            Integer questionType = subjectExcel.getQuestionType();
            String title = subjectExcel.getTitle();
            String optionA = subjectExcel.getOptionA();
            String optionB = subjectExcel.getOptionB();
            String optionC = subjectExcel.getOptionC();
            String optionD = subjectExcel.getOptionD();
            String optionE = subjectExcel.getOptionE();
            String optionF = subjectExcel.getOptionF();
            String answer = subjectExcel.getAnswer();
            String analysis = subjectExcel.getAnalysis();
            String titleAnalysis = subjectExcel.getTitleAnalysis();
            Integer difficulty = subjectExcel.getDifficulty();

            if (questionType == null) {
                throw new ExcelException("第"+rowIndex+"导入异常，试题类型不能为空");
            }
            if (StrUtil.isBlank(title)) {
                throw new ExcelException("第"+rowIndex+"导入异常，试题内容不能为空");
            }
            if (StrUtil.isBlank(optionA)
                    && StrUtil.isBlank(optionB)
                    && StrUtil.isBlank(optionC)
                    && StrUtil.isBlank(optionD)
                    && StrUtil.isBlank(optionE)
                    && StrUtil.isBlank(optionF)
            ) {
                throw new ExcelException("第"+rowIndex+"导入异常，至少要存在一个题目选项");
            }
            if (StrUtil.isBlank(answer)) {
                throw new ExcelException("第"+rowIndex+"导入异常，试题答案不能为空");
            }
            Integer subjectType = hzSubject.getSubjectType();

            Long groupCode;
            while (true) {
                groupCode = NOUtil.getGroupCode();
                if (!questionList.contains(groupCode)) {
                    questionList.add(groupCode);
                    break;
                }
            }
            // 添加试题
            if (subjectType.equals(SubjectEnum.PUBLIC_SUB.getCode())) {
                // 公共试题
                HzItemPool hzItemPool = new HzItemPool();
                hzItemPool.setSubjectId(hzSubject.getId());
                hzItemPool.setTitle(title);
                if (StrUtil.isNotBlank(optionA)) {
                    hzItemPool.setOptionA(optionA);
                }
                if (StrUtil.isNotBlank(optionB)) {
                    hzItemPool.setOptionB(optionB);
                }
                if (StrUtil.isNotBlank(optionC)) {
                    hzItemPool.setOptionC(optionC);
                }
                if (StrUtil.isNotBlank(optionD)) {
                    hzItemPool.setOptionD(optionD);
                }
                if (StrUtil.isNotBlank(optionE)) {
                    hzItemPool.setOptionE(optionE);
                }
                if (StrUtil.isNotBlank(optionF)) {
                    hzItemPool.setOptionF(optionF);
                }
                hzItemPool.setAnswer(answer);
                hzItemPool.setType(questionType);
                if (StrUtil.isNotBlank(analysis)) {
                    hzItemPool.setAnalysis(analysis);
                }
                if (difficulty != null) {
                    hzItemPool.setDifficulty(difficulty);
                }else {
                    hzItemPool.setDifficulty(0);
                }
                if (StrUtil.isNotBlank(titleAnalysis)) {
                    hzItemPool.setTitleAnalysis(titleAnalysis);
                }
                hzItemPool.setGroupCode("HZ"+groupCode);
                hzItemPoolDao.insert(hzItemPool);
            }else {
                // 图片暂时不添加
                HzItemPoolCustom hzItemPoolCustom = new HzItemPoolCustom();
                hzItemPoolCustom.setSubjectId(hzSubject.getId());
                hzItemPoolCustom.setTitle(title);
                if (StrUtil.isNotBlank(optionA)) {
                    hzItemPoolCustom.setOptionA(optionA);
                }
                if (StrUtil.isNotBlank(optionB)) {
                    hzItemPoolCustom.setOptionB(optionB);
                }
                if (StrUtil.isNotBlank(optionC)) {
                    hzItemPoolCustom.setOptionC(optionC);
                }
                if (StrUtil.isNotBlank(optionD)) {
                    hzItemPoolCustom.setOptionD(optionD);
                }
                if (StrUtil.isNotBlank(optionE)) {
                    hzItemPoolCustom.setOptionE(optionE);
                }
                if (StrUtil.isNotBlank(optionF)) {
                    hzItemPoolCustom.setOptionF(optionF);
                }
                hzItemPoolCustom.setAnswer(answer);
                hzItemPoolCustom.setType(questionType);
                if (StrUtil.isNotBlank(analysis)) {
                    hzItemPoolCustom.setAnalysis(analysis);
                }

                if (difficulty != null) {
                    hzItemPoolCustom.setDifficulty(difficulty);
                }else {
                    hzItemPoolCustom.setDifficulty(0);
                }
                hzItemPoolCustom.setInstitutionId(hzSubject.getInstitutionId());
                hzItemPoolCustom.setInstitutionName(hzSubject.getInstitutionName());

                if (StrUtil.isNotBlank(titleAnalysis)) {
                    hzItemPoolCustom.setTitleAnalysis(titleAnalysis);
                }
                hzItemPoolCustom.setGroupCode("HZ"+groupCode);
                hzItemPoolCustomDao.insert(hzItemPoolCustom);
            }
        }else {
            throw new ExcelException("缺少excel数据");
        }

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {

    }
}
