package com.mynote.service;

import com.mynote.entity.Activity;
import java.util.Map;

/**
 * 活动业务逻辑层接口
 */
public interface ActivityService {

    Map<String, Object> getActivityList(Integer clubId, String activityName, String activityType, String status, String startTimeBegin, String startTimeEnd, Integer pageNumber, Integer pageSize);

    Activity addActivity(Activity activity);

    boolean updateActivity(Activity activity);

    boolean deleteActivity(Integer id);

    Activity getActivityById(Integer id);

    boolean submitActivity(Integer id);

    boolean cancelActivity(Integer id);

}

