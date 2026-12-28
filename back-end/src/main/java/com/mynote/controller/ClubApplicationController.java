package com.mynote.controller;

import com.mynote.entity.ClubApplication;
import com.mynote.mapper.ClubApplicationMapper;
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

@RestController
@RequestMapping("/api/admin")
public class ClubApplicationController {

    @Autowired
    private ClubApplicationMapper clubApplicationMapper;

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    @PostMapping("/getClubApplicationList")
    public Map<String, Object> getClubApplicationList(
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ClubApplication> applications = clubApplicationMapper.selectAll(clubName, studentName, status, offset, pageSize);
            int total = clubApplicationMapper.countAll(clubName, studentName, status);
            
            result.put("success", true);
            result.put("message", "获取申请列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("applications", applications);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取申请列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/approveClubApplication")
    public Map<String, Object> approveClubApplication(
            @RequestParam Integer applicationId,
            @RequestParam Integer reviewerId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ClubApplication application = clubApplicationMapper.selectById(applicationId);
            if (application == null) {
                result.put("success", false);
                result.put("message", "申请记录不存在");
                return result;
            }
            
            if (!"待审核".equals(application.getStatus())) {
                result.put("success", false);
                result.put("message", "该申请已处理，无法重复审批");
                return result;
            }
            
            int approvedCount = clubApplicationMapper.checkApprovedApplication(application.getClubId(), application.getStudentId());
            if (approvedCount > 0) {
                result.put("success", false);
                result.put("message", "该学生对该板块已有已通过的申请");
                return result;
            }
            
            int exists = clubMemberMapper.checkExists(application.getClubId(), application.getStudentId());
            if (exists > 0) {
                result.put("success", false);
                result.put("message", "该学生已经是该板块成员");
                return result;
            }
            
            application.setStatus("已通过");
            application.setReviewTime(new Date());
            application.setReviewerId(reviewerId);
            clubApplicationMapper.update(application);
            
            clubMemberMapper.insert(application.getClubId(), application.getStudentId());
            
            result.put("success", true);
            result.put("message", "审批通过成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审批通过失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/rejectClubApplication")
    public Map<String, Object> rejectClubApplication(
            @RequestParam Integer applicationId,
            @RequestParam Integer reviewerId,
            @RequestParam String rejectReason) {   // 添加 rejectReason 参数

        Map<String, Object> result = new HashMap<>();
        try {
            ClubApplication application = clubApplicationMapper.selectById(applicationId);
            if (application == null) {
                result.put("success", false);
                result.put("message", "申请记录不存在");
                return result;
            }

            if (!"待审核".equals(application.getStatus())) {
                result.put("success", false);
                result.put("message", "该申请已处理，无法重复审批");
                return result;
            }

            // 校验拒绝原因长度（可选）
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "拒绝原因不能为空");
                return result;
            }
            if (rejectReason.length() < 5 || rejectReason.length() > 500) {
                result.put("success", false);
                result.put("message", "拒绝原因长度需在5-500字符之间");
                return result;
            }

            application.setStatus("已拒绝");
            application.setReviewTime(new Date());
            application.setReviewerId(reviewerId);
            application.setRejectReason(rejectReason); // 设置拒绝原因
            clubApplicationMapper.update(application);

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

