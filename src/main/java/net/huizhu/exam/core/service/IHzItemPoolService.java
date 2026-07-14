package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.core.entity.HzItemPool;

import java.util.List;
import java.util.Map;


/**
 * <p>
 * 考试题目表 服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface IHzItemPoolService extends IService<HzItemPool> {

    /**
     * 随机出题
     * @param map
     * @return
     */
    public List<HzItemPool> randomByType(Map<String,Object> map);

}
