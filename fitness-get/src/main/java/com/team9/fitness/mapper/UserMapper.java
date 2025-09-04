package com.team9.fitness.mapper;

import com.team9.fitness.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户数据访问层接口
 * 
 * 提供用户数据的CRUD操作：
 * - 用户注册：插入新用户记录
 * - 用户登录：验证用户名和密码
 * - 用户查询：根据ID、用户名查询用户信息
 * - 用户管理：更新、删除用户信息
 * 
 * 数据库操作：
 * - 使用MyBatis注解方式定义SQL
 * - 支持自动生成主键
 * - 提供用户名唯一性检查
 */
@Mapper
public interface UserMapper {

    /**
     * 插入用户
     */
    @Insert("INSERT INTO user (username, password) VALUES (#{username}, #{password})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User selectById(Long id);

    /**
     * 根据用户名和密码查询用户记录数量
     */
    @Select("SELECT COUNT(*) FROM user WHERE username = #{username} AND password = #{password}")
    Long judge(@Param("username") String username, @Param("password") String password);

    /**
     * 根据用户名查询用户记录数量
     */
    @Select("SELECT COUNT(*) FROM user WHERE username = #{username}")
    Long countByUsername(String username);

    /**
     * 根据用户名查找用户
     */
    @Select("SELECT * FROM user WHERE username = #{username}")
    User selectByUsername(String username);

    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM user")
    List<User> selectAll();

    /**
     * 更新用户
     */
    @Update("UPDATE user SET username = #{username}, password = #{password} WHERE id = #{id}")
    int update(User user);

    /**
     * 删除用户
     */
    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 根据用户ID更新用户名
     */
    @Update("UPDATE user SET username = #{username} WHERE id = #{userId}")
    int updateUsernameByUserId(@Param("userId") Long userId, @Param("username") String username);
}
