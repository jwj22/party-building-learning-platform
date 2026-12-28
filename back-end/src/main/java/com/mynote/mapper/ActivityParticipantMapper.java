package com.mynote.mapper;

import com.mynote.entity.ActivityParticipant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActivityParticipantMapper {
    int insert(ActivityParticipant activityParticipant);
    ActivityParticipant selectByActivityIdAndStudentId(@Param("activityId") Integer activityId, @Param("studentId") Integer studentId);
    int countByActivityId(@Param("activityId") Integer activityId);
    List<ActivityParticipant> selectByStudentId(@Param("studentId") Integer studentId);
    List<ActivityParticipant> selectByStudentIdWithDetails(@Param("studentId") Integer studentId);
    ActivityParticipant selectById(@Param("id") Integer id);
    int update(ActivityParticipant activityParticipant);
    List<ActivityParticipant> selectByPresidentId(@Param("presidentId") Integer presidentId, @Param("activityName") String activityName, @Param("studentName") String studentName, @Param("status") String status, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    int countByPresidentId(@Param("presidentId") Integer presidentId, @Param("activityName") String activityName, @Param("studentName") String studentName, @Param("status") String status);
    List<ActivityParticipant> selectAll(@Param("activityName") String activityName, @Param("studentName") String studentName, @Param("status") String status, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    int countAll(@Param("activityName") String activityName, @Param("studentName") String studentName, @Param("status") String status);
}

