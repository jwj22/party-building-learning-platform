package com.mynote.controller;

import com.mynote.entity.ClubCategory;
import com.mynote.service.ClubCategoryService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 板块分类管理控制器
 */
@RestController
@RequestMapping("/api/admin")
public class ClubCategoryController {
    
    @Autowired
    private ClubCategoryService clubCategoryService;
    
    /**
     * 获取板块分类列表（分页）
     */
    @PostMapping("/getClubCategoryList")
    public Map<String, Object> getClubCategoryList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> data = clubCategoryService.searchByName(keyword, pageNumber, pageSize);
        
        result.put("success", true);
        result.put("message", "获取板块分类列表成功");
        result.put("data", data);
        
        return result;
    }
    
    /**
     * 新增板块分类
     */
    @PostMapping("/addClubCategory")
    public Map<String, Object> addClubCategory(
            @RequestParam String categoryName,
            @RequestParam(required = false) String description) {
        Map<String, Object> result = new HashMap<>();
        
        ClubCategory clubCategory = new ClubCategory();
        clubCategory.setCategoryName(categoryName);
        clubCategory.setDescription(description);
        
        ClubCategory newCategory = clubCategoryService.addCategory(clubCategory);
        if (newCategory != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("categoryId", newCategory.getId());
            data.put("categoryName", newCategory.getCategoryName());
            
            result.put("success", true);
            result.put("message", "添加板块分类成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "添加板块分类失败，分类名称可能已存在");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 编辑板块分类
     */
    @PostMapping("/updateClubCategory")
    public Map<String, Object> updateClubCategory(
            @RequestParam Integer categoryId,
            @RequestParam String categoryName,
            @RequestParam(required = false) String description) {
        Map<String, Object> result = new HashMap<>();
        
        ClubCategory clubCategory = new ClubCategory();
        clubCategory.setId(categoryId);
        clubCategory.setCategoryName(categoryName);
        clubCategory.setDescription(description);
        
        boolean success = clubCategoryService.updateCategory(clubCategory);
        if (success) {
            result.put("success", true);
            result.put("message", "编辑板块分类成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "编辑板块分类失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 删除板块分类
     */
    @PostMapping("/deleteClubCategory")
    public Map<String, Object> deleteClubCategory(@RequestParam Integer categoryId) {
        Map<String, Object> result = new HashMap<>();
        
        boolean success = clubCategoryService.deleteCategory(categoryId);
        if (success) {
            result.put("success", true);
            result.put("message", "删除板块分类成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除板块分类失败");
            result.put("data", null);
        }
        
        return result;
    }
    
    /**
     * 导出板块分类列表为Excel
     */
    @PostMapping("/exportClubCategoryList")
    public void exportClubCategoryList(
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) {
        try {
            List<ClubCategory> categories = clubCategoryService.getExportList(keyword);
            
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("板块分类列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "分类名称", "分类描述", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 填充数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < categories.size(); i++) {
                ClubCategory category = categories.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(category.getId());
                row.createCell(1).setCellValue(category.getCategoryName());
                row.createCell(2).setCellValue(category.getDescription() != null ? category.getDescription() : "");
                row.createCell(3).setCellValue(category.getCreateTime() != null ? sdf.format(category.getCreateTime()) : "");
            }
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"club_category_list.xlsx\"");
            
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

