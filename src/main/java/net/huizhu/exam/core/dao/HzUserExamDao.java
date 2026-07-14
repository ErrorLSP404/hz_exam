package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.core.entity.HzUserExam;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 考试记录 Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-10
 */
public interface HzUserExamDao extends BaseMapper<HzUserExam> {


    public List<UserExamVo> getUserExamAll(@Param(Constants.WRAPPER)Wrapper<UserExamVo> queryWrapper);
    /**
     * 自定义sql分页
     * @param page
     * @param queryWrapper 看这里看这里，如果自定义的方法中需要用到wrapper查询条件，需要这样写
     * @return
     */
    public IPage<UserExamVo> getUserExamPage(IPage<UserExamVo> page, @Param(Constants.WRAPPER) Wrapper<UserExamVo> queryWrapper);

    public IPage<UserExamVo> getExamPage(IPage<UserExamVo> page, @Param(Constants.WRAPPER) Wrapper<UserExamVo> queryWrapper);
}
