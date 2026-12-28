package com.mynote.controller;

import com.mynote.entity.Activity;
import com.mynote.entity.ActivityParticipant;
import com.mynote.mapper.ActivityMapper;
import com.mynote.mapper.ActivityParticipantMapper;
import com.mynote.service.ActivityService;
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
 * 活动控制器（管理员端）
 */
@RestController
@RequestMapping("/api/admin")
public class AdminActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 获取活动列表（管理员端，查询所有活动）
     */
    @PostMapping("/getActivityList")
    public Map<String, Object> getActivityList(
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTimeBegin,
            @RequestParam(required = false) String startTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        // 管理员端查询所有活动，不限制clubId
        Map<String, Object> data = activityService.getActivityList(null, activityName, activityType, status, startTimeBegin, startTimeEnd, pageNumber, pageSize);

        result.put("success", true);
        result.put("message", "获取活动列表成功");
        result.put("data", data);

        return result;
    }

    /**
     * 新增活动（管理员端）
     */
    @PostMapping("/addActivity")
    public Map<String, Object> addActivity(
            @RequestParam Integer clubId,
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

        Activity activity = new Activity();
        activity.setClubId(clubId);
        activity.setActivityName(activityName);
        activity.setActivityType(activityType);
        activity.setDescription(description);
        activity.setLocation(location);
        activity.setParticipantLimit(participantLimit);
        activity.setPosters(posters);
        activity.setCreateTime(new Date());
        if (status == null || status.isEmpty()) {
            activity.setStatus("待审核");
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
     * 编辑活动（管理员端）
     */
    @PostMapping("/updateActivity")
    public Map<String, Object> updateActivity(
            @RequestParam Integer activityId,
            @RequestParam Integer clubId,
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

        Activity activity = new Activity();
        activity.setId(activityId);
        activity.setClubId(clubId);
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
     * 删除活动（管理员端）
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
     * 获取活动详情（管理员端）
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
     * 上传活动海报（管理员端）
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
     * 导出活动列表为Excel（管理员端）
     */
    @PostMapping("/exportActivityList")
    public void exportActivityList(
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTimeBegin,
            @RequestParam(required = false) String startTimeEnd,
            HttpServletResponse response) {
        try {
            Map<String, Object> data = activityService.getActivityList(null, activityName, activityType, status, startTimeBegin, startTimeEnd, 1, 10000);
            @SuppressWarnings("unchecked")
            List<Activity> activities = (List<Activity>) data.get("activities");

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("活动列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "板块名称", "活动名称", "活动类型", "活动时间", "活动地点", "参与人数限制", "活动状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < activities.size(); i++) {
                Activity activity = activities.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(activity.getId());
                row.createCell(1).setCellValue(activity.getClubName() != null ? activity.getClubName() : "");
                row.createCell(2).setCellValue(activity.getActivityName());
                row.createCell(3).setCellValue(activity.getActivityType() != null ? activity.getActivityType() : "");
                row.createCell(4).setCellValue(activity.getStartTime() != null ? sdf.format(activity.getStartTime()) : "");
                row.createCell(5).setCellValue(activity.getLocation() != null ? activity.getLocation() : "");
                row.createCell(6).setCellValue(activity.getParticipantLimit() != null ? activity.getParticipantLimit() : 0);
                row.createCell(7).setCellValue(activity.getStatus());
                row.createCell(8).setCellValue(activity.getCreateTime() != null ? sdf.format(activity.getCreateTime()) : "");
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

    /**
     * 审核通过活动
     */
    @PostMapping("/approveActivity")
    public Map<String, Object> approveActivity(
            @RequestParam Integer activityId,
            @RequestParam Integer reviewerId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Activity activity = activityMapper.selectById(activityId);
            if (activity == null) {
                result.put("success", false);
                result.put("message", "活动不存在");
                return result;
            }

            if (!"待审核".equals(activity.getStatus())) {
                result.put("success", false);
                result.put("message", "该活动已处理，无法重复审核");
                return result;
            }

            activityMapper.updateStatus(activityId, "已通过");

            result.put("success", true);
            result.put("message", "审核通过成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审核通过失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 审核拒绝活动
     */
    @PostMapping("/rejectActivity")
    public Map<String, Object> rejectActivity(
            @RequestParam Integer activityId,
            @RequestParam Integer reviewerId,
            @RequestParam String rejectReason) {
        Map<String, Object> result = new HashMap<>();
        try {
            Activity activity = activityMapper.selectById(activityId);
            if (activity == null) {
                result.put("success", false);
                result.put("message", "活动不存在");
                return result;
            }

            if (!"待审核".equals(activity.getStatus())) {
                result.put("success", false);
                result.put("message", "该活动已处理，无法重复审核");
                return result;
            }

            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "拒绝原因不能为空");
                return result;
            }

            if (rejectReason.length() < 5 || rejectReason.length() > 500) {
                result.put("success", false);
                result.put("message", "拒绝原因长度必须在5-500字符之间");
                return result;
            }

            activityMapper.updateStatusAndRejectReason(activityId, "已拒绝", rejectReason.trim());

            result.put("success", true);
            result.put("message", "审核拒绝成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审核拒绝失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取活动报名列表（管理员端）
     */
    @PostMapping("/getActivityParticipantList")
    public Map<String, Object> getActivityParticipantList(
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ActivityParticipant> participants = activityParticipantMapper.selectAll(activityName, studentName, status, offset, pageSize);
            int total = activityParticipantMapper.countAll(activityName, studentName, status);
            
            result.put("success", true);
            result.put("message", "获取报名列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("participants", participants);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取报名列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 审批通过（管理员端）
     */
    @PostMapping("/approveActivityParticipant")
    public Map<String, Object> approveActivityParticipant(
            @RequestParam Integer participantId,
            @RequestParam Integer reviewerId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ActivityParticipant participant = activityParticipantMapper.selectById(participantId);
            if (participant == null) {
                result.put("success", false);
                result.put("message", "报名记录不存在");
                return result;
            }
            
            if (!"待审核".equals(participant.getStatus())) {
                result.put("success", false);
                result.put("message", "该报名已处理，无法重复审批");
                return result;
            }
            
            participant.setStatus("已通过");
            participant.setReviewTime(new Date());
            participant.setReviewerId(reviewerId);
            activityParticipantMapper.update(participant);
            
            result.put("success", true);
            result.put("message", "审批通过成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审批通过失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 审批拒绝（管理员端）
     */
    @PostMapping("/rejectActivityParticipant")
    public Map<String, Object> rejectActivityParticipant(
            @RequestParam Integer participantId,
            @RequestParam Integer reviewerId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ActivityParticipant participant = activityParticipantMapper.selectById(participantId);
            if (participant == null) {
                result.put("success", false);
                result.put("message", "报名记录不存在");
                return result;
            }
            
            if (!"待审核".equals(participant.getStatus())) {
                result.put("success", false);
                result.put("message", "该报名已处理，无法重复审批");
                return result;
            }
            
            participant.setStatus("已拒绝");
            participant.setReviewTime(new Date());
            participant.setReviewerId(reviewerId);
            activityParticipantMapper.update(participant);
            
            result.put("success", true);
            result.put("message", "审批拒绝成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审批拒绝失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

}

