package net.huizhu.exam.core.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.huizhu.exam.core.dao.HzItemPoolDao;
import net.huizhu.exam.core.entity.HzItemPool;
import net.huizhu.exam.core.service.IHzItemPoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试题目表 服务实现类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
@Service
public class HzItemPoolServiceImpl extends ServiceImpl<HzItemPoolDao, HzItemPool> implements IHzItemPoolService {

    @Autowired
    private HzItemPoolDao itemPoolDao;

    @Override
    public List<HzItemPool> randomByType(Map<String, Object> map) {
        return itemPoolDao.randomByType(map);
    }
}
