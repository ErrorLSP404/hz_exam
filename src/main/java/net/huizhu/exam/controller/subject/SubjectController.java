package net.huizhu.exam.controller.subject;

import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.subject.dto.SubjectRequestDTO;
import net.huizhu.exam.controller.subject.dto.SubjectResponseDTO;
import net.huizhu.exam.core.service.IHzSubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subject")
public class SubjectController {

    @Autowired
    private IHzSubjectService iHzSubjectService;

    /**
     * 分页获取题库列表（带搜索）
     */
    @PostMapping("/getSubjectList")
    public CommonResult<SubjectResponseDTO> getSubjectList(@RequestBody SubjectRequestDTO subjectRequestDTO) {
        return iHzSubjectService.getSubjectList(subjectRequestDTO);
    }

    /**
     * 创建/编辑题库
     */
    @PostMapping("/addSubject")
    public CommonResult<Boolean> addSubject(@RequestBody SubjectRequestDTO subjectRequestDTO) {
        return iHzSubjectService.addSubject(subjectRequestDTO);
    }


    /**
     * 删除题库（带题目）公共题库不能删除
     */
    @PostMapping("/removeSubject")
    public CommonResult<Boolean> removeSubject(@RequestBody SubjectRequestDTO subjectRequestDTO) {
        return iHzSubjectService.removeSubject(subjectRequestDTO);
    }

    /**
     * 获取题库回填数据
     */
    @PostMapping("/getSubjectBySubId")
    public CommonResult<SubjectResponseDTO> getSubjectBySubId(@RequestBody SubjectRequestDTO subjectRequestDTO) {
        return iHzSubjectService.getSubjectBySubId(subjectRequestDTO);
    }

    /**
     * 试题页面获取题库列表
     */
    @PostMapping("/getSubjectListByRid")
    public CommonResult<SubjectResponseDTO> getSubjectListByRid(@RequestBody SubjectRequestDTO subjectRequestDTO) {
        return iHzSubjectService.getSubjectListByRid(subjectRequestDTO);
    }
}
