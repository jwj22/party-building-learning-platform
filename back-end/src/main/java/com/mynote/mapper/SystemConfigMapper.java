package com.mynote.mapper;

import com.mynote.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SystemConfigMapper {
    
    SystemConfig findByKey(String configKey);
    
    List<SystemConfig> findAll();
    
    int insert(SystemConfig systemConfig);
    
    int update(SystemConfig systemConfig);
    
    int deleteByKey(String configKey);
}

