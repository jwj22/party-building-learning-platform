package com.mynote.dto.statistics;

import java.util.List;

public class StatisticsResponse {
    private OverviewDTO overview;
    private List<TrendItemDTO> trend;
    private TypeAccuracyDTO typeAccuracy;
    private List<BankStatDTO> bankStats;
    private List<RankItemDTO> rankList;
    private Long rankTotal;

    // getters and setters
    public OverviewDTO getOverview() { return overview; }
    public void setOverview(OverviewDTO overview) { this.overview = overview; }
    public List<TrendItemDTO> getTrend() { return trend; }
    public void setTrend(List<TrendItemDTO> trend) { this.trend = trend; }
    public TypeAccuracyDTO getTypeAccuracy() { return typeAccuracy; }
    public void setTypeAccuracy(TypeAccuracyDTO typeAccuracy) { this.typeAccuracy = typeAccuracy; }
    public List<BankStatDTO> getBankStats() { return bankStats; }
    public void setBankStats(List<BankStatDTO> bankStats) { this.bankStats = bankStats; }
    public List<RankItemDTO> getRankList() { return rankList; }
    public void setRankList(List<RankItemDTO> rankList) { this.rankList = rankList; }
    public Long getRankTotal() { return rankTotal; }
    public void setRankTotal(Long rankTotal) { this.rankTotal = rankTotal; }
}