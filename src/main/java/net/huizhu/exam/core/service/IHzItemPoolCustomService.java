package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.question.dto.QuestionRequestDTO;
import net.huizhu.exam.controller.question.dto.QuestionResponseDTO;
import net.huizhu.exam.core.entity.HzItemPoolCustom;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试题目表 服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface IHzItemPoolCustomService extends IService<HzItemPoolCustom> {

    public List<HzItemPoolCustom> randomByType(Map<String,Object> map);

    /**
     * 添加试题
     */
    public CommonResult<Boolean> addQuestion(QuestionRequestDTO questionRequestDTO);

    /**
     * 获取试题列表(分页)
     */
    public CommonResult<QuestionResponseDTO> getQuestionList(QuestionRequestDTO questionRequestDTO);

    /**
     * 修改数据回填
     */
    public CommonResult<QuestionResponseDTO> getQuestionById(QuestionRequestDTO questionRequestDTO);

    /**
     * excel导入试题
     */
    public CommonResult<Boolean> addTitleByExcel(MultipartFile file, QuestionRequestDTO questionRequestDTO);
    /**
     * 批量删除试题
     */
    public CommonResult<Boolean> removeTitleByTid(QuestionRequestDTO questionRequestDTO);

    /**
     * excel导出试题
     */
    public CommonResult<Boolean> deriveTitleToExcel(QuestionRequestDTO questionRequestDTO,HttpServletResponse response);
    /**
     * 模板下载
     */
    public void downTitleExcelFile(HttpServletRequest request, HttpServletResponse response);
}
