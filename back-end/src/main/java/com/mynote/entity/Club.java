package com.mynote.entity;

import java.util.Date;

/**
 * 板块实体类
 */
public class Club {
    private Integer id;
    private String clubName;
    private String categoryId;
    private String categoryName;
    private String logo;
    private String description;
    private Date foundingTime;
    private Integer presidentId;
    private String presidentName;
    private String presidentPhone;
    private String status;
    private Date createTime;
    private Date joinTime;

    public Club() {
    }

    public Club(Integer id, String clubName, String categoryId, String categoryName, String logo, String description, Date foundingTime, Integer presidentId, String presidentName, String presidentPhone, String status, Date createTime) {
        this.id = id;
        this.clubName = clubName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.logo = logo;
        this.description = description;
        this.foundingTime = foundingTime;
        this.presidentId = presidentId;
        this.presidentName = presidentName;
        this.presidentPhone = presidentPhone;
        this.status = status;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getFoundingTime() {
        return foundingTime;
    }

    public void setFoundingTime(Date foundingTime) {
        this.foundingTime = foundingTime;
    }

    public Integer getPresidentId() {
        return presidentId;
    }

    public void setPresidentId(Integer presidentId) {
        this.presidentId = presidentId;
    }

    public String getPresidentName() {
        return presidentName;
    }

    public void setPresidentName(String presidentName) {
        this.presidentName = presidentName;
    }

    public String getPresidentPhone() {
        return presidentPhone;
    }

    public void setPresidentPhone(String presidentPhone) {
        this.presidentPhone = presidentPhone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(Date joinTime) {
        this.joinTime = joinTime;
    }
}

