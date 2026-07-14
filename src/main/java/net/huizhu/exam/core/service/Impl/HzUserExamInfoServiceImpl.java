package net.huizhu.exam.core.service.Impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.controller.exam.vo.UserExamInfoVo;
import net.huizhu.exam.core.dao.HzUserExamInfoDao;
import net.huizhu.exam.core.entity.HzUserExamInfo;
import net.huizhu.exam.core.service.IHzUserExamInfoService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-10
 */
@Service
public class HzUserExamInfoServiceImpl extends ServiceImpl<HzUserExamInfoDao, HzUserExamInfo> implements IHzUserExamInfoService {

    @Autowired
    HzUserExamInfoDao hzUserExamInfoDao;

    @Override
    public List<UserExamInfoVo> getUserExamInfoAll(@Param(Constants.WRAPPER) Wrapper<HzUserExamInfo> queryWrapper) {
        return hzUserExamInfoDao.getUserExamInfoAll(queryWrapper);
    }
}
