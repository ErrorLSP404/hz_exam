package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.core.entity.HzUserExam;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * <p>
 * 考试记录 服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface IHzUserExamService extends IService<HzUserExam> {

    public IPage<UserExamVo> getUserExamPage(IPage<UserExamVo> page, @Param(Constants.WRAPPER) Wrapper<UserExamVo> queryWrapper);

    public IPage<UserExamVo> getExamPage(IPage<UserExamVo> page, @Param(Constants.WRAPPER) Wrapper<UserExamVo> queryWrapper);

    public List<UserExamVo> getUserExamAll(@Param(Constants.WRAPPER)Wrapper<UserExamVo> queryWrapper);

}
