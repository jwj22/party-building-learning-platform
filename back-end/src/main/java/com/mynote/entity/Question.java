package com.mynote.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.util.Date;

public class Question {
    @TableId(type = IdType.AUTO)
    private Integer id;
    @TableField("bankId")
    private Integer bankId;
    private Integer type;        // 1单选 2多选 3判断
    private String content;
    private String options;      // JSON数组字符串
    private String answer;
    private Integer score;
    @TableField("createTime")
    private Date createTime;

    public Question() {}

    public Question(Integer id, Integer bankId, Integer type, String content, String options, String answer, Integer score, Date createTime) {
        this.id = id;
        this.bankId = bankId;
        this.type = type;
        this.content = content;
        this.options = options;
        this.answer = answer;
        this.score = score;
        this.createTime = createTime;
    }

    // getter/setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getBankId() { return bankId; }
    public void setBankId(Integer bankId) { this.bankId = bankId; }

    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}