package com.mynote.dto.statistics;

public class TypeAccuracyDTO {
    private Double singleAccuracy;
    private Double multiAccuracy;
    private Double judgeAccuracy;

    // getters and setters
    public Double getSingleAccuracy() { return singleAccuracy; }
    public void setSingleAccuracy(Double singleAccuracy) { this.singleAccuracy = singleAccuracy; }
    public Double getMultiAccuracy() { return multiAccuracy; }
    public void setMultiAccuracy(Double multiAccuracy) { this.multiAccuracy = multiAccuracy; }
    public Double getJudgeAccuracy() { return judgeAccuracy; }
    public void setJudgeAccuracy(Double judgeAccuracy) { this.judgeAccuracy = judgeAccuracy; }
}