package com.mynote.controller;

import com.mynote.entity.Activity;
import com.mynote.entity.Club;
import com.mynote.entity.User;
import com.mynote.mapper.ActivityMapper;
import com.mynote.mapper.ClubMapper;
import com.mynote.mapper.ClubMemberMapper;
import com.mynote.service.ActivityService;
import com.mynote.service.ClubService;
import com.mynote.util.FileUploadUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动控制器（负责人端）
 */
@RestController
@RequestMapping("/api/clubManager")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ClubMapper clubMapper;

    @Autowired
    private ClubService clubService;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 获取我成立的板块列表
     */
    @PostMapping("/getMyClubs")
    public Map<String, Object> getMyClubs(
            @RequestParam Integer userId,
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> data = clubService.getClubList(clubName, null, userId, status, pageNumber, pageSize);

        result.put("success", true);
        result.put("message", "获取我成立的板块列表成功");
        result.put("data", data);

        return result;
    }

    /**
     * 获取板块详情
     */
    @PostMapping("/getClubDetail")
    public Map<String, Object> getClubDetail(@RequestParam Integer clubId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Club club = clubMapper.selectById(clubId);
            if (club != null) {
                List<Activity> activities = activityMapper.selectByClubId(clubId);
                List<User> members = clubMemberMapper.selectByClubId(clubId);
                
                result.put("success", true);
                result.put("message", "获取板块详情成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("club", club);
                    put("activities", activities);
                    put("members", members);
                }});
            } else {
                result.put("success", false);
                result.put("message", "板块不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取板块详情失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取活动列表
     */
    @PostMapping("/getActivityList")
    public Map<String, Object> getActivityList(
            @RequestParam Integer userId,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTimeBegin,
            @RequestParam(required = false) String startTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        Club club = clubMapper.selectByPresidentId(userId);
        if (club == null) {
            result.put("success", false);
            result.put("message", "未找到对应的板块信息");
            result.put("data", null);
            return result;
        }

        Integer clubId = club.getId();
        Map<String, Object> data = activityService.getActivityList(clubId, activityName, activityType, status, startTimeBegin, startTimeEnd, pageNumber, pageSize);

        result.put("success", true);
        result.put("message", "获取活动列表成功");
        result.put("data", data);

        return result;
    }

    /**
     * 新增活动
     */
    @PostMapping("/addActivity")
    public Map<String, Object> addActivity(
            @RequestParam Integer userId,
            @RequestParam(required = false) Integer clubId,
            @RequestParam String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer participantLimit,
            @RequestParam(required = false) String posters,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();

        Integer finalClubId = null;
        if (clubId != null) {
            // 如果传入了clubId，验证该clubId是否属于该userId（负责人）
            Club club = clubMapper.selectById(clubId);
            if (club == null || !club.getPresidentId().equals(userId)) {
                result.put("success", false);
                result.put("message", "未找到对应的板块信息或该板块不属于您");
                result.put("data", null);
                return result;
            }
            finalClubId = clubId;
        } else {
            // 如果没有传入clubId，使用原来的逻辑（通过userId查询）
            Club club = clubMapper.selectByPresidentId(userId);
            if (club == null) {
                result.put("success", false);
                result.put("message", "未找到对应的板块信息");
                result.put("data", null);
                return result;
            }
            finalClubId = club.getId();
        }
        Activity activity = new Activity();
        activity.setClubId(finalClubId);
        activity.setActivityName(activityName);
        activity.setActivityType(activityType);
        activity.setDescription(description);
        activity.setLocation(location);
        activity.setParticipantLimit(participantLimit);
        activity.setPosters(posters);
        activity.setCreateTime(new Date());
        if (status == null || status.isEmpty()) {
            activity.setStatus("草稿");
        } else {
            activity.setStatus(status);
        }

        try {
            if (startTime != null && !startTime.isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                activity.setStartTime(sdf.parse(startTime));
            }
            if (endTime != null && !endTime.isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                activity.setEndTime(sdf.parse(endTime));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Activity newActivity = activityService.addActivity(activity);
        if (newActivity != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("activityId", newActivity.getId());
            data.put("activityName", newActivity.getActivityName());

            result.put("success", true);
            result.put("message", "添加活动成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "添加活动失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 编辑活动
     */
    @PostMapping("/updateActivity")
    public Map<String, Object> updateActivity(
            @RequestParam Integer activityId,
            @RequestParam(required = false) Integer clubId,
            @RequestParam String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer participantLimit,
            @RequestParam(required = false) String posters,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();

        // 如果传入了clubId，验证该clubId是否属于当前活动的负责人
        if (clubId != null) {
            Activity existingActivity = activityMapper.selectById(activityId);
            if (existingActivity != null) {
                Club existingClub = clubMapper.selectById(existingActivity.getClubId());
                if (existingClub != null) {
                    Club newClub = clubMapper.selectById(clubId);
                    if (newClub == null || !newClub.getPresidentId().equals(existingClub.getPresidentId())) {
                        result.put("success", false);
                        result.put("message", "该板块不属于您");
                        result.put("data", null);
                        return result;
                    }
                }
            }
        }

        Activity activity = new Activity();
        activity.setId(activityId);
        if (clubId != null) {
            activity.setClubId(clubId);
        }
        activity.setActivityName(activityName);
        activity.setActivityType(activityType);
        activity.setDescription(description);
        activity.setLocation(location);
        activity.setParticipantLimit(participantLimit);
        activity.setPosters(posters);
        if (status != null && !status.isEmpty()) {
            activity.setStatus(status);
        }

        try {
            if (startTime != null && !startTime.isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                activity.setStartTime(sdf.parse(startTime));
            }
            if (endTime != null && !endTime.isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                activity.setEndTime(sdf.parse(endTime));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean success = activityService.updateActivity(activity);
        if (success) {
            result.put("success", true);
            result.put("message", "编辑活动成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "编辑活动失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 删除活动
     */
    @PostMapping("/deleteActivity")
    public Map<String, Object> deleteActivity(@RequestParam Integer activityId) {
        Map<String, Object> result = new HashMap<>();

        boolean success = activityService.deleteActivity(activityId);
        if (success) {
            result.put("success", true);
            result.put("message", "删除活动成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除活动失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 获取活动详情
     */
    @PostMapping("/getActivityDetail")
    public Map<String, Object> getActivityDetail(@RequestParam Integer activityId) {
        Map<String, Object> result = new HashMap<>();

        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Map<String, Object> data = new HashMap<>();
            data.put("id", activity.getId());
            data.put("clubId", activity.getClubId());
            data.put("clubName", activity.getClubName());
            data.put("activityName", activity.getActivityName());
            data.put("activityType", activity.getActivityType());
            data.put("description", activity.getDescription());
            data.put("startTime", activity.getStartTime() != null ? sdf.format(activity.getStartTime()) : "");
            data.put("endTime", activity.getEndTime() != null ? sdf.format(activity.getEndTime()) : "");
            data.put("location", activity.getLocation());
            data.put("participantLimit", activity.getParticipantLimit());
            data.put("posters", activity.getPosters());
            data.put("status", activity.getStatus());
            data.put("rejectReason", activity.getRejectReason());
            data.put("createTime", activity.getCreateTime() != null ? sdf.format(activity.getCreateTime()) : "");

            result.put("success", true);
            result.put("message", "获取活动详情成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "活动不存在");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 上传活动海报
     */
    @PostMapping("/uploadActivityPoster")
    public Map<String, Object> uploadActivityPoster(
            @RequestParam MultipartFile file) {
        Map<String, Object> result = new HashMap<>();

        if (file == null || file.isEmpty()) {
            result.put("success", false);
            result.put("message", "请选择要上传的文件");
            result.put("data", null);
            return result;
        }

        if (file.getSize() > maxSize) {
            result.put("success", false);
            result.put("message", "文件大小不能超过" + (maxSize / 1024 / 1024) + "MB");
            result.put("data", null);
            return result;
        }

        String contentType = file.getContentType();
        if (!contentType.startsWith("image/")) {
            result.put("success", false);
            result.put("message", "请上传图片文件");
            result.put("data", null);
            return result;
        }

        try {
            byte[] fileBytes = file.getBytes();
            String posterUrl = FileUploadUtil.uploadAvatar(
                    fileBytes,
                    uploadPath,
                    urlPrefix);

            if (posterUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                result.put("data", null);
                return result;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("posterUrl", posterUrl);

            result.put("success", true);
            result.put("message", "海报上传成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "海报上传异常");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 提交审核
     */
    @PostMapping("/submitActivity")
    public Map<String, Object> submitActivity(@RequestParam Integer activityId) {
        Map<String, Object> result = new HashMap<>();

        boolean success = activityService.submitActivity(activityId);
        if (success) {
            result.put("success", true);
            result.put("message", "提交审核成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "提交审核失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 取消活动
     */
    @PostMapping("/cancelActivity")
    public Map<String, Object> cancelActivity(@RequestParam Integer activityId) {
        Map<String, Object> result = new HashMap<>();

        boolean success = activityService.cancelActivity(activityId);
        if (success) {
            result.put("success", true);
            result.put("message", "取消活动成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "取消活动失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 导出活动列表为Excel
     */
    @PostMapping("/exportActivityList")
    public void exportActivityList(
            @RequestParam Integer userId,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTimeBegin,
            @RequestParam(required = false) String startTimeEnd,
            HttpServletResponse response) {
        try {
            Club club = clubMapper.selectByPresidentId(userId);
            if (club == null) {
                return;
            }

            Integer clubId = club.getId();
            Map<String, Object> data = activityService.getActivityList(clubId, activityName, activityType, status, startTimeBegin, startTimeEnd, 1, 10000);
            @SuppressWarnings("unchecked")
            List<Activity> activities = (List<Activity>) data.get("activities");

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("活动列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "活动名称", "活动类型", "活动时间", "活动地点", "参与人数限制", "活动状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < activities.size(); i++) {
                Activity activity = activities.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(activity.getId());
                row.createCell(1).setCellValue(activity.getActivityName());
                row.createCell(2).setCellValue(activity.getActivityType() != null ? activity.getActivityType() : "");
                row.createCell(3).setCellValue(activity.getStartTime() != null ? sdf.format(activity.getStartTime()) : "");
                row.createCell(4).setCellValue(activity.getLocation() != null ? activity.getLocation() : "");
                row.createCell(5).setCellValue(activity.getParticipantLimit() != null ? activity.getParticipantLimit() : 0);
                row.createCell(6).setCellValue(activity.getStatus());
                row.createCell(7).setCellValue(activity.getCreateTime() != null ? sdf.format(activity.getCreateTime()) : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"activity_list.xlsx\"");

            OutputStream out = response.getOutputStream();
            workbook.write(out);
            out.flush();
            out.close();
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

