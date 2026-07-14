package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.core.entity.HzUserExamInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-10
 */
public interface IHzUserExamInfoService extends IService<HzUserExamInfo> {


    public List<UserExamInfoVo> getUserExamInfoAll(@Param(Constants.WRAPPER) Wrapper<HzUserExamInfo> queryWrapper);
}
