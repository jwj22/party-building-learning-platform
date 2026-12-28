package com.mynote.controller;

import com.mynote.entity.SystemConfig;
import com.mynote.service.SystemConfigService;
import com.mynote.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置管理控制器
 */
@RestController
@RequestMapping("/api/admin")
public class SystemConfigController {
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.url-prefix}")
    private String urlPrefix;
    
    @Value("${file.upload.max-size}")
    private long maxSize;
    
    /**
     * 获取所有系统配置
     */
    @PostMapping("/getSystemConfigs")
    public Map<String, Object> getSystemConfigs() {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, String> configs = systemConfigService.getAllConfigs();
        
        result.put("success", true);
        result.put("message", "获取系统配置成功");
        result.put("data", configs);
        
        return result;
    }
    
    /**
     * 获取系统配置列表（用于管理页面）
     */
    @PostMapping("/getSystemConfigList")
    public Map<String, Object> getSystemConfigList() {
        Map<String, Object> result = new HashMap<>();
        
        List<SystemConfig> configs = systemConfigService.findAll();
        
        result.put("success", true);
        result.put("message", "获取系统配置列表成功");
        result.put("data", configs);
        
        return result;
    }
    
    /**
     * 保存或更新系统配置
     */
    @PostMapping("/saveSystemConfig")
    public Map<String, Object> saveSystemConfig(
            @RequestParam String configKey,
            @RequestParam String configValue,
            @RequestParam(required = false) String description) {
        Map<String, Object> result = new HashMap<>();
        
        boolean success = systemConfigService.saveOrUpdate(configKey, configValue, description);
        if (success) {
            result.put("success", true);
            result.put("message", "保存系统配置成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "保存系统配置失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 批量保存系统配置
     */
    @PostMapping("/batchSaveSystemConfigs")
    public Map<String, Object> batchSaveSystemConfigs(
            @RequestBody Map<String, String> configs) {
        Map<String, Object> result = new HashMap<>();
        
        boolean allSuccess = true;
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key != null && !key.isEmpty() && value != null) {
                boolean success = systemConfigService.saveOrUpdate(key, value, null);
                if (!success) {
                    allSuccess = false;
                }
            }
        }
        
        if (allSuccess) {
            result.put("success", true);
            result.put("message", "批量保存系统配置成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "批量保存系统配置失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 删除系统配置
     */
    @PostMapping("/deleteSystemConfig")
    public Map<String, Object> deleteSystemConfig(@RequestParam String configKey) {
        Map<String, Object> result = new HashMap<>();
        
        boolean success = systemConfigService.deleteByKey(configKey);
        if (success) {
            result.put("success", true);
            result.put("message", "删除系统配置成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除系统配置失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 上传轮播图
     */
    @PostMapping("/uploadCarouselImage")
    public Map<String, Object> uploadCarouselImage(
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
        if (contentType == null || !contentType.startsWith("image/")) {
            result.put("success", false);
            result.put("message", "请上传图片文件");
            result.put("data", null);
            return result;
        }
        
        try {
            byte[] fileBytes = file.getBytes();
            String originalFilename = file.getOriginalFilename();
            String extension = "jpg";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            }
            String imageUrl = FileUploadUtil.uploadFile(fileBytes, uploadPath, urlPrefix, extension);
            
            if (imageUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                result.put("data", null);
                return result;
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("imageUrl", imageUrl);
            
            result.put("success", true);
            result.put("message", "图片上传成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "图片上传异常: " + e.getMessage());
            result.put("data", null);
        }
        
        return result;
    }
}

