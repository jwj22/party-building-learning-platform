package com.mynote.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

public class AnswerDetail {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("recordId")
    private Integer recordId;

    @TableField("questionId")
    private Integer questionId;

    @TableField("userAnswer")
    private String userAnswer;

    @TableField("isCorrect")
    private Integer isCorrect;

    @TableField("score")
    private Integer score;

    public AnswerDetail() {}

    public AnswerDetail(Integer id, Integer recordId, Integer questionId, String userAnswer, Integer isCorrect, Integer score) {
        this.id = id;
        this.recordId = recordId;
        this.questionId = questionId;
        this.userAnswer = userAnswer;
        this.isCorrect = isCorrect;
        this.score = score;
    }

    // getter/setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }

    public Integer getQuestionId() { return questionId; }
    public void setQuestionId(Integer questionId) { this.questionId = questionId; }

    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }

    public Integer getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Integer isCorrect) { this.isCorrect = isCorrect; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}