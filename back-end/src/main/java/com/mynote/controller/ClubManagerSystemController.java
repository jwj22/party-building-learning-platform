package com.mynote.controller;

import com.mynote.entity.SystemConfig;
import com.mynote.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 负责人端系统配置控制器
 */
@RestController
@RequestMapping("/api/clubManager")
public class ClubManagerSystemController {
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    /**
     * 获取轮播图配置（负责人端）
     */
    @PostMapping("/getCarouselImages")
    public Map<String, Object> getCarouselImages() {
        Map<String, Object> result = new HashMap<>();
        
        SystemConfig config = systemConfigService.findByKey("system.carouselImages");
        if (config != null && config.getConfigValue() != null && !config.getConfigValue().isEmpty()) {
            result.put("success", true);
            result.put("message", "获取轮播图配置成功");
            result.put("data", config.getConfigValue());
        } else {
            result.put("success", true);
            result.put("message", "获取轮播图配置成功");
            result.put("data", "[]");
        }
        
        return result;
    }
}

