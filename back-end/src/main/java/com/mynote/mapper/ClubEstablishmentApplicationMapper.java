package com.mynote.mapper;

import com.mynote.entity.ClubEstablishmentApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClubEstablishmentApplicationMapper {
    int insert(ClubEstablishmentApplication application);
    List<ClubEstablishmentApplication> selectByStudentId(@Param("studentId") Integer studentId);
    ClubEstablishmentApplication selectById(@Param("id") Integer id);
    List<ClubEstablishmentApplication> selectAll(@Param("clubName") String clubName, @Param("status") String status, @Param("applyTimeBegin") String applyTimeBegin, @Param("applyTimeEnd") String applyTimeEnd, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    int countAll(@Param("clubName") String clubName, @Param("status") String status, @Param("applyTimeBegin") String applyTimeBegin, @Param("applyTimeEnd") String applyTimeEnd);
    int update(ClubEstablishmentApplication application);
}

