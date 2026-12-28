package com.mynote.mapper;

import com.mynote.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface AnnouncementMapper {
    List<Announcement> selectAll(
            @Param("title") String title,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countAll(
            @Param("title") String title,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd);
    Announcement selectById(Integer id);
    int insert(Announcement announcement);
    int update(Announcement announcement);
    int delete(@Param("id") Integer id);
    int updateStatus(@Param("id") Integer id, @Param("status") String status, @Param("publishTime") Date publishTime);
    List<Announcement> selectPublished(
            @Param("title") String title,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);
    int countPublished(
            @Param("title") String title,
            @Param("publishTimeBegin") String publishTimeBegin,
            @Param("publishTimeEnd") String publishTimeEnd);
}

