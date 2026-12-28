package com.mynote.mapper;

import com.mynote.entity.Club;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 板块数据访问层接口
 */
@Mapper
public interface ClubMapper {

    List<Club> getClubList(
            @Param("clubName") String clubName,
            @Param("categoryId") String categoryId,
            @Param("presidentId") Integer presidentId,
            @Param("status") String status,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);

    int getClubListCount(
            @Param("clubName") String clubName,
            @Param("categoryId") String categoryId,
            @Param("presidentId") Integer presidentId,
            @Param("status") String status);

    void addClub(Club club);

    void updateClub(Club club);

    void updateClubStatus(@Param("id") Integer id, @Param("status") String status);

    void deleteClub(@Param("id") Integer id);

    Club getClubById(@Param("id") Integer id);

    List<Club> selectForStudent(
            @Param("clubName") String clubName,
            @Param("categoryId") Integer categoryId,
            @Param("presidentName") String presidentName,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize);

    long countForStudent(
            @Param("clubName") String clubName,
            @Param("categoryId") Integer categoryId,
            @Param("presidentName") String presidentName);

    Club selectById(@Param("id") Integer id);

    Club selectByPresidentId(@Param("presidentId") Integer presidentId);

}

