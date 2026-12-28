package com.mynote.mapper;

import com.mynote.entity.ForumPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ForumPostMapper {
    List<ForumPost> selectByClubId(
            @Param("clubId") Integer clubId,
            @Param("title") String title,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countByClubId(
            @Param("clubId") Integer clubId,
            @Param("title") String title,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd);
    ForumPost selectById(Integer id);
    int insert(ForumPost forumPost);
    int updateViewCount(Integer id);
    int updateReplyCount(Integer id);
    int decreaseReplyCount(Integer id);
    int updateLikeCount(Integer id);
    int decreaseLikeCount(Integer id);
    int checkLike(@Param("postId") Integer postId, @Param("studentId") Integer studentId);
    int insertLike(@Param("postId") Integer postId, @Param("studentId") Integer studentId);
    int deleteLike(@Param("postId") Integer postId, @Param("studentId") Integer studentId);
    int checkFavorite(@Param("postId") Integer postId, @Param("studentId") Integer studentId);
    int insertFavorite(@Param("postId") Integer postId, @Param("studentId") Integer studentId);
    int deleteFavorite(@Param("postId") Integer postId, @Param("studentId") Integer studentId);
    
    // 管理端查询方法
    List<ForumPost> selectAll(
            @Param("title") String title,
            @Param("clubName") String clubName,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countAll(
            @Param("title") String title,
            @Param("clubName") String clubName,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd);
    int update(ForumPost forumPost);
    int delete(@Param("id") Integer id);
    
    // 负责人端查询方法
    List<ForumPost> selectByPresidentId(
            @Param("presidentId") Integer presidentId,
            @Param("clubId") Integer clubId,
            @Param("title") String title,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countByPresidentId(
            @Param("presidentId") Integer presidentId,
            @Param("clubId") Integer clubId,
            @Param("title") String title,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd);
}

