package net.huizhu.exam.core.service.Impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.controller.exam.vo.UserExamVo;
import net.huizhu.exam.core.dao.HzUserExamDao;
import net.huizhu.exam.core.entity.HzUserExam;
import net.huizhu.exam.core.service.IHzUserExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 考试记录 服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class HzUserExamServiceImpl extends ServiceImpl<HzUserExamDao, HzUserExam> implements IHzUserExamService {

    @Autowired
    private HzUserExamDao userExamDao;

    @Override
    public IPage<UserExamVo> getUserExamPage(IPage<UserExamVo> page, Wrapper<UserExamVo> queryWrapper) {
        return userExamDao.getUserExamPage(page,queryWrapper);
    }

    @Override
    public IPage<UserExamVo> getExamPage(IPage<UserExamVo> page, Wrapper<UserExamVo> queryWrapper) {
        return userExamDao.getExamPage(page,queryWrapper);
    }

    @Override
    public List<UserExamVo> getUserExamAll(Wrapper<UserExamVo> queryWrapper) {
        return userExamDao.getUserExamAll(queryWrapper);
    }
}
