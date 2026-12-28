package com.mynote.mapper;

import com.mynote.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);
    
    /**
     * 注册新用户
     */
    int insert(User user);
    
    /**
     * 根据ID查询用户
     */
    User findById(@Param("id") Integer id);
    
    /**
     * 更新用户密码
     */
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
    
    /**
     * 更新用户个人信息
     */
    int updateUserProfile(User user);
    
    /**
     * 分页查询用户列表（管理端）
     */
    List<User> findUsersByPage(
        @Param("studentId") String studentId,
        @Param("realName") String realName,
        @Param("role") String role,
        @Param("className") String className,
        @Param("major") String major,
        @Param("offset") Integer offset,
        @Param("limit") Integer limit
    );
    
    /**
     * 查询符合条件的用户总数
     */
    Integer countUsersByCondition(
        @Param("studentId") String studentId,
        @Param("realName") String realName,
        @Param("role") String role,
        @Param("className") String className,
        @Param("major") String major
    );
    
    /**
     * 添加用户
     */
    int addUser(User user);
    
    /**
     * 更新用户信息
     */
    int updateUser(User user);
    
    /**
     * 删除用户
     */
    int deleteUser(@Param("id") Integer id);
    
    /**
     * 禁用/启用用户
     */
    int updateUserDisabledStatus(@Param("id") Integer id, @Param("isDisabled") String isDisabled);
    
    /**
     * 根据角色查询一个用户（用于获取测试账号）
     */
    User findOneByRole(@Param("role") String role);
}