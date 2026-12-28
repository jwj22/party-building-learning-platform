package com.mynote.mapper;

import com.mynote.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActivityMapper {
    List<Activity> selectByClubId(Integer clubId);
    Activity selectById(Integer id);
    int insert(Activity activity);
    int update(Activity activity);
    int deleteById(Integer id);
    List<Activity> getActivityList(
            @Param("clubId") Integer clubId,
            @Param("activityName") String activityName,
            @Param("activityType") String activityType,
            @Param("status") String status,
            @Param("startTimeBegin") String startTimeBegin,
            @Param("startTimeEnd") String startTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int getActivityListCount(
            @Param("clubId") Integer clubId,
            @Param("activityName") String activityName,
            @Param("activityType") String activityType,
            @Param("status") String status,
            @Param("startTimeBegin") String startTimeBegin,
            @Param("startTimeEnd") String startTimeEnd);
    void updateStatus(@Param("id") Integer id, @Param("status") String status);
    void updateStatusAndRejectReason(@Param("id") Integer id, @Param("status") String status, @Param("rejectReason") String rejectReason);
    List<Activity> selectByStudentIdAndStatus(
            @Param("studentId") Integer studentId,
            @Param("activityName") String activityName,
            @Param("activityType") String activityType,
            @Param("clubName") String clubName,
            @Param("startTimeBegin") String startTimeBegin,
            @Param("startTimeEnd") String startTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int selectByStudentIdAndStatusCount(
            @Param("studentId") Integer studentId,
            @Param("activityName") String activityName,
            @Param("activityType") String activityType,
            @Param("clubName") String clubName,
            @Param("startTimeBegin") String startTimeBegin,
            @Param("startTimeEnd") String startTimeEnd);
}

