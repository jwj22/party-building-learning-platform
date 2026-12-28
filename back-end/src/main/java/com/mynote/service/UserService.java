package com.mynote.service;

import com.mynote.entity.User;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户登录
     */
    User login(String username, String password, String role);
    
    /**
     * 用户注册
     */
    User register(String username, String password);
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);
    
    /**
     * 根据ID查询用户
     */
    User findById(Integer id);
    
    /**
     * 修改密码
     */
    boolean changePassword(Integer userId, String oldPassword, String newPassword);
    
    /**
     * 更新用户个人信息
     */
    boolean updateUserProfile(User user);
    
    /**
     * 分页查询用户列表（管理端）
     */
    Map<String, Object> getUserList(
        String studentId,
        String realName,
        String role,
        String className,
        String major,
        Integer pageNumber,
        Integer pageSize
    );
    
    /**
     * 添加用户（管理端）
     */
    User addUser(User user);
    
    /**
     * 编辑用户（管理端）
     */
    boolean updateUser(User user);
    
    /**
     * 删除用户（管理端）
     */
    boolean deleteUser(Integer userId);
    
    /**
     * 禁用/启用用户
     */
    boolean updateUserDisabledStatus(Integer userId, String isDisabled);
    
    /**
     * 获取测试账号（每个身份一个）
     */
    Map<String, Object> getTestAccounts();
}

