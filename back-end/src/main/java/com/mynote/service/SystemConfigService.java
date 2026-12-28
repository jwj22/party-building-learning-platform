package com.mynote.service;

import com.mynote.entity.SystemConfig;

import java.util.List;
import java.util.Map;

public interface SystemConfigService {
    
    SystemConfig findByKey(String configKey);
    
    List<SystemConfig> findAll();
    
    boolean saveOrUpdate(String configKey, String configValue, String description);
    
    boolean deleteByKey(String configKey);
    
    Map<String, String> getAllConfigs();
}

