package com.mynote.dto;

import java.util.Map;

public class SubmitDTO {
    private Integer recordId;
    private Map<Integer, String> answerMap; // key: 题目ID, value: 用户答案

    public SubmitDTO() {}

    public SubmitDTO(Integer recordId, Map<Integer, String> answerMap) {
        this.recordId = recordId;
        this.answerMap = answerMap;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Map<Integer, String> getAnswerMap() {
        return answerMap;
    }

    public void setAnswerMap(Map<Integer, String> answerMap) {
        this.answerMap = answerMap;
    }
}