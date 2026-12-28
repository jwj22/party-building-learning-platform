package com.mynote.controller;

import com.mynote.entity.ActivityParticipant;
import com.mynote.mapper.ActivityParticipantMapper;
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
 * 活动报名控制器（负责人端）
 */
@RestController
@RequestMapping("/api/clubManager")
public class ActivityParticipantController {

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    /**
     * 获取活动报名列表（负责人端）
     */
    @PostMapping("/getActivityParticipantList")
    public Map<String, Object> getActivityParticipantList(
            @RequestParam Integer presidentId,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ActivityParticipant> participants = activityParticipantMapper.selectByPresidentId(presidentId, activityName, studentName, status, offset, pageSize);
            int total = activityParticipantMapper.countByPresidentId(presidentId, activityName, studentName, status);
            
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
     * 审批通过（负责人端）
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
     * 审批拒绝（负责人端）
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

