package com.mynote.service;

import com.mynote.dto.statistics.*;
import com.mynote.mapper.StatisticsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;

    public StatisticsResponse getLearningStatistics(StatisticsRequest req) {
        // 参数处理
        if (req.getPageNum() == null) req.setPageNum(1);
        if (req.getPageSize() == null) req.setPageSize(10);
        int offset = (req.getPageNum() - 1) * req.getPageSize();

        StatisticsResponse resp = new StatisticsResponse();
        resp.setOverview(statisticsMapper.selectOverview(
                req.getStartDate(), req.getEndDate(), req.getBankId(), req.getUserId()));
        resp.setTrend(statisticsMapper.selectDailyTrend(
                req.getStartDate(), req.getEndDate(), req.getBankId(), req.getUserId()));
        resp.setTypeAccuracy(statisticsMapper.selectTypeAccuracy(
                req.getStartDate(), req.getEndDate(), req.getBankId(), req.getUserId()));
        resp.setBankStats(statisticsMapper.selectBankStats(
                req.getStartDate(), req.getEndDate(), req.getBankId(), req.getUserId()));
        resp.setRankList(statisticsMapper.selectRankList(
                req.getStartDate(), req.getEndDate(), req.getBankId(), req.getUserId(), offset, req.getPageSize()));
        resp.setRankTotal(statisticsMapper.countRankList(
                req.getStartDate(), req.getEndDate(), req.getBankId(), req.getUserId()));
        return resp;
    }
}