package com.example.rbac.mapper;

import com.example.rbac.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户数据访问层。
 * 这里同时演示了「分页查询」的两种写法：LIMIT 分页 + COUNT 总数。
 */
@Mapper
public interface UserMapper {

    /** 登录时按用户名查用户。 */
    @Select("SELECT id, username, password, nickname, status, create_time " +
            "FROM sys_user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    /**
     * 分页查询用户列表。
     * LIMIT #{offset}, #{size}：offset 是起始行，size 是每页条数。
     * 面试可讲：数据量大时深分页（offset 很大）会变慢，可改用「游标/延迟关联」优化。
     */
    @Select("SELECT id, username, nickname, status, create_time " +
            "FROM sys_user ORDER BY id LIMIT #{offset}, #{size}")
    List<User> selectPage(@Param("offset") int offset, @Param("size") int size);

    /** 统计用户总数（分页需要知道总页数）。 */
    @Select("SELECT COUNT(1) FROM sys_user")
    long count();
}
