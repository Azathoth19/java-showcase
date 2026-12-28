package com.example.rbac.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜单/权限数据访问层。
 *
 * ★ 这是 RBAC 最关键的一条 SQL：通过三表 JOIN，查出某个用户拥有的全部「权限标识」。
 *   用户 → sys_user_role → sys_role → sys_role_menu → sys_menu.perms
 */
@Mapper
public interface MenuMapper {

    /**
     * 查用户的权限标识集合（如 ["system:user:list", "system:role:list"]）。
     * DISTINCT 去重：一个用户可能有多个角色，多个角色可能有重复权限。
     */
    @Select("SELECT DISTINCT m.perms FROM sys_menu m " +
            "JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "JOIN sys_user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.perms IS NOT NULL AND m.perms != ''")
    List<String> selectPermsByUserId(@Param("userId") long userId);
}
