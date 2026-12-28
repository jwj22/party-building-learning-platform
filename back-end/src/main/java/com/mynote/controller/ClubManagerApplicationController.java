package com.mynote.controller;

import com.mynote.entity.ClubApplication;
import com.mynote.mapper.ClubApplicationMapper;
import com.mynote.mapper.ClubMemberMapper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 负责人端申请审批控制器
 */
@RestController
@RequestMapping("/api/clubManager")
public class ClubManagerApplicationController {

    @Autowired
    private ClubApplicationMapper clubApplicationMapper;

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    /**
     * 获取申请列表
     */
    @PostMapping("/getClubApplicationList")
    public Map<String, Object> getClubApplicationList(
            @RequestParam Integer presidentId,
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ClubApplication> applications = clubApplicationMapper.selectByPresidentId(presidentId, clubName, studentName, status, offset, pageSize);
            int total = clubApplicationMapper.countByPresidentId(presidentId, clubName, studentName, status);
            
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

    /**
     * 审批通过
     */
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

    /**
     * 审批拒绝
     */
    @PostMapping("/rejectClubApplication")
    public Map<String, Object> rejectClubApplication(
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
            
            application.setStatus("已拒绝");
            application.setReviewTime(new Date());
            application.setReviewerId(reviewerId);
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

    /**
     * 获取成员列表
     */
    @PostMapping("/getMemberList")
    public Map<String, Object> getMemberList(
            @RequestParam Integer presidentId,
            @RequestParam(required = false) String studentIdNo,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<Map<String, Object>> members = clubMemberMapper.selectMemberListByPresidentId(presidentId, studentIdNo, studentName, role, status, offset, pageSize);
            int total = clubMemberMapper.countMemberListByPresidentId(presidentId, studentIdNo, studentName, role, status);
            
            result.put("success", true);
            result.put("message", "获取成员列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("members", members);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取成员列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 移除成员
     */
    @PostMapping("/removeMember")
    public Map<String, Object> removeMember(
            @RequestParam Integer clubId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int deleted = clubMemberMapper.deleteByClubIdAndStudentId(clubId, studentId);
            if (deleted > 0) {
                result.put("success", true);
                result.put("message", "移除成员成功");
            } else {
                result.put("success", false);
                result.put("message", "移除成员失败，成员不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "移除成员失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 导出成员列表为Excel
     */
    @PostMapping("/exportMemberList")
    public void exportMemberList(
            @RequestParam Integer presidentId,
            @RequestParam(required = false) String studentIdNo,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            HttpServletResponse response) {
        try {
            List<Map<String, Object>> members = clubMemberMapper.selectMemberListByPresidentId(presidentId, studentIdNo, studentName, role, status, 0, 10000);
            
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("成员列表");
            
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "班级", "专业", "成员角色", "申请状态", "加入时间", "申请时间", "审核时间", "板块名称"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < members.size(); i++) {
                Map<String, Object> member = members.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(member.get("studentIdNo") != null ? member.get("studentIdNo").toString() : "");
                row.createCell(1).setCellValue(member.get("studentName") != null ? member.get("studentName").toString() : "");
                row.createCell(2).setCellValue(member.get("className") != null ? member.get("className").toString() : "");
                row.createCell(3).setCellValue(member.get("major") != null ? member.get("major").toString() : "");
                row.createCell(4).setCellValue(member.get("role") != null ? member.get("role").toString() : "");
                row.createCell(5).setCellValue(member.get("status") != null ? member.get("status").toString() : "");
                row.createCell(6).setCellValue(member.get("joinTime") != null ? sdf.format(member.get("joinTime")) : "");
                row.createCell(7).setCellValue(member.get("applyTime") != null ? sdf.format(member.get("applyTime")) : "");
                row.createCell(8).setCellValue(member.get("reviewTime") != null ? sdf.format(member.get("reviewTime")) : "");
                row.createCell(9).setCellValue(member.get("clubName") != null ? member.get("clubName").toString() : "");
            }
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"member_list.xlsx\"");
            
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

