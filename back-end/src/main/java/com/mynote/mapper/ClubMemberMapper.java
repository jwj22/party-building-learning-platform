package com.mynote.mapper;

import com.mynote.entity.Club;
import com.mynote.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClubMemberMapper {
    int insert(@Param("clubId") Integer clubId, @Param("studentId") Integer studentId);
    int checkExists(@Param("clubId") Integer clubId, @Param("studentId") Integer studentId);
    List<Club> selectByStudentId(@Param("studentId") Integer studentId);
    int deleteByClubIdAndStudentId(@Param("clubId") Integer clubId, @Param("studentId") Integer studentId);
    List<User> selectByClubId(@Param("clubId") Integer clubId);
    List<Map<String, Object>> selectMemberListByPresidentId(@Param("presidentId") Integer presidentId, @Param("studentIdNo") String studentIdNo, @Param("studentName") String studentName, @Param("role") String role, @Param("status") String status, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    int countMemberListByPresidentId(@Param("presidentId") Integer presidentId, @Param("studentIdNo") String studentIdNo, @Param("studentName") String studentName, @Param("role") String role, @Param("status") String status);
}

