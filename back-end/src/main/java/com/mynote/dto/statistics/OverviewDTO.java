package com.mynote.dto.statistics;

public class OverviewDTO {
    private Integer totalUsers;
    private Integer totalSubmits;
    private Double avgAccuracy;
    private Double avgScoreRate;

    // getters and setters
    public Integer getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Integer totalUsers) { this.totalUsers = totalUsers; }
    public Integer getTotalSubmits() { return totalSubmits; }
    public void setTotalSubmits(Integer totalSubmits) { this.totalSubmits = totalSubmits; }
    public Double getAvgAccuracy() { return avgAccuracy; }
    public void setAvgAccuracy(Double avgAccuracy) { this.avgAccuracy = avgAccuracy; }
    public Double getAvgScoreRate() { return avgScoreRate; }
    public void setAvgScoreRate(Double avgScoreRate) { this.avgScoreRate = avgScoreRate; }
}