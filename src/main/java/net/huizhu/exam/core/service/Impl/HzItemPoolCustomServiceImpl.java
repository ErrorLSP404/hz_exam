package net.huizhu.exam.core.service.Impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.common.constant.Constants;
import net.huizhu.exam.common.enums.InstitutionEnum;
import net.huizhu.exam.common.enums.QuestionTypeEnum;
import net.huizhu.exam.common.enums.RoleEnum;
import net.huizhu.exam.common.enums.SubjectEnum;
import net.huizhu.exam.common.util.NOUtil;
import net.huizhu.exam.controller.question.dto.QuestionRequestDTO;
import net.huizhu.exam.controller.question.dto.QuestionResponseDTO;
import net.huizhu.exam.controller.question.vo.AnswerVO;
import net.huizhu.exam.controller.question.vo.QuestionVO;
import net.huizhu.exam.controller.question.vo.SubjectRequestVO;
import net.huizhu.exam.core.dao.*;
import net.huizhu.exam.core.entity.*;
import net.huizhu.exam.core.service.IHzItemPoolCustomService;
import net.huizhu.exam.excel.entity.SubjectExcel;
import net.huizhu.exam.excel.listener.QuestionExcelListener;
import net.huizhu.exam.security.entity.SelfUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 考试题目表 服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class HzItemPoolCustomServiceImpl extends ServiceImpl<HzItemPoolCustomDao, HzItemPoolCustom> implements IHzItemPoolCustomService {

    @Autowired
    private HzItemPoolCustomDao itemPoolCustomDao;
    @Autowired
    private HzItemPoolDao hzItemPoolDao;
    @Autowired
    private SysRoleDao sysRoleDao;
    @Autowired
    private SysInstitutionDao sysInstitutionDao;
    @Autowired
    private HzSubjectDao hzSubjectDao;

    @Override
    public List<HzItemPoolCustom> randomByType(Map<String, Object> map) {
        return itemPoolCustomDao.randomByType(map);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommonResult<Boolean> addQuestion(QuestionRequestDTO questionRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();

        Integer options = questionRequestDTO.getOptions();
        String title = questionRequestDTO.getTitle();
        //难度等级：0.普通  1.较难
        Integer difficulty = questionRequestDTO.getDifficulty();
        //获取题库集合
        List<SubjectRequestVO> subjectVOList = questionRequestDTO.getSubjectVOList();
        //试题类型
        Integer questionType = questionRequestDTO.getQuestionType();
        // 答案集合
        List<AnswerVO> answerVOList = questionRequestDTO.getAnswerVOList();
        // VIP等级
        Integer level = questionRequestDTO.getLevel();
        // 组织名
        String organizationName = userDetails.getInstitutionName();
        // 自定义题库添加
        String organizationCode = userDetails.getInstitutionId();
        // 组码
        String groupCode = questionRequestDTO.getGroupCode();

        Long userId = userDetails.getUserId();

        // 不做非空判断
        String titleAnalysis = questionRequestDTO.getTitleAnalysis();
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("机构码不能为空");
        }
        // 题库类型不能为空
        if (CollUtil.isEmpty(subjectVOList)) {
            return CommonResult.failed("至少要选择一个题库");
        }
        if (StrUtil.isBlank(title)) {
            return CommonResult.failed("题目内容不能为空");
        }
        if (difficulty == null) {
            return CommonResult.failed("题目难度等级不能为空");
        }
        if (userId == null) {
            return CommonResult.failed("用户Id不能为空");
        }

        // 获取正确答案的集合
        List<AnswerVO> answerList;
        if (questionType != null) {
            // 判断单选题和判断题是否多选
            if (questionType.equals(QuestionTypeEnum.RADIO.getCode()) || questionType.equals(QuestionTypeEnum.JUDGE.getCode())) {
                if (CollUtil.isNotEmpty(answerVOList)) {
                    answerList = answerVOList.stream().filter(answerVO -> answerVO.getIsAnalysis().equals(0)).collect(Collectors.toList());
                    if (answerList.size() > 1) {
                        return CommonResult.failed("单选题和判断题只允许有一个答案");
                    }
                } else {
                    return CommonResult.failed("至少要添加一个答案");
                }
            }
        } else {
            return CommonResult.failed("试题类型不能为空");
        }
        // 判断答案数量
        if (answerVOList.size() <= 6) {
            if (options.equals(1)) {
                QueryWrapper<HzItemPool> hzItemPoolQueryWrapper = new QueryWrapper<>();
                hzItemPoolQueryWrapper.lambda().eq(HzItemPool::getGroupCode, groupCode);
                List<HzItemPool> hzItemPools = hzItemPoolDao.selectList(hzItemPoolQueryWrapper);
                if (CollUtil.isNotEmpty(hzItemPools)) {
                    hzItemPoolDao.delete(hzItemPoolQueryWrapper);
                }
                QueryWrapper<HzItemPoolCustom> hzItemPoolCustomQueryWrapper = new QueryWrapper<>();
                hzItemPoolCustomQueryWrapper.lambda().eq(HzItemPoolCustom::getGroupCode, groupCode);
                List<HzItemPoolCustom> hzItemPoolCustomList = itemPoolCustomDao.selectList(hzItemPoolCustomQueryWrapper);
                if (CollUtil.isNotEmpty(hzItemPoolCustomList)) {
                    itemPoolCustomDao.delete(hzItemPoolCustomQueryWrapper);
                }
            }
            // 过滤答案
            List<AnswerVO> collect1 = answerVOList.stream().filter(answerVO -> StrUtil.isNotBlank(answerVO.getAnswerContent())).collect(Collectors.toList());

            Long groupCodeOne = NOUtil.getGroupCode();
            Map<String,Object> map = new HashMap<>();
            map.put("title",title);
            for (SubjectRequestVO subjectVO : subjectVOList) {
                // 1-> A 的转换
                StringBuilder stringBuilder = new StringBuilder();
                // 判断题目是添加公共题库还是私有题库
                if (subjectVO.getSubjectType().equals(SubjectEnum.PUBLIC_SUB.getCode())) {
                    // 判断是否是管理员
                    List<SysRole> sysRoles = sysRoleDao.selectSysRoleByUserId(userId);
                    List<Long> collect = sysRoles.stream().map(SysRole::getId).collect(Collectors.toList());
                    if (collect.contains(RoleEnum.ADMIN.getCode())){
                        // 判断题库中是否存在相同试题名称
                        map.put("subject_id", subjectVO.getSubjectId());
                        QueryWrapper<HzItemPool> hzItemPoolQueryWrapper = new QueryWrapper<>();
                        hzItemPoolQueryWrapper.allEq(map);
                        HzItemPool hzItemPoolOne = hzItemPoolDao.selectOne(hzItemPoolQueryWrapper);
                            if (hzItemPoolOne == null) {
                                // 判断是否是修改
                                HzItemPool hzItemPool = new HzItemPool();
                                hzItemPool.setTitle(title);
                                hzItemPool.setGroupCode("HZ" + groupCodeOne);
                                hzItemPool.setType(questionType);
                                hzItemPool.setSubjectId(subjectVO.getSubjectId());
                                if (level != null) {
                                    hzItemPool.setLevel(level);
                                }
                                hzItemPool.setDifficulty(difficulty);
                                hzItemPool.setTitleAnalysis(titleAnalysis);
                                if (StrUtil.isNotBlank(questionRequestDTO.getAnalysis())) {
                                    hzItemPool.setAnalysis(questionRequestDTO.getAnalysis());
                                }
                                // 构建答案数据
                                setProperty(collect1, 0, stringBuilder, null, hzItemPool);
                                hzItemPool.setAnswer(stringBuilder.toString());
                                hzItemPoolDao.insert(hzItemPool);
                            }
                     }else {
                        return CommonResult.failed("您没有对公共题库操作的权限");
                    }
                } else {
                    // 判断题库中是否存在相同试题名称
                    map.put("subject_id",subjectVO.getSubjectId());
                    map.put("institution_id",organizationCode);
                    QueryWrapper<HzItemPoolCustom> hzItemPoolCustomQueryWrapper = new QueryWrapper<>();
                    hzItemPoolCustomQueryWrapper.allEq(map);
                    HzItemPoolCustom hzItemPoolCustomOne = itemPoolCustomDao.selectOne(hzItemPoolCustomQueryWrapper);
                    if (hzItemPoolCustomOne == null) {
                        HzItemPoolCustom hzItemPoolCustom = new HzItemPoolCustom();
                        hzItemPoolCustom.setGroupCode("HZ" + groupCodeOne);
                        hzItemPoolCustom.setTitle(title);
                        hzItemPoolCustom.setSubjectId(subjectVO.getSubjectId());
                        hzItemPoolCustom.setType(questionType);
                        if (StrUtil.isNotBlank(questionRequestDTO.getAnalysis())) {
                            hzItemPoolCustom.setAnalysis(questionRequestDTO.getAnalysis());
                        }
                        hzItemPoolCustom.setInstitutionId(organizationCode);
                        if (StrUtil.isNotBlank(organizationName)) {
                            hzItemPoolCustom.setInstitutionName(organizationName);
                        }
                        hzItemPoolCustom.setDifficulty(difficulty);
                        hzItemPoolCustom.setTitleAnalysis(titleAnalysis);
                        // 构建答案数据
                        setProperty(collect1, 1, stringBuilder, hzItemPoolCustom, null);
                        hzItemPoolCustom.setAnswer(stringBuilder.toString());
                        itemPoolCustomDao.insert(hzItemPoolCustom);
                    }
                }
            }
            return CommonResult.success(true);
        } else {
            return CommonResult.failed("添加答案超出上限，您对最多只能添加6个答案");
        }
    }

    @Override
    public CommonResult<QuestionResponseDTO> getQuestionList(QuestionRequestDTO questionRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String organizationCode = userDetails.getInstitutionId();
        Long userId = userDetails.getUserId();

        if (userId == null) {
            return CommonResult.failed("用户Id不能为空");
        }
        if (StrUtil.isBlank(organizationCode)) {
            return CommonResult.failed("机构码不能为空");
        }
        Integer pageNo = questionRequestDTO.getPageNo();
        Integer pageSize = questionRequestDTO.getPageSize();
        Integer questionType = questionRequestDTO.getQuestionType();
        String title = questionRequestDTO.getTitle();
        Long subjectId = questionRequestDTO.getSubjectId();
        if (subjectId  == null) {
            return CommonResult.failed("题库id不能为空");
        }
        List<QuestionVO> questionVOList = new ArrayList<>();
        Long total = 0L;
        // 获取题库信息
        HzSubject hzSubject = hzSubjectDao.selectById(subjectId);
        if (hzSubject != null) {
            if (hzSubject.getSubjectType().equals(SubjectEnum.PUBLIC_SUB.getCode())) {
                // 从公共题库中获取
                QueryWrapper<HzItemPool> hzItemPoolQueryWrapper = new QueryWrapper<>();
                if (questionType != null) {
                    hzItemPoolQueryWrapper.eq("type",questionType);
                }
                if (StrUtil.isNotBlank(title)) {
                    hzItemPoolQueryWrapper.like("title",title);
                }
                hzItemPoolQueryWrapper.eq("subject_id",subjectId);
                Page<HzItemPool> hzItemPoolPage = hzItemPoolDao.selectPage(new Page<>(pageNo, pageSize), hzItemPoolQueryWrapper);
                List<HzItemPool> records = hzItemPoolPage.getRecords();
                total = hzItemPoolPage.getTotal();
                records.forEach(hzItemPool -> {
                    // 封装属性
                    QuestionVO questionVO = new QuestionVO();
                    questionVO.setQuestionId(hzItemPool.getId());
                    questionVO.setQuestionType(hzItemPool.getType());
                    questionVO.setTitle(hzItemPool.getTitle());
                    questionVO.setSubjectType(hzSubject.getSubjectType());
                    questionVO.setDifficulty(hzItemPool.getDifficulty());
                    questionVO.setGroupCode(hzItemPool.getGroupCode());
                    questionVO.setCreateDate(DateUtil.format(hzItemPool.getGmtCreate(), Constants.DATE.YYYY_MM_DD_HH_MM_SS));
                    questionVOList.add(questionVO);
                });
            }else {
                Map<String,Object> map = new HashMap<>();
                map.put("subject_id",subjectId);
                map.put("institution_id",organizationCode);
                QueryWrapper<HzItemPoolCustom> hzItemPoolCustomQueryWrapper = new QueryWrapper<>();

                if (questionType != null) {
                    hzItemPoolCustomQueryWrapper.eq("type",questionType);
                }
                if (StrUtil.isNotBlank(title)) {
                    hzItemPoolCustomQueryWrapper.like("title",title);
                }
                hzItemPoolCustomQueryWrapper.allEq(map);
                Page<HzItemPoolCustom> hzItemPoolCustomPage = itemPoolCustomDao.selectPage(new Page<>(pageNo, pageSize), hzItemPoolCustomQueryWrapper);
                List<HzItemPoolCustom> records = hzItemPoolCustomPage.getRecords();
                total = hzItemPoolCustomPage.getTotal();
                records.forEach(hzItemPoolCustom -> {
                    // 封装属性
                    QuestionVO questionVO = new QuestionVO();
                    questionVO.setQuestionId(hzItemPoolCustom.getId());
                    questionVO.setQuestionType(hzItemPoolCustom.getType());
                    questionVO.setTitle(hzItemPoolCustom.getTitle());
                    questionVO.setGroupCode(hzItemPoolCustom.getGroupCode());
                    questionVO.setSubjectType(hzSubject.getSubjectType());
                    questionVO.setCreateDate(DateUtil.format(hzItemPoolCustom.getGmtCreate(), Constants.DATE.YYYY_MM_DD_HH_MM_SS));
                    questionVOList.add(questionVO);
                });
            }
            QuestionResponseDTO questionResponseDTO = new QuestionResponseDTO();
            questionResponseDTO.setQuestionVOList(questionVOList);
            questionResponseDTO.setTotal(total);
            return CommonResult.success(questionResponseDTO);
        }else {
            return CommonResult.failed("题库不存在");
        }


    }

    @Override
    public CommonResult<QuestionResponseDTO> getQuestionById(QuestionRequestDTO questionRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long titleId = questionRequestDTO.getTitleId();

        Integer subjectType = questionRequestDTO.getSubjectType();
        String organizationCode = userDetails.getInstitutionId();
        if (titleId == null) {
            return CommonResult.failed("题目Id不能为空");
        }
        if (subjectType == null) {
            return CommonResult.failed("题库类型不能为空");
        }
        QuestionVO questionVO = new QuestionVO();
        // 构建题库数据
        List<SubjectRequestVO> subjectVOList = new ArrayList<>();
        // 构建答案集合
        List<AnswerVO> answerVOList = new ArrayList<>();
        // 判断是公共题库还是私有题库
        if (subjectType.equals(SubjectEnum.PUBLIC_SUB.getCode())) {
            // 公共题库
            HzItemPool hzItemPool = hzItemPoolDao.selectById(titleId);
            QueryWrapper<HzItemPool> hzItemPoolQueryWrapper = new QueryWrapper<>();
            hzItemPoolQueryWrapper.eq("group_code",hzItemPool.getGroupCode());
            List<HzItemPool> hzItemPools = hzItemPoolDao.selectList(hzItemPoolQueryWrapper);
            List<Long> collect = hzItemPools.stream().map(HzItemPool::getSubjectId).collect(Collectors.toList());
            // 获取归属题库信息
            List<HzSubject> hzSubjects = hzSubjectDao.selectBatchIds(collect);
            // 返回数据封装
            questionVO.setTitle(hzItemPool.getTitle());
            questionVO.setDifficulty(hzItemPool.getDifficulty());
            questionVO.setQuestionType(hzItemPool.getType());
            if (StrUtil.isNotBlank(hzItemPool.getTitleAnalysis())) {
                questionVO.setTitleAnalysis(hzItemPool.getTitleAnalysis());
            }
            if (StrUtil.isNotBlank(questionVO.getImageUrl())) {
                questionVO.setImageUrl(questionVO.getImageUrl());
            }
            String analysis = hzItemPool.getAnalysis();
            questionVO.setAnalysis(analysis);
            questionVO.setLevel(hzItemPool.getLevel());
            questionVO.setGroupCode(hzItemPool.getGroupCode());
            questionVO.setImageUrl(questionVO.getImageUrl());

            questionVO.setQuestionId(hzItemPool.getId());
            setAnswerVo(hzSubjects,hzItemPool,null,subjectVOList,answerVOList,hzItemPool.getAnswer(),subjectType);
            questionVO.setSubjectVOList(subjectVOList);
            questionVO.setAnswerVOList(answerVOList);
        }else {
            // 私有题库
            Map<String,Object> map = new HashMap<>();
            map.put("id",titleId);
            map.put("institution_id",organizationCode);
            QueryWrapper<HzItemPoolCustom> hzItemPoolCustomQueryWrapperOne = new QueryWrapper<>();
            hzItemPoolCustomQueryWrapperOne.allEq(map);
            HzItemPoolCustom hzItemPoolCustom = itemPoolCustomDao.selectOne(hzItemPoolCustomQueryWrapperOne);
            QueryWrapper<HzItemPoolCustom> hzItemPoolCustomQueryWrapper = new QueryWrapper<>();
            hzItemPoolCustomQueryWrapper.eq("group_code",hzItemPoolCustom.getGroupCode());
            List<HzItemPoolCustom> hzItemPoolCustomList = itemPoolCustomDao.selectList(hzItemPoolCustomQueryWrapper);
            List<Long> collect = hzItemPoolCustomList.stream().map(HzItemPoolCustom::getSubjectId).collect(Collectors.toList());
            // 获取归属题库信息
            QueryWrapper<HzSubject> hzSubjectQueryWrapper = new QueryWrapper<>();
            hzSubjectQueryWrapper.eq("institution_id",organizationCode).in("id",collect);
            List<HzSubject> hzSubjects = hzSubjectDao.selectList(hzSubjectQueryWrapper);

            // 返回数据封装
            questionVO.setTitle(hzItemPoolCustom.getTitle());
            questionVO.setDifficulty(hzItemPoolCustom.getDifficulty());
            questionVO.setQuestionType(hzItemPoolCustom.getType());
            questionVO.setGroupCode(hzItemPoolCustom.getGroupCode());
            questionVO.setImageUrl(hzItemPoolCustom.getImageUrl());
            questionVO.setQuestionId(hzItemPoolCustom.getId());
            if (StrUtil.isNotBlank(hzItemPoolCustom.getTitleAnalysis())) {
                questionVO.setTitleAnalysis(hzItemPoolCustom.getTitleAnalysis());
            }
            if (StrUtil.isNotBlank(questionVO.getImageUrl())) {
                questionVO.setImageUrl(questionVO.getImageUrl());
            }
            String analysis = hzItemPoolCustom.getAnalysis();
            questionVO.setAnalysis(analysis);
            setAnswerVo(hzSubjects,null,hzItemPoolCustom,subjectVOList,answerVOList,hzItemPoolCustom.getAnswer(),subjectType);
            questionVO.setSubjectVOList(subjectVOList);
            questionVO.setAnswerVOList(answerVOList);

        }
        QuestionResponseDTO questionResponseDTO = new QuestionResponseDTO();
        questionResponseDTO.setQuestionVO(questionVO);
        return CommonResult.success(questionResponseDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommonResult<Boolean> addTitleByExcel(MultipartFile file, QuestionRequestDTO questionRequestDTO) {

        try {
            SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();

            // 判断是添加公共题库还是私有题库
            Long userId = userDetails.getUserId();
            String organizationCode = userDetails.getInstitutionId();
            Long subjectId = questionRequestDTO.getSubjectId();

            List<SysRole> sysRoles = sysRoleDao.selectSysRoleByUserId(userId);
            List<Long> collect = sysRoles.stream().map(SysRole::getId).collect(Collectors.toList());

            Map<String,Object> map = new HashMap<>();
            map.put("id",subjectId);
            map.put("institution_id",organizationCode);
            QueryWrapper<HzSubject> subjectExcelQueryWrapper = new QueryWrapper<>();
            subjectExcelQueryWrapper.allEq(map);
            HzSubject hzSubject = hzSubjectDao.selectOne(subjectExcelQueryWrapper);
            if (hzSubject != null) {
                if (collect.contains(RoleEnum.ADMIN.getCode()) || !hzSubject.getSubjectType().equals(SubjectEnum.PUBLIC_SUB.getCode())) {
                    List<Long> questionList = new ArrayList<>();
                    EasyExcel.read(file.getInputStream(), SubjectExcel.class, new QuestionExcelListener(hzItemPoolDao, itemPoolCustomDao, hzSubject,questionList)).sheet().headRowNumber(2).doRead();
                    return CommonResult.success(true);
                }else {
                    return CommonResult.failed("您没有导入权限");
                }
            }else {
                return CommonResult.failed("题库不存在");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return CommonResult.failed();
        }

    }

    @Override
    public CommonResult<Boolean> removeTitleByTid(QuestionRequestDTO questionRequestDTO) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        Long userId = userDetails.getUserId();
        String organizationCode = userDetails.getInstitutionId();
        Long titleId = questionRequestDTO.getTitleId();
        Integer subjectType = questionRequestDTO.getSubjectType();

        if (titleId == null) {
            return CommonResult.failed("试题Id不能为空");
        }
        if (userId == null) {
            return CommonResult.failed("用户Id不能围殴空");
        }
        if (organizationCode == null) {
            return CommonResult.failed("机构码不能为空");
        }
        List<SysRole> sysRoles = sysRoleDao.selectSysRoleByUserId(userId);
        List<Long> collect = sysRoles.stream().map(SysRole::getId).collect(Collectors.toList());

        if (subjectType.equals(SubjectEnum.PUBLIC_SUB.getCode())) {
            if (collect.contains(RoleEnum.ADMIN.getCode())) {
                hzItemPoolDao.deleteById(titleId);
                return  CommonResult.success(true);
            }else {
                return CommonResult.failed("您没有删除公共试题的权限");
            }
        }else {
            Map<String,Object> map = new HashMap<>();
            map.put("id",titleId);
            map.put("institution_id",organizationCode);
            QueryWrapper<HzItemPoolCustom> hzItemPoolCustomQueryWrapper = new QueryWrapper<>();
            hzItemPoolCustomQueryWrapper.allEq(map);
            itemPoolCustomDao.delete(hzItemPoolCustomQueryWrapper);
            return  CommonResult.success(true);
        }
    }

    @Override
    public CommonResult<Boolean> deriveTitleToExcel(QuestionRequestDTO questionRequestDTO,HttpServletResponse response) {
        SelfUserEntity userDetails = (SelfUserEntity) SecurityContextHolder.getContext().getAuthentication() .getPrincipal();
        String institutionId = userDetails.getInstitutionId();
        Long subjectId = questionRequestDTO.getSubjectId();

        if (subjectId == null) {
            return CommonResult.failed("请选需要导出的题库");
        }
        // 只能导出私有题库，公共题库不允许导出
        QueryWrapper<HzItemPoolCustom> hzSubjectQueryWrapper = new QueryWrapper<>();
        Map<String,Object> map = new HashMap<>();
        map.put("subject_id",subjectId);
        map.put("institution_id",institutionId);
        List<HzItemPoolCustom> hzItemPoolCustomList = itemPoolCustomDao.selectList(hzSubjectQueryWrapper);
        if (CollUtil.isNotEmpty(hzItemPoolCustomList)) {
            try {
                response.setContentType("application/vnd.ms-excel");
                response.setCharacterEncoding("utf-8");
                String fileName = URLEncoder.encode("题库数据", "UTF-8");
                response.setHeader("Content-Disposition","attachment;filename=" + fileName + ".xlsx");
                ServletOutputStream outputStream = response.getOutputStream();
                EasyExcel.write(outputStream, SubjectExcel.class).sheet("试题列表").doWrite(hzItemPoolCustomList);
                return CommonResult.success(true);
            } catch (IOException e) {
                e.printStackTrace();
                return CommonResult.failed();
            }
        }else {
            return CommonResult.failed("导出失败，该题库下没有试题");
        }
    }

    @Override
    public void downTitleExcelFile(HttpServletRequest request, HttpServletResponse response) {
        ClassPathResource classPathResource = new ClassPathResource("excel/title.xlsx");
        try {

            if (classPathResource.getInputStream() != null) {
                String fileName = "title.xlsx";
                InputStream inputStream = classPathResource.getInputStream();
                response.reset();
                String userAgent = request.getHeader("User-Agent");
                if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
                    response.setHeader("Content-Disposition", "attachment;filename=\"" + URLEncoder.encode(fileName, "utf-8")+"\"");
                } else {
                    fileName = new String(fileName.getBytes("utf-8"),"ISO-8859-1"); // 下载的文件名显示编码处理
                    response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName+"\"");
                }
                response.addHeader("Access-Control-Allow-Origin", "*");
                response.addHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE");
                response.addHeader("Access-Control-Allow-Headers", "Content-Type");
                response.setContentType("application/x-msdownload;charset=UTF-8");
                response.setHeader("name", fileName);
                BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream());

                byte[] buffer = new byte[2048];
                int readlength = 0;
                while((readlength = inputStream.read(buffer)) != -1){
                    bos.write(buffer,0,readlength);
                }
                inputStream.close();
                bos.flush();
                bos.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     *
     * @param hzSubjects 题库集合
     * @param hzItemPool 公共试题对象
     * @param hzItemPoolCustom 私有试题对象
     * @param subjectVOList
     * @param answerVOList
     */
    private void setAnswerVo(List<HzSubject> hzSubjects,HzItemPool hzItemPool,HzItemPoolCustom hzItemPoolCustom
            ,List<SubjectRequestVO> subjectVOList,List<AnswerVO> answerVOList,String analysis,Integer subjectType) {


        hzSubjects.forEach(hzSubject -> {
            SubjectRequestVO subjectRequestVO = new SubjectRequestVO();
            subjectRequestVO.setSubjectId(hzSubject.getId());
            subjectRequestVO.setSubjectType(subjectType);
            subjectVOList.add(subjectRequestVO);
        });

        // 构建答案集合
        for (int i = 1; i <= 6; i++) {
            AnswerVO answerVO = null;
            switch (i) {
                case 1:
                    if (hzItemPool != null) {
                        if (StrUtil.isNotBlank(hzItemPool.getOptionA())) {
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPool.getOptionA());
                        }
                    }else {
                        if (StrUtil.isNotBlank(hzItemPoolCustom.getOptionA())){
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPoolCustom.getOptionA());
                        }
                    }
                    if (answerVO != null) {
                        if (analysis.contains("A")) {
                            answerVO.setIsAnalysis(0);
                        } else {
                            answerVO.setIsAnalysis(1);
                        }
                        answerVOList.add(answerVO);
                    }
                    break;
                case 2:
                    if (hzItemPool != null) {
                        if (StrUtil.isNotBlank(hzItemPool.getOptionB())) {
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPool.getOptionB());
                        }
                    }else {
                        if (StrUtil.isNotBlank(hzItemPoolCustom.getOptionB())){
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPoolCustom.getOptionB());
                        }
                    }
                    if (answerVO != null) {
                        if (analysis.contains("B")) {
                            answerVO.setIsAnalysis(0);
                        } else {
                            answerVO.setIsAnalysis(1);
                        }
                        answerVOList.add(answerVO);
                    }
                    break;
                case 3:
                    if (hzItemPool != null) {
                        if (StrUtil.isNotBlank(hzItemPool.getOptionC())) {
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPool.getOptionC());
                        }
                    }else {
                        if (StrUtil.isNotBlank(hzItemPoolCustom.getOptionC())){
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPoolCustom.getOptionC());
                        }
                    }
                    if (answerVO != null) {
                        if (analysis.contains("C")) {
                            answerVO.setIsAnalysis(0);
                        } else {
                            answerVO.setIsAnalysis(1);
                        }
                        answerVOList.add(answerVO);
                    }
                    break;
                case 4:
                    if (hzItemPool != null) {
                        if (StrUtil.isNotBlank(hzItemPool.getOptionD())) {
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPool.getOptionD());
                        }
                    }else {
                        if (StrUtil.isNotBlank(hzItemPoolCustom.getOptionD())){
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPoolCustom.getOptionD());
                        }
                    }
                    if (answerVO != null) {
                        if (analysis.contains("D")) {
                            answerVO.setIsAnalysis(0);
                        } else {
                            answerVO.setIsAnalysis(1);
                        }
                        answerVOList.add(answerVO);
                    }
                    break;
                case 5:
                    if (hzItemPool != null) {
                        if (StrUtil.isNotBlank(hzItemPool.getOptionE())) {
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPool.getOptionE());
                        }
                    }else {
                        if (StrUtil.isNotBlank(hzItemPoolCustom.getOptionE())){
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPoolCustom.getOptionE());
                        }
                    }
                    if (answerVO != null) {
                        if (analysis.contains("E")) {
                            answerVO.setIsAnalysis(0);
                        } else {
                            answerVO.setIsAnalysis(1);
                        }
                        answerVOList.add(answerVO);
                    }
                    break;
                case 6:
                    if (hzItemPool != null) {
                        if (StrUtil.isNotBlank(hzItemPool.getOptionF())) {
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPool.getOptionF());
                        }
                    }else {
                        if (StrUtil.isNotBlank(hzItemPoolCustom.getOptionF())){
                            answerVO = new AnswerVO();
                            answerVO.setAnswerContent(hzItemPoolCustom.getOptionF());
                        }
                    }
                    if (answerVO != null) {
                        if (analysis.contains("F")) {
                            answerVO.setIsAnalysis(0);
                        } else {
                            answerVO.setIsAnalysis(1);
                        }
                        answerVOList.add(answerVO);
                    }
                    break;
            }
        }

    }

    /**
     *
     * @param answerVOList 答案集合
     * @param type 0.共有 1.私有
     * @param stringBuilder 封装答案集合
     * @param hzItemPoolCustom 私有试题对象
     * @param hzItemPool 共有试题对象
     */
    private void setProperty(List<AnswerVO> answerVOList,Integer type,StringBuilder stringBuilder
            ,HzItemPoolCustom hzItemPoolCustom,HzItemPool hzItemPool) {

        for (int i = 0; i < answerVOList.size(); i++) {
            AnswerVO answerVO = answerVOList.get(i);
            switch (i) {
                case 0:
                    if (type.equals(1)) {
                        hzItemPoolCustom.setOptionA(answerVO.getAnswerContent());
                    } else {
                        hzItemPool.setOptionA(answerVO.getAnswerContent());
                    }
                    if (answerVO.getIsAnalysis() != null && answerVO.getIsAnalysis().equals(0)) {
                        stringBuilder.append("A");
                    }
                    break;
                case 1:
                    if (type.equals(1)) {
                        hzItemPoolCustom.setOptionB(answerVO.getAnswerContent());
                    } else {
                        hzItemPool.setOptionB(answerVO.getAnswerContent());
                    }
                    if (answerVO.getIsAnalysis() != null && answerVO.getIsAnalysis().equals(0)) {
                        stringBuilder.append("B");
                    }
                    break;
                case 2:
                    if (type.equals(1)) {
                        hzItemPoolCustom.setOptionC(answerVO.getAnswerContent());
                    } else {
                        hzItemPool.setOptionC(answerVO.getAnswerContent());
                    }
                    if (answerVO.getIsAnalysis() != null && answerVO.getIsAnalysis().equals(0)) {
                        stringBuilder.append("C");
                    }
                    break;
                case 3:
                    if (type.equals(1)) {
                        hzItemPoolCustom.setOptionD(answerVO.getAnswerContent());
                    } else {
                        hzItemPool.setOptionD(answerVO.getAnswerContent());
                    }
                    if (answerVO.getIsAnalysis() != null && answerVO.getIsAnalysis().equals(0)) {
                        stringBuilder.append("D");
                    }
                    break;
                case 4:
                    if (type.equals(1)) {
                        hzItemPoolCustom.setOptionE(answerVO.getAnswerContent());
                    } else {
                        hzItemPool.setOptionE(answerVO.getAnswerContent());
                    }
                    if (answerVO.getIsAnalysis() != null && answerVO.getIsAnalysis().equals(0)) {
                        stringBuilder.append("E");
                    }
                    break;
                case 5:
                    if (type.equals(1)) {
                        hzItemPoolCustom.setOptionF(answerVO.getAnswerContent());
                    } else {
                        hzItemPool.setOptionF(answerVO.getAnswerContent());
                    }
                    if (answerVO.getIsAnalysis() != null && answerVO.getIsAnalysis().equals(0)) {
                        stringBuilder.append("F");
                    }
                    break;
            }
        }
    }
}
