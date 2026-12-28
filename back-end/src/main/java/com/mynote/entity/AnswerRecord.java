package com.mynote.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class AnswerRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("userId")      // 指定数据库列名
    private Integer userId;

    @TableField("bankId")      // 关键：解决 bank_id 问题
    private Integer bankId;

    @TableField("startTime")
    private Date startTime;

    @TableField("endTime")
    private Date endTime;

    @TableField("totalScore")
    private Integer totalScore;

    @TableField("userScore")
    private Integer userScore;

    @TableField("status")
    private Integer status;

    public AnswerRecord() {}

    public AnswerRecord(Integer id, Integer userId, Integer bankId, Date startTime, Date endTime,
                        Integer totalScore, Integer userScore, Integer status) {
        this.id = id;
        this.userId = userId;
        this.bankId = bankId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalScore = totalScore;
        this.userScore = userScore;
        this.status = status;
    }
    @TableField(exist = false)
    private String bankName;

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    // getter/setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getBankId() { return bankId; }
    public void setBankId(Integer bankId) { this.bankId = bankId; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }

    public Integer getUserScore() { return userScore; }
    public void setUserScore(Integer userScore) { this.userScore = userScore; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}