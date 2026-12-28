package com.mynote.service.serviceImpl;

import com.mynote.entity.Club;
import com.mynote.mapper.ClubMapper;
import com.mynote.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 板块业务逻辑层实现类
 */
@Service
public class ClubServiceImpl implements ClubService {

    @Autowired
    private ClubMapper clubMapper;

    @Override
    public Map<String, Object> getClubList(String clubName, String categoryId, Integer presidentId, String status, Integer pageNumber, Integer pageSize) {
        int offset = (pageNumber - 1) * pageSize;
        List<Club> clubs = clubMapper.getClubList(clubName, categoryId, presidentId, status, offset, pageSize);
        int total = clubMapper.getClubListCount(clubName, categoryId, presidentId, status);

        Map<String, Object> data = new HashMap<>();
        data.put("clubs", clubs);
        data.put("total", total);
        data.put("pageNumber", pageNumber);
        data.put("pageSize", pageSize);

        return data;
    }

    @Override
    public Club addClub(Club club) {
        try {
            clubMapper.addClub(club);
            return club;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean updateClub(Club club) {
        try {
            clubMapper.updateClub(club);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateClubStatus(Integer clubId, String status) {
        try {
            clubMapper.updateClubStatus(clubId, status);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteClub(Integer clubId) {
        try {
            clubMapper.deleteClub(clubId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Club getClubById(Integer clubId) {
        return clubMapper.getClubById(clubId);
    }

}

