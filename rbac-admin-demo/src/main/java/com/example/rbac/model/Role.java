package com.example.rbac.model;

/**
 * 角色实体，对应 sys_role 表。
 */
public class Role {

    private Long id;
    private String roleName;
    private String roleKey;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getRoleKey() { return roleKey; }
    public void setRoleKey(String roleKey) { this.roleKey = roleKey; }
}
