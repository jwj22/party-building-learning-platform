package com.mynote.mapper;

import com.mynote.entity.ClubNews;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface ClubNewsMapper {
    List<ClubNews> selectAll(
            @Param("title") String title,
            @Param("publisherName") String publisherName,
            @Param("clubId") Integer clubId,
            @Param("status") String status,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countAll(
            @Param("title") String title,
            @Param("publisherName") String publisherName,
            @Param("clubId") Integer clubId,
            @Param("status") String status,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd);
    ClubNews selectById(Integer id);
    int insert(ClubNews clubNews);
    int update(ClubNews clubNews);
    int delete(@Param("id") Integer id);
    int updateStatus(@Param("id") Integer id, @Param("status") String status, @Param("publishTime") Date publishTime);
    List<ClubNews> selectPublished(
            @Param("title") String title,
            @Param("clubId") Integer clubId,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countPublished(
            @Param("title") String title,
            @Param("clubId") Integer clubId,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd);
    List<ClubNews> selectByPublisherId(
            @Param("publisherId") Integer publisherId,
            @Param("title") String title,
            @Param("clubId") Integer clubId,
            @Param("status") String status,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countByPublisherId(
            @Param("publisherId") Integer publisherId,
            @Param("title") String title,
            @Param("clubId") Integer clubId,
            @Param("status") String status,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd);
    List<ClubNews> selectByClubId(
            @Param("clubId") Integer clubId,
            @Param("title") String title,
            @Param("status") String status,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countByClubId(
            @Param("clubId") Integer clubId,
            @Param("title") String title,
            @Param("status") String status,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd);
}

