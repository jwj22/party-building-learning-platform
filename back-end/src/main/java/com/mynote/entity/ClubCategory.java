package com.mynote.entity;

import java.util.Date;

/**
 * 板块分类实体类
 */
public class ClubCategory {
    
    private Integer id;
    private String categoryName;
    private String description;
    private Date createTime;
    
    public ClubCategory() {
    }
    
    public ClubCategory(String categoryName, String description) {
        this.categoryName = categoryName;
        this.description = description;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}

