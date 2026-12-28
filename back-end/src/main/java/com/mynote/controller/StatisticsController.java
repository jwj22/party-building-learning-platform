package com.mynote.controller;

import com.mynote.dto.statistics.StatisticsRequest;
import com.mynote.dto.statistics.StatisticsResponse;
import com.mynote.service.StatisticsService;
import com.mynote.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @PostMapping("/learningStatistics")
    public Result getLearningStatistics(@RequestBody StatisticsRequest request) {
        StatisticsResponse data = statisticsService.getLearningStatistics(request);
        return Result.success(data);
    }
}