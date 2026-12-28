package com.mynote.entity;

import java.util.Date;

/**
 * 板块资讯实体类
 */
public class ClubNews {
    private Integer id;
    private Integer clubId;
    private String title;
    private String content;
    private String coverImage;
    private Date publishTime;
    private Integer publisherId;
    private String status;
    private Date createTime;
    private String publisherName;
    private String clubName;

    public ClubNews() {
    }

    public ClubNews(Integer id, String title, String content, String coverImage, Date publishTime, Integer publisherId, String status, Date createTime) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.coverImage = coverImage;
        this.publishTime = publishTime;
        this.publisherId = publisherId;
        this.status = status;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Integer getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Integer publisherId) {
        this.publisherId = publisherId;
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

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public Integer getClubId() {
        return clubId;
    }

    public void setClubId(Integer clubId) {
        this.clubId = clubId;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }
}

