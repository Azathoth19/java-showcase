package com.example.rbac.model;

/**
 * 菜单/权限实体，对应 sys_menu 表。
 *
 * perms 字段就是「权限标识」字符串（如 system:user:list），
 * 接口权限校验时用它和用户实际拥有的权限做比对。
 */
public class Menu {

    private Long id;
    private String menuName;
    private String perms;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }

    public String getPerms() { return perms; }
    public void setPerms(String perms) { this.perms = perms; }
}
