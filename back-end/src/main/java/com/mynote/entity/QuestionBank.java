package com.mynote.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;

public class QuestionBank {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String description;

    @TableField("createUserId")   // 指定数据库列名
    private Integer createUserId;

    @TableField("createTime")     // 指定数据库列名
    private Date createTime;

    private Integer status;

    // 无参构造
    public QuestionBank() {}

    // 全参构造（可选）
    public QuestionBank(Integer id, String name, String description, Integer createUserId, Date createTime, Integer status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createUserId = createUserId;
        this.createTime = createTime;
        this.status = status;
    }

    // getter/setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCreateUserId() { return createUserId; }
    public void setCreateUserId(Integer createUserId) { this.createUserId = createUserId; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}