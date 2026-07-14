package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.core.entity.HzUserExamInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-10
 */
public interface HzUserExamInfoDao extends BaseMapper<HzUserExamInfo> {


    public List<UserExamInfoVo> getUserExamInfoAll(@Param(Constants.WRAPPER) Wrapper<HzUserExamInfo> queryWrapper);


}
