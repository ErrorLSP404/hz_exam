package net.huizhu.exam.core.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.huizhu.exam.core.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 角色表 Mapper 接口
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface SysRoleDao extends BaseMapper<SysRole> {

    /**
     * 根据用户ID获取角色集合
     * @param userid
     * @return
     */
    public List<SysRole> selectSysRoleByUserId(Long userid);


    @Select("SELECT r.id,r.role_name as roleName FROM sys_menu_role m LEFT JOIN sys_role r ON m.role_id = r.id WHERE menu_id = #{id}")
    public List<SysRole> selectByMenu(@Param("id") Long menuId);

}
