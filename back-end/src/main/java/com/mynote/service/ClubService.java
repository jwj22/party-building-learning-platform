package com.mynote.service;

import com.mynote.entity.Club;
import java.util.Map;

/**
 * 板块业务逻辑层接口
 */
public interface ClubService {

    Map<String, Object> getClubList(String clubName, String categoryId, Integer presidentId, String status, Integer pageNumber, Integer pageSize);

    Club addClub(Club club);

    boolean updateClub(Club club);

    boolean updateClubStatus(Integer clubId, String status);

    boolean deleteClub(Integer clubId);

    Club getClubById(Integer clubId);

}

