package com.mynote.entity;

import java.util.Date;

/**
 * 公告实体类
 */
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private String images;
    private Date publishTime;
    private Integer publisherId;
    private String status;
    private Date createTime;
    private String publisherName;

    public Announcement() {
    }

    public Announcement(Integer id, String title, String content, Date publishTime, Integer publisherId, String status, Date createTime) {
        this.id = id;
        this.title = title;
        this.content = content;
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

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }
}

