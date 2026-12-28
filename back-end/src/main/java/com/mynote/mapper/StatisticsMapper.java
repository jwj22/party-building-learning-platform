package com.mynote.mapper;

import com.mynote.dto.statistics.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface StatisticsMapper {

    OverviewDTO selectOverview(@Param("startDate") String startDate,
                               @Param("endDate") String endDate,
                               @Param("bankId") Integer bankId,
                               @Param("userId") Integer userId);

    List<TrendItemDTO> selectDailyTrend(@Param("startDate") String startDate,
                                        @Param("endDate") String endDate,
                                        @Param("bankId") Integer bankId,
                                        @Param("userId") Integer userId);

    TypeAccuracyDTO selectTypeAccuracy(@Param("startDate") String startDate,
                                       @Param("endDate") String endDate,
                                       @Param("bankId") Integer bankId,
                                       @Param("userId") Integer userId);

    List<BankStatDTO> selectBankStats(@Param("startDate") String startDate,
                                      @Param("endDate") String endDate,
                                      @Param("bankId") Integer bankId,
                                      @Param("userId") Integer userId);

    List<RankItemDTO> selectRankList(@Param("startDate") String startDate,
                                     @Param("endDate") String endDate,
                                     @Param("bankId") Integer bankId,
                                     @Param("userId") Integer userId,
                                     @Param("offset") Integer offset,
                                     @Param("limit") Integer limit);

    Long countRankList(@Param("startDate") String startDate,
                       @Param("endDate") String endDate,
                       @Param("bankId") Integer bankId,
                       @Param("userId") Integer userId);
}