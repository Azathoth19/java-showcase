-- =====================================================================
-- RBAC 权限模型数据库设计（MySQL）
-- ★ 这份 SQL 体现「数据模型设计 + 经典 RBAC 建模」能力，是岗位2的核心考点
-- =====================================================================
--
-- 【发现问题】系统里不同用户能看的菜单/能做的操作不一样，如果给每个用户
-- 单独写一堆 if(user==admin) 判断，权限一变就要改代码，无法维护。
--
-- 【理解问题】业界公认解法是 RBAC（Role-Based Access Control，基于角色的访问控制）：
--   - 把「权限」挂在「角色」上，再把「角色」分配给「用户」。
--   - 用户 → 角色 → 菜单/权限，中间用两张「关联表」连接，形成多对多关系。
--
-- 【解释问题】为什么是 5 张表而不是 3 张？
--   因为「用户-角色」和「角色-菜单」都是多对多，必须用中间表拆解，否则会产生数据冗余。

-- 1. 用户表
CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（生产环境应存 BCrypt 加密值）',
    nickname    VARCHAR(50)  COMMENT '昵称',
    status      TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 角色表
CREATE TABLE sys_role (
    id        BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称（如：管理员）',
    role_key  VARCHAR(50) NOT NULL COMMENT '角色标识（如：admin）',
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 菜单表（这里把「菜单」和「接口权限标识」放一起，perms 就是权限字符串）
CREATE TABLE sys_menu (
    id        BIGINT PRIMARY KEY AUTO_INCREMENT,
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    perms     VARCHAR(100) COMMENT '权限标识，如 system:user:list（接口权限校验用它）',
    UNIQUE KEY uk_perms (perms)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单/权限表';

-- 4. 用户-角色关联表（多对多）
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 5. 角色-菜单关联表（多对多）
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ---------------------------------------------------------------------
-- 种子数据：管理员 admin / 123456，拥有「用户管理」权限
-- ---------------------------------------------------------------------
INSERT INTO sys_user(username, password, nickname, status) VALUES ('admin', '123456', '管理员', 1);
INSERT INTO sys_role(role_name, role_key) VALUES ('管理员', 'admin');
INSERT INTO sys_menu(menu_name, perms) VALUES ('用户管理', 'system:user:list');
INSERT INTO sys_menu(menu_name, perms) VALUES ('角色管理', 'system:role:list');

INSERT INTO sys_user_role(user_id, role_id) VALUES (1, 1);
INSERT INTO sys_role_menu(role_id, menu_id) VALUES (1, 1);
INSERT INTO sys_role_menu(role_id, menu_id) VALUES (1, 2);
