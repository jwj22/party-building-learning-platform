package com.mynote.controller;

import com.mynote.entity.User;
import com.mynote.service.UserService;
import com.mynote.util.JwtUtils;   // 引入 JWT 工具类
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wechat")
public class WechatController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;   // 注入 JWT 工具类

    /**
     * 微信小程序用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();

        User user = userService.login(username, password, "学生");
        if (user != null) {
            // 生成 JWT token
            String token = jwtUtils.generateToken(user.getId());

            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("username", user.getUsername());
            data.put("role", user.getRole());
            data.put("token", token);   // 返回 token

            result.put("success", true);
            result.put("message", "登录成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 微信小程序用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();

        User user = userService.register(username, password);
        if (user != null) {
            // 注册成功后也可直接生成 token 并返回（可选）
            String token = jwtUtils.generateToken(user.getId());

            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            data.put("username", user.getUsername());
            data.put("role", user.getRole());
            data.put("token", token);   // 返回 token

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
}