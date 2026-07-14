package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.common.api.CommonResult;
import net.huizhu.exam.controller.subject.dto.SubjectRequestDTO;
import net.huizhu.exam.controller.subject.dto.SubjectResponseDTO;
import net.huizhu.exam.controller.subject.vo.SubjectVO;
import net.huizhu.exam.core.entity.HzSubject;
/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface IHzSubjectService extends IService<HzSubject> {

    /**
     * 分页获取题库列表（带搜索）
     */
    public CommonResult<SubjectResponseDTO> getSubjectList(SubjectRequestDTO subjectRequestDTO);


    /**
     * 创建/编辑题库（编辑还未写）
     */
    public CommonResult<Boolean> addSubject(SubjectRequestDTO subjectRequestDTO);

    /**
     * 删除题库（带题目）
     */
    public CommonResult<Boolean> removeSubject(SubjectRequestDTO subjectRequestDTO);

    /**
     * 题库数据回填
     */
    public CommonResult<SubjectResponseDTO> getSubjectBySubId(SubjectRequestDTO subjectRequestDTO);

    /**
     * 试题页面获取题库列表
     */
    public CommonResult<SubjectResponseDTO> getSubjectListByRid(SubjectRequestDTO subjectRequestDTO);


}
