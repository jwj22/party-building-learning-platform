package com.mynote.service;

import com.mynote.entity.ClubCategory;

import java.util.List;
import java.util.Map;

public interface ClubCategoryService {
    
    List<ClubCategory> findAll();
    
    ClubCategory findById(Integer id);
    
    Map<String, Object> searchByName(String keyword, Integer pageNumber, Integer pageSize);
    
    ClubCategory addCategory(ClubCategory clubCategory);
    
    boolean updateCategory(ClubCategory clubCategory);
    
    boolean deleteCategory(Integer id);
    
    List<ClubCategory> getExportList(String keyword);
}

