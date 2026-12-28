package com.mynote.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mynote.entity.ClubApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.sql.Date;
import java.util.List;

@Mapper
public interface ClubApplicationMapper extends BaseMapper<ClubApplication> {

    List<ClubApplication> selectByStudentId(Integer studentId);

    ClubApplication selectByClubIdAndStudentId(@Param("clubId") Integer clubId, @Param("studentId") Integer studentId);

    int insert(ClubApplication clubApplication);

    int update(ClubApplication clubApplication);

    int deleteById(Integer id);

    List<ClubApplication> selectByClubIdAndStatus(@Param("clubId") Integer clubId, @Param("status") String status);

    // 以下四个方法已在 XML 中定义，移除注解
    List<ClubApplication> selectAll(@Param("clubName") String clubName,
                                    @Param("studentName") String studentName,
                                    @Param("status") String status,
                                    @Param("offset") Integer offset,
                                    @Param("pageSize") Integer pageSize);

    int countAll(@Param("clubName") String clubName,
                 @Param("studentName") String studentName,
                 @Param("status") String status);

    List<ClubApplication> selectByPresidentId(@Param("presidentId") Integer presidentId,
                                              @Param("clubName") String clubName,
                                              @Param("studentName") String studentName,
                                              @Param("status") String status,
                                              @Param("offset") Integer offset,
                                              @Param("pageSize") Integer pageSize);

    int countByPresidentId(@Param("presidentId") Integer presidentId,
                           @Param("clubName") String clubName,
                           @Param("studentName") String studentName,
                           @Param("status") String status);

    ClubApplication selectById(Integer id);

    int checkApprovedApplication(@Param("clubId") Integer clubId, @Param("studentId") Integer studentId);

    /**
     * 自定义更新：仅更新审核相关的字段（状态、审核时间、审核人ID、拒绝原因）
     * 注解保留，因为 XML 中无此方法
     */
    @Update("UPDATE club_application SET status = #{status}, review_time = #{reviewTime}, reviewer_id = #{reviewerId}, reject_reason = #{rejectReason} WHERE id = #{id}")
    int updateReviewInfo(@Param("id") Integer id,
                         @Param("status") String status,
                         @Param("reviewTime") Date reviewTime,
                         @Param("reviewerId") Integer reviewerId,
                         @Param("rejectReason") String rejectReason);
}