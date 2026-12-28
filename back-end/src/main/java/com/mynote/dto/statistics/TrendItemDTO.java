package com.mynote.dto.statistics;

public class TrendItemDTO {
    private String date;
    private Integer submitCount;
    private Double accuracy;

    // getters and setters
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Integer getSubmitCount() { return submitCount; }
    public void setSubmitCount(Integer submitCount) { this.submitCount = submitCount; }
    public Double getAccuracy() { return accuracy; }
    public void setAccuracy(Double accuracy) { this.accuracy = accuracy; }
}