package com.mynote.mapper;

import com.mynote.entity.ForumReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ForumReplyMapper {
    List<ForumReply> selectByPostId(Integer postId);
    ForumReply selectById(Integer id);
    int insert(ForumReply forumReply);
    
    // 管理端查询方法
    List<ForumReply> selectAll(
            @Param("postTitle") String postTitle,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countAll(
            @Param("postTitle") String postTitle,
            @Param("studentName") String studentName,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd);
    int update(ForumReply forumReply);
    int delete(@Param("id") Integer id);
    
    // 学生端查询方法
    List<ForumReply> selectByStudentId(
            @Param("studentId") Integer studentId,
            @Param("postTitle") String postTitle,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countByStudentId(
            @Param("studentId") Integer studentId,
            @Param("postTitle") String postTitle,
            @Param("createTimeBegin") String createTimeBegin,
            @Param("createTimeEnd") String createTimeEnd);
}

