package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.huizhu.exam.core.entity.HzItemPoolCustom;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考试题目表 Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface HzItemPoolCustomDao extends BaseMapper<HzItemPoolCustom> {


    public List<HzItemPoolCustom> randomByType(Map<String,Object> map);

}
