package com.team9.fitness.mapper;

import com.team9.fitness.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户Mapper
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
}

