package com.mynote.service.serviceImpl;

import com.mynote.entity.Activity;
import com.mynote.mapper.ActivityMapper;
import com.mynote.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动业务逻辑层实现类
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Override
    public Map<String, Object> getActivityList(Integer clubId, String activityName, String activityType, String status, String startTimeBegin, String startTimeEnd, Integer pageNumber, Integer pageSize) {
        int offset = (pageNumber - 1) * pageSize;
        List<Activity> activities = activityMapper.getActivityList(clubId, activityName, activityType, status, startTimeBegin, startTimeEnd, offset, pageSize);
        int total = activityMapper.getActivityListCount(clubId, activityName, activityType, status, startTimeBegin, startTimeEnd);

        Map<String, Object> data = new HashMap<>();
        data.put("activities", activities);
        data.put("total", total);
        data.put("pageNumber", pageNumber);
        data.put("pageSize", pageSize);

        return data;
    }

    @Override
    public Activity addActivity(Activity activity) {
        try {
            activityMapper.insert(activity);
            return activity;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean updateActivity(Activity activity) {
        try {
            activityMapper.update(activity);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteActivity(Integer id) {
        try {
            activityMapper.deleteById(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Activity getActivityById(Integer id) {
        return activityMapper.selectById(id);
    }

    @Override
    public boolean submitActivity(Integer id) {
        try {
            activityMapper.updateStatus(id, "待审核");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean cancelActivity(Integer id) {
        try {
            activityMapper.updateStatus(id, "已结束");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}

