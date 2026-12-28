package com.mynote.service.serviceImpl;

import com.mynote.entity.SystemConfig;
import com.mynote.mapper.SystemConfigMapper;
import com.mynote.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {
    
    @Autowired
    private SystemConfigMapper systemConfigMapper;
    
    @Override
    public SystemConfig findByKey(String configKey) {
        return systemConfigMapper.findByKey(configKey);
    }
    
    @Override
    public List<SystemConfig> findAll() {
        return systemConfigMapper.findAll();
    }
    
    @Override
    public boolean saveOrUpdate(String configKey, String configValue, String description) {
        SystemConfig existing = systemConfigMapper.findByKey(configKey);
        
        if (existing != null) {
            existing.setConfigValue(configValue);
            existing.setDescription(description);
            int rows = systemConfigMapper.update(existing);
            return rows > 0;
        } else {
            SystemConfig newConfig = new SystemConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            newConfig.setDescription(description);
            int rows = systemConfigMapper.insert(newConfig);
            return rows > 0;
        }
    }
    
    @Override
    public boolean deleteByKey(String configKey) {
        int rows = systemConfigMapper.deleteByKey(configKey);
        return rows > 0;
    }
    
    @Override
    public Map<String, String> getAllConfigs() {
        List<SystemConfig> configs = systemConfigMapper.findAll();
        Map<String, String> result = new HashMap<>();
        for (SystemConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }
}

