package com.mynote.mapper;

import com.mynote.entity.ClubCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClubCategoryMapper {
    
    List<ClubCategory> findAll();
    
    ClubCategory findById(Integer id);
    
    ClubCategory findByName(String categoryName);
    
    List<ClubCategory> searchByName(Map<String, Object> params);
    
    int countByName(@Param("keyword") String keyword);
    
    int insert(ClubCategory clubCategory);
    
    int update(ClubCategory clubCategory);
    
    int deleteById(Integer id);
}

