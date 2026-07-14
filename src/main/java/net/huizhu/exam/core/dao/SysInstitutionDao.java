package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.huizhu.exam.core.entity.SysInstitution;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface SysInstitutionDao extends BaseMapper<SysInstitution> {

    public SysInstitution getInstitutionByuser(Long userid);

}
