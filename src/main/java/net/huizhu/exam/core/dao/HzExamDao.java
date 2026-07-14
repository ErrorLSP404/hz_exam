package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import net.huizhu.exam.core.entity.HzExam;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface HzExamDao extends BaseMapper<HzExam> {

    /**
     * 自定义sql分页
     * @param page
     * @param queryWrapper 看这里看这里，如果自定义的方法中需要用到wrapper查询条件，需要这样写
     * @return
     */
    public IPage<HzExam> getExamPage(IPage<HzExam> page, @Param(Constants.WRAPPER) Wrapper<HzExam> queryWrapper);

    /**
     * 获取正在考试组的列表
     */
    public List<HzExam> getExamBygroupId(String groupid);

    /**
     * 获取未开始考试组的列表
     */
    public List<HzExam> getNSExamBygroupId(String groupid);


}
