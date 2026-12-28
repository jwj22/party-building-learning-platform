package com.mynote.service.serviceImpl;

import com.mynote.entity.User;
import com.mynote.mapper.UserMapper;
import com.mynote.service.UserService;
import com.mynote.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public User login(String username, String password, String role) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        
        // 验证密码和角色
        if (PasswordUtil.matches(password, user.getPassword()) && user.getRole().equals(role)) {
            // 历史明文密码登录成功后自动升级为 BCrypt 哈希
            if (!PasswordUtil.isEncoded(user.getPassword())) {
                String encoded = PasswordUtil.encode(password);
                userMapper.updatePassword(user.getId(), encoded);
                user.setPassword(encoded);
            }
            return user;
        }
        return null;
    }
    
    @Override
    public User register(String username, String password) {
        // 检查用户是否已存在
        User existUser = userMapper.findByUsername(username);
        if (existUser != null) {
            return null;
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.encode(password));
        user.setRole("学生");
        user.setCreateTime(new Date());
        user.setIsDisabled("否");
        
        // 保存用户
        userMapper.insert(user);
        
        return user;
    }
    
    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    @Override
    public User findById(Integer id) {
        return userMapper.findById(id);
    }
    
    @Override
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            return false;
        }
        
        userMapper.updatePassword(userId, PasswordUtil.encode(newPassword));
        return true;
    }
    
    @Override
    public boolean updateUserProfile(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        
        User existUser = userMapper.findById(user.getId());
        if (existUser == null) {
            return false;
        }
        
        userMapper.updateUserProfile(user);
        return true;
    }
    
    @Override
    public Map<String, Object> getUserList(
        String studentId,
        String realName,
        String role,
        String className,
        String major,
        Integer pageNumber,
        Integer pageSize
    ) {
        Map<String, Object> result = new HashMap<>();
        
        // 计算偏移量
        Integer offset = (pageNumber - 1) * pageSize;
        
        // 查询总数
        Integer total = userMapper.countUsersByCondition(studentId, realName, role, className, major);
        
        // 查询用户列表
        List<User> users = userMapper.findUsersByPage(studentId, realName, role, className, major, offset, pageSize);
        
        result.put("total", total);
        result.put("users", users);
        result.put("pageNumber", pageNumber);
        result.put("pageSize", pageSize);
        
        return result;
    }
    
    @Override
    public User addUser(User user) {
        if (user == null) {
            return null;
        }
        
        // 检查用户名是否已存在
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            return null;
        }
        
        // 设置默认值
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("123456");
        }
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setCreateTime(new Date());
        if (user.getIsDisabled() == null) {
            user.setIsDisabled("否");
        }
        
        userMapper.addUser(user);
        return user;
    }
    
    @Override
    public boolean updateUser(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        
        User existUser = userMapper.findById(user.getId());
        if (existUser == null) {
            return false;
        }
        
        userMapper.updateUser(user);
        return true;
    }
    
    @Override
    public boolean deleteUser(Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        userMapper.deleteUser(userId);
        return true;
    }
    
    @Override
    public boolean updateUserDisabledStatus(Integer userId, String isDisabled) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        userMapper.updateUserDisabledStatus(userId, isDisabled);
        return true;
    }
    
    @Override
    public Map<String, Object> getTestAccounts() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取每个身份的一个测试账号（只返回用户名，不返回密码或哈希）
        User student = userMapper.findOneByRole("学生");
        User clubManager = userMapper.findOneByRole("负责人");
        User admin = userMapper.findOneByRole("管理员");
        
        Map<String, Object> accounts = new HashMap<>();
        
        if (student != null) {
            Map<String, String> studentAccount = new HashMap<>();
            studentAccount.put("username", student.getUsername());
            accounts.put("学生", studentAccount);
        }
        
        if (clubManager != null) {
            Map<String, String> clubManagerAccount = new HashMap<>();
            clubManagerAccount.put("username", clubManager.getUsername());
            accounts.put("负责人", clubManagerAccount);
        }
        
        if (admin != null) {
            Map<String, String> adminAccount = new HashMap<>();
            adminAccount.put("username", admin.getUsername());
            accounts.put("管理员", adminAccount);
        }
        
        result.put("accounts", accounts);
        return result;
    }
}

