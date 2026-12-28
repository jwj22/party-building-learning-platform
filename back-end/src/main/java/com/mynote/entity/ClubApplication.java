package com.mynote.entity;

import java.util.Date;

/**
 * 板块申请实体类
 */
public class ClubApplication {
    private Integer id;
    private Integer clubId;
    private Integer studentId;
    private String status;
    private Date applyTime;
    private Date reviewTime;
    private Integer reviewerId;
    private String clubName;
    private String logo;
    private String studentName;
    private String studentIdNo;
    private String rejectReason;

    public ClubApplication() {
    }

    public ClubApplication(Integer id, Integer clubId, Integer studentId, String status, Date applyTime, Date reviewTime, Integer reviewerId) {
        this.id = id;
        this.clubId = clubId;
        this.studentId = studentId;
        this.status = status;
        this.applyTime = applyTime;
        this.reviewTime = reviewTime;
        this.reviewerId = reviewerId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getClubId() {
        return clubId;
    }

    public void setClubId(Integer clubId) {
        this.clubId = clubId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public Date getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(Date reviewTime) {
        this.reviewTime = reviewTime;
    }

    public Integer getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Integer reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentIdNo() {
        return studentIdNo;
    }

    public void setStudentIdNo(String studentIdNo) {
        this.studentIdNo = studentIdNo;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}

