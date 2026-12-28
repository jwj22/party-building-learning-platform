package com.mynote.controller;

import com.mynote.entity.Activity;
import com.mynote.entity.Club;
import com.mynote.entity.ClubApplication;
import com.mynote.entity.ClubEstablishmentApplication;
import com.mynote.entity.User;
import com.mynote.mapper.ActivityMapper;
import com.mynote.mapper.ClubApplicationMapper;
import com.mynote.mapper.ClubCategoryMapper;
import com.mynote.mapper.ClubEstablishmentApplicationMapper;
import com.mynote.mapper.ClubMapper;
import com.mynote.mapper.ClubMemberMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端板块控制器
 */
@RestController
@RequestMapping("/api/student")
public class StudentClubController {

    @Autowired
    private ClubMapper clubMapper;

    @Autowired
    private ClubApplicationMapper clubApplicationMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    @Autowired
    private ClubEstablishmentApplicationMapper clubEstablishmentApplicationMapper;

    @Autowired
    private ClubCategoryMapper clubCategoryMapper;

    @Autowired
    private com.mynote.mapper.ActivityParticipantMapper activityParticipantMapper;

    /**
     * 获取板块列表（仅展示正常状态的板块）
     */
    @PostMapping("/getClubList")
    public Map<String, Object> getClubList(
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String presidentName,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "12") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            Integer categoryIdInt = null;
            if (categoryId != null && !categoryId.isEmpty() && !"null".equals(categoryId)) {
                try {
                    categoryIdInt = Integer.parseInt(categoryId);
                } catch (NumberFormatException e) {
                    categoryIdInt = null;
                }
            }
            
            int offset = (pageNumber - 1) * pageSize;
            List<Club> clubs = clubMapper.selectForStudent(clubName, categoryIdInt, presidentName, offset, pageSize);
            long total = clubMapper.countForStudent(clubName, categoryIdInt, presidentName);
            
            result.put("success", true);
            result.put("message", "获取板块列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("clubs", clubs);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取板块列表失败: " + e.getMessage());
            e.printStackTrace();
        }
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
            if (club != null && "正常".equals(club.getStatus())) {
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
                result.put("message", "板块不存在或已下线");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取板块详情失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 提交板块申请
     */
    @PostMapping("/applyForClub")
    public Map<String, Object> applyForClub(
            @RequestParam Integer clubId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ClubApplication existingApplication = clubApplicationMapper.selectByClubIdAndStudentId(clubId, studentId);
            if (existingApplication != null) {
                result.put("success", false);
                result.put("message", "您已经申请过此板块");
                return result;
            }
            
            ClubApplication application = new ClubApplication();
            application.setClubId(clubId);
            application.setStudentId(studentId);
            application.setStatus("待审核");
            application.setApplyTime(new Date());
            
            int rows = clubApplicationMapper.insert(application);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "申请提交成功，请等待负责人审核");
                result.put("data", new HashMap<String, Object>() {{
                    put("applicationId", application.getId());
                    put("status", "待审核");
                }});
            } else {
                result.put("success", false);
                result.put("message", "申请提交失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "申请提交异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取学生的申请列表
     */
    @PostMapping("/getMyApplications")
    public Map<String, Object> getMyApplications(@RequestParam Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ClubApplication> applications = clubApplicationMapper.selectByStudentId(studentId);
            
            result.put("success", true);
            result.put("message", "获取申请列表成功");
            result.put("data", applications);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取申请列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取学生已加入的板块列表
     */
    @PostMapping("/getMyClubs")
    public Map<String, Object> getMyClubs(@RequestParam Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Club> clubs = clubMemberMapper.selectByStudentId(studentId);
            
            result.put("success", true);
            result.put("message", "获取我的板块列表成功");
            result.put("data", clubs);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取我的板块列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 退出板块
     */
    @PostMapping("/quitClub")
    public Map<String, Object> quitClub(
            @RequestParam Integer clubId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查是否为负责人，负责人不能退出
            Club club = clubMapper.selectById(clubId);
            if (club != null && club.getPresidentId() != null && club.getPresidentId().equals(studentId)) {
                result.put("success", false);
                result.put("message", "负责人不能退出板块，请先转让负责人身份");
                return result;
            }
            
            int rows = clubMemberMapper.deleteByClubIdAndStudentId(clubId, studentId);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "退出板块成功");
            } else {
                result.put("success", false);
                result.put("message", "退出板块失败，您可能不是该板块成员");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "退出板块异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 提交板块成立申请
     */
    @PostMapping("/submitClubEstablishmentApplication")
    public Map<String, Object> submitClubEstablishmentApplication(
            @RequestParam Integer studentId,
            @RequestParam String clubName,
            @RequestParam Integer categoryId,
            @RequestParam(required = false) String logo,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String foundingTime,
            @RequestParam(required = false) String presidentPhone,
            @RequestParam String purpose,
            @RequestParam String constitution,
            @RequestParam String founderInfo,
            @RequestParam String advisorInfo,
            @RequestParam String activityPlan) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ClubEstablishmentApplication application = new ClubEstablishmentApplication();
            application.setStudentId(studentId);
            application.setClubName(clubName);
            application.setCategoryId(categoryId);
            application.setLogo(logo);
            application.setDescription(description);
            if (foundingTime != null && !foundingTime.isEmpty()) {
                try {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                    application.setFoundingTime(sdf.parse(foundingTime));
                } catch (Exception e) {
                    // 日期解析失败，设置为null
                }
            }
            application.setPresidentPhone(presidentPhone);
            application.setPurpose(purpose);
            application.setConstitution(constitution);
            application.setFounderInfo(founderInfo);
            application.setAdvisorInfo(advisorInfo);
            application.setActivityPlan(activityPlan);
            application.setStatus("审核中");
            application.setApplyTime(new Date());
            
            int rows = clubEstablishmentApplicationMapper.insert(application);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "申请提交成功，请等待管理员审核");
                result.put("data", new HashMap<String, Object>() {{
                    put("applicationId", application.getId());
                    put("status", "审核中");
                }});
            } else {
                result.put("success", false);
                result.put("message", "申请提交失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "申请提交异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取学生的板块成立申请列表
     */
    @PostMapping("/getMyClubEstablishmentApplications")
    public Map<String, Object> getMyClubEstablishmentApplications(@RequestParam Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ClubEstablishmentApplication> applications = clubEstablishmentApplicationMapper.selectByStudentId(studentId);
            
            result.put("success", true);
            result.put("message", "获取申请列表成功");
            result.put("data", applications);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取申请列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取所有板块分类列表（用于下拉选择）
     */
    @PostMapping("/getAllClubCategories")
    public Map<String, Object> getAllClubCategories() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<com.mynote.entity.ClubCategory> categories = clubCategoryMapper.findAll();
            
            result.put("success", true);
            result.put("message", "获取分类列表成功");
            result.put("data", categories);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取分类列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取学生已加入板块的活动列表（仅展示已通过和进行中的活动）
     */
    @PostMapping("/getActivityList")
    public Map<String, Object> getActivityList(
            @RequestParam Integer studentId,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String startTimeBegin,
            @RequestParam(required = false) String startTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<Activity> activities = activityMapper.selectByStudentIdAndStatus(
                    studentId, activityName, activityType, clubName, startTimeBegin, startTimeEnd, offset, pageSize);
            long total = activityMapper.selectByStudentIdAndStatusCount(
                    studentId, activityName, activityType, clubName, startTimeBegin, startTimeEnd);
            
            result.put("success", true);
            result.put("message", "获取活动列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("activities", activities);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取活动列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取活动详情（学生端）
     */
    @PostMapping("/getActivityDetail")
    public Map<String, Object> getActivityDetail(@RequestParam Integer activityId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Activity activity = activityMapper.selectById(activityId);
            if (activity != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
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
                data.put("createTime", activity.getCreateTime() != null ? sdf.format(activity.getCreateTime()) : "");
                
                result.put("success", true);
                result.put("message", "获取活动详情成功");
                result.put("data", data);
            } else {
                result.put("success", false);
                result.put("message", "活动不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取活动详情失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 报名参加活动
     */
    @PostMapping("/applyForActivity")
    public Map<String, Object> applyForActivity(
            @RequestParam Integer activityId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查活动是否存在且状态为已通过或进行中
            Activity activity = activityMapper.selectById(activityId);
            if (activity == null) {
                result.put("success", false);
                result.put("message", "活动不存在");
                return result;
            }
            if (!"已通过".equals(activity.getStatus()) && !"进行中".equals(activity.getStatus())) {
                result.put("success", false);
                result.put("message", "该活动当前状态不允许报名");
                return result;
            }
            
            // 检查学生是否已加入该板块
            com.mynote.entity.Club club = clubMapper.selectById(activity.getClubId());
            if (club == null) {
                result.put("success", false);
                result.put("message", "板块不存在");
                return result;
            }
            int memberCount = clubMemberMapper.checkExists(activity.getClubId(), studentId);
            if (memberCount == 0) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法报名参加活动");
                return result;
            }
            
            // 检查是否已经报名
            com.mynote.entity.ActivityParticipant existingParticipant = activityParticipantMapper.selectByActivityIdAndStudentId(activityId, studentId);
            if (existingParticipant != null) {
                result.put("success", false);
                result.put("message", "您已经报名参加此活动");
                return result;
            }
            
            // 检查报名人数限制
            if (activity.getParticipantLimit() != null) {
                int currentCount = activityParticipantMapper.countByActivityId(activityId);
                if (currentCount >= activity.getParticipantLimit()) {
                    result.put("success", false);
                    result.put("message", "活动报名人数已满");
                    return result;
                }
            }
            
            // 创建报名记录
            com.mynote.entity.ActivityParticipant participant = new com.mynote.entity.ActivityParticipant();
            participant.setActivityId(activityId);
            participant.setStudentId(studentId);
            participant.setStatus("待审核");
            participant.setApplyTime(new Date());
            
            int rows = activityParticipantMapper.insert(participant);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "报名成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("participantId", participant.getId());
                }});
            } else {
                result.put("success", false);
                result.put("message", "报名失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "报名异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 检查学生是否已报名活动
     */
    @PostMapping("/checkActivityParticipant")
    public Map<String, Object> checkActivityParticipant(
            @RequestParam Integer activityId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            com.mynote.entity.ActivityParticipant participant = activityParticipantMapper.selectByActivityIdAndStudentId(activityId, studentId);
            result.put("success", true);
            result.put("data", new HashMap<String, Object>() {{
                put("isParticipant", participant != null);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "检查失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取活动的报名人数
     */
    @PostMapping("/getActivityParticipantCount")
    public Map<String, Object> getActivityParticipantCount(@RequestParam Integer activityId) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = activityParticipantMapper.countByActivityId(activityId);
            result.put("success", true);
            result.put("data", new HashMap<String, Object>() {{
                put("count", count);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取报名人数失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取学生的活动申请记录
     */
    @PostMapping("/getMyActivityParticipantList")
    public Map<String, Object> getMyActivityParticipantList(@RequestParam Integer studentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<com.mynote.entity.ActivityParticipant> participants = activityParticipantMapper.selectByStudentIdWithDetails(studentId);
            result.put("success", true);
            result.put("message", "获取活动申请记录成功");
            result.put("data", participants);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取活动申请记录失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}

