package com.mynote.service.serviceImpl;

import com.mynote.entity.ClubCategory;
import com.mynote.mapper.ClubCategoryMapper;
import com.mynote.service.ClubCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClubCategoryServiceImpl implements ClubCategoryService {
    
    @Autowired
    private ClubCategoryMapper clubCategoryMapper;
    
    @Override
    public List<ClubCategory> findAll() {
        return clubCategoryMapper.findAll();
    }
    
    @Override
    public ClubCategory findById(Integer id) {
        return clubCategoryMapper.findById(id);
    }
    
    @Override
    public Map<String, Object> searchByName(String keyword, Integer pageNumber, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        if (keyword == null) {
            keyword = "";
        }
        
        int total = clubCategoryMapper.countByName(keyword);
        
        int offset = (pageNumber - 1) * pageSize;
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", keyword);
        params.put("offset", offset);
        params.put("pageSize", pageSize);
        
        List<ClubCategory> categories = clubCategoryMapper.searchByName(params);
        
        result.put("categories", categories);
        result.put("total", total);
        result.put("pageNumber", pageNumber);
        result.put("pageSize", pageSize);
        
        return result;
    }
    
    @Override
    public ClubCategory addCategory(ClubCategory clubCategory) {
        ClubCategory existing = clubCategoryMapper.findByName(clubCategory.getCategoryName());
        if (existing != null) {
            return null;
        }
        
        int rows = clubCategoryMapper.insert(clubCategory);
        if (rows > 0) {
            return clubCategory;
        }
        return null;
    }
    
    @Override
    public boolean updateCategory(ClubCategory clubCategory) {
        int rows = clubCategoryMapper.update(clubCategory);
        return rows > 0;
    }
    
    @Override
    public boolean deleteCategory(Integer id) {
        int rows = clubCategoryMapper.deleteById(id);
        return rows > 0;
    }
    
    @Override
    public List<ClubCategory> getExportList(String keyword) {
        if (keyword == null) {
            keyword = "";
        }
        
        Map<String, Object> params = new HashMap<>();
        params.put("keyword", keyword);
        params.put("offset", 0);
        params.put("pageSize", 10000);
        
        return clubCategoryMapper.searchByName(params);
    }
}

