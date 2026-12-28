package com.example.rbac.mapper;

import com.example.rbac.model.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色数据访问层。
 */
@Mapper
public interface RoleMapper {

    /** 查用户拥有的所有角色（通过 sys_user_role 关联表）。 */
    @Select("SELECT r.id, r.role_name, r.role_key FROM sys_role r " +
            "JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Role> selectRolesByUserId(@Param("userId") long userId);
}
