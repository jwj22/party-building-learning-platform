package com.mynote.controller;

import com.mynote.entity.User;
import com.mynote.service.UserService;
import com.mynote.util.FileUploadUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private com.mynote.util.JwtUtils jwtUtils;  // 注入 JWT 工具类

    @Autowired
    private UserService userService;
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.url-prefix}")
    private String urlPrefix;
    
    @Value("${file.upload.max-size}")
    private long maxSize;


    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String username,
                                     @RequestParam String password,
                                     @RequestParam String role) {
        Map<String, Object> result = new HashMap<>();
        User user = userService.login(username, password, role);
        if (user != null) {
            String token = jwtUtils.generateToken(user.getId());   // 生成 token
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("username", user.getUsername());
            data.put("role", user.getRole());
            data.put("token", token);                              // 返回 token
            result.put("success", true);
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "用户名、密码或角色错误");
        }
        return result;
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();
        
        User user = userService.register(username, password);
        if (user != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("username", user.getUsername());
            data.put("role", user.getRole());
            
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "用户名已存在");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public Map<String, Object> changePassword(
            @RequestParam Integer userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        Map<String, Object> result = new HashMap<>();
        
        boolean success = userService.changePassword(userId, oldPassword, newPassword);
        if (success) {
            result.put("success", true);
            result.put("message", "密码修改成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "原密码错误或用户不存在");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 获取用户个人信息
     */
    @PostMapping("/getUserProfile")
    public Map<String, Object> getUserProfile(@RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        
        User user = userService.findById(userId);
        if (user != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("username", user.getUsername());
            data.put("role", user.getRole());
            data.put("realName", user.getRealName());
            data.put("studentId", user.getStudentId());
            data.put("className", user.getClassName());
            data.put("major", user.getMajor());
            data.put("phone", user.getPhone());
            data.put("email", user.getEmail());
            data.put("avatar", user.getAvatar());
            data.put("bio", user.getBio());
            
            result.put("success", true);
            result.put("message", "获取用户信息成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "用户不存在");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 更新用户个人信息
     */
    @PostMapping("/updateUserProfile")
    public Map<String, Object> updateUserProfile(
            @RequestParam Integer userId,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String bio) {
        Map<String, Object> result = new HashMap<>();
        
        User user = new User();
        user.setId(userId);
        user.setRealName(realName == null || realName.isEmpty() ? null : realName);
        user.setStudentId(studentId == null || studentId.isEmpty() ? null : studentId);
        user.setClassName(className == null || className.isEmpty() ? null : className);
        user.setMajor(major == null || major.isEmpty() ? null : major);
        user.setPhone(phone == null || phone.isEmpty() ? null : phone);
        user.setEmail(email == null || email.isEmpty() ? null : email);
        user.setAvatar(avatar == null || avatar.isEmpty() ? null : avatar);
        user.setBio(bio == null || bio.isEmpty() ? null : bio);
        
        boolean success = userService.updateUserProfile(user);
        if (success) {
            result.put("success", true);
            result.put("message", "个人信息更新成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "个人信息更新失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/uploadAvatar")
    public Map<String, Object> uploadAvatar(
            @RequestParam Integer userId,
            @RequestParam MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        if (file == null || file.isEmpty()) {
            result.put("success", false);
            result.put("message", "请选择要上传的文件");
            result.put("data", null);
            return result;
        }
        
        if (file.getSize() > maxSize) {
            result.put("success", false);
            result.put("message", "文件大小不能超过" + (maxSize / 1024 / 1024) + "MB");
            result.put("data", null);
            return result;
        }
        
        String contentType = file.getContentType();
        if (!contentType.startsWith("image/")) {
            result.put("success", false);
            result.put("message", "请上传图片文件");
            result.put("data", null);
            return result;
        }
        
        try {
            byte[] fileBytes = file.getBytes();
            String avatarUrl = FileUploadUtil.uploadAvatar(
                    fileBytes,
                    uploadPath,
                    urlPrefix);
            
            if (avatarUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                result.put("data", null);
                return result;
            }
            
            // 获取用户信息并删除旧头像
            User user = userService.findById(userId);
            if (user != null && user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                FileUploadUtil.deleteFile(user.getAvatar(), uploadPath, urlPrefix);
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("avatarUrl", avatarUrl);
            
            result.put("success", true);
            result.put("message", "头像上传成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "头像上传异常");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 管理端：分页查询用户列表
     */
    
    @PostMapping("/admin/getUserList")
    public Map<String, Object> getUserList(
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String major,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> data = userService.getUserList(studentId, realName, role, className, major, pageNumber, pageSize);
        
        result.put("success", true);
        result.put("message", "获取用户列表成功");
        result.put("data", data);
        
        return result;
    }

    /**
     * 管理端：添加用户
     */
    @PostMapping("/admin/addUser")
    public Map<String, Object> addUser(
            @RequestParam String username,
            @RequestParam(required = false) String realName,
            @RequestParam String role,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String bio) {
        Map<String, Object> result = new HashMap<>();
        
        User user = new User();
        user.setUsername(username);
        user.setPassword("123456");
        user.setRole(role);
        user.setRealName(realName);
        user.setStudentId(studentId);
        user.setClassName(className);
        user.setMajor(major);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAvatar(avatar);
        user.setBio(bio);
        user.setIsDisabled("否");
        
        User newUser = userService.addUser(user);
        if (newUser != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", newUser.getId());
            data.put("username", newUser.getUsername());
            
            result.put("success", true);
            result.put("message", "添加用户成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "添加用户失败，用户名可能已存在");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 管理端：编辑用户
     */
    @PostMapping("/admin/updateUser")
    public Map<String, Object> updateUser(
            @RequestParam Integer userId,
            @RequestParam String username,
            @RequestParam String role,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String bio) {
        Map<String, Object> result = new HashMap<>();
        
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        user.setRole(role);
        user.setRealName(realName);
        user.setStudentId(studentId);
        user.setClassName(className);
        user.setMajor(major);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAvatar(avatar);
        user.setBio(bio);
        
        boolean success = userService.updateUser(user);
        if (success) {
            result.put("success", true);
            result.put("message", "编辑用户成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "编辑用户失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 管理端：删除用户
     */
    @PostMapping("/admin/deleteUser")
    public Map<String, Object> deleteUser(@RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        
        boolean success = userService.deleteUser(userId);
        if (success) {
            result.put("success", true);
            result.put("message", "删除用户成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除用户失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 管理端：禁用/启用用户
     */
    @PostMapping("/admin/updateUserDisabledStatus")
    public Map<String, Object> updateUserDisabledStatus(
            @RequestParam Integer userId,
            @RequestParam String isDisabled) {
        Map<String, Object> result = new HashMap<>();
        
        boolean success = userService.updateUserDisabledStatus(userId, isDisabled);
        if (success) {
            result.put("success", true);
            result.put("message", "更新用户状态成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "更新用户状态失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 获取测试账号（每个身份一个）
     */
    @PostMapping("/getTestAccounts")
    public Map<String, Object> getTestAccounts() {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> data = userService.getTestAccounts();
        
        result.put("success", true);
        result.put("message", "获取测试账号成功");
        result.put("data", data);
        
        return result;
    }
    
    /**
     * 管理端：导出用户列表为Excel
     */
    @PostMapping("/admin/exportUserList")
    public void exportUserList(
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String major,
            HttpServletResponse response) {
        try {
            Map<String, Object> data = userService.getUserList(studentId, realName, role, className, major, 1, 10000);
            @SuppressWarnings("unchecked")
            List<User> users = (List<User>) data.get("users");
            
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("用户列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "用户名", "真实姓名", "学号", "班级", "专业", "角色", "电话", "邮箱", "是否禁用", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 填充数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < users.size(); i++) {
                User user = users.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(user.getId());
                row.createCell(1).setCellValue(user.getUsername());
                row.createCell(2).setCellValue(user.getRealName() != null ? user.getRealName() : "");
                row.createCell(3).setCellValue(user.getStudentId() != null ? user.getStudentId() : "");
                row.createCell(4).setCellValue(user.getClassName() != null ? user.getClassName() : "");
                row.createCell(5).setCellValue(user.getMajor() != null ? user.getMajor() : "");
                row.createCell(6).setCellValue(user.getRole());
                row.createCell(7).setCellValue(user.getPhone() != null ? user.getPhone() : "");
                row.createCell(8).setCellValue(user.getEmail() != null ? user.getEmail() : "");
                row.createCell(9).setCellValue(user.getIsDisabled() != null ? user.getIsDisabled() : "否");
                row.createCell(10).setCellValue(user.getCreateTime() != null ? sdf.format(user.getCreateTime()) : "");
            }
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"user_list.xlsx\"");
            
            OutputStream out = response.getOutputStream();
            workbook.write(out);
            out.flush();
            out.close();
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

