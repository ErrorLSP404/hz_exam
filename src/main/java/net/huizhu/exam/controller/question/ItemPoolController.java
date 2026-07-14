package net.huizhu.exam.controller.question;

import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.question.dto.QuestionRequestDTO;
import net.huizhu.exam.controller.question.dto.QuestionResponseDTO;
import net.huizhu.exam.core.service.IHzItemPoolCustomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/question")
public class ItemPoolController {

    @Autowired
    private IHzItemPoolCustomService iHzItemPoolCustomService;

    /**
     * 添加试题
     * @param questionRequestDTO
     * @return
     */
    @PostMapping("/addQuestion")
    public CommonResult<Boolean> addQuestion(@RequestBody QuestionRequestDTO questionRequestDTO) {
        return iHzItemPoolCustomService.addQuestion(questionRequestDTO);
    }

    // 试题分页展示（带搜索）
    @PostMapping("/getQuestionList")
    public CommonResult<QuestionResponseDTO> getQuestionList(@RequestBody QuestionRequestDTO questionRequestDTO) {
        return iHzItemPoolCustomService.getQuestionList(questionRequestDTO);
    }

    /**
     * 修改数据回填
     */
    @PostMapping("/getQuestionById")
    public CommonResult<QuestionResponseDTO> getQuestionById(@RequestBody QuestionRequestDTO questionRequestDTO) {
        return iHzItemPoolCustomService.getQuestionById(questionRequestDTO);
    }

    /**
     * excel批量导入试题
     */
    @PostMapping("/addTitleByExcel")
    public CommonResult<Boolean> addTitleByExcel(MultipartFile file,Long subjectId) {
        QuestionRequestDTO questionRequestDTO = new QuestionRequestDTO();
        questionRequestDTO.setSubjectId(subjectId);
        return iHzItemPoolCustomService.addTitleByExcel(file,questionRequestDTO);
    }

    /**
     *  试题批量删除
     */
    @PostMapping("/removeTitleByTid")
    public CommonResult<Boolean> removeTitleByTid(@RequestBody QuestionRequestDTO questionRequestDTO) {
        return iHzItemPoolCustomService.removeTitleByTid(questionRequestDTO);
    }

    /**
     * 试题模板下载
     */
    @PostMapping("/downTitleExcelFile")
    public void downTitleExcelFile(HttpServletRequest request, HttpServletResponse response) {
        iHzItemPoolCustomService.downTitleExcelFile(request,response);
    }

}
