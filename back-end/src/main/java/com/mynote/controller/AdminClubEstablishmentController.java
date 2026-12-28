package com.mynote.controller;

import com.mynote.entity.Club;
import com.mynote.entity.ClubEstablishmentApplication;
import com.mynote.entity.User;
import com.mynote.mapper.ClubEstablishmentApplicationMapper;
import com.mynote.mapper.ClubMapper;
import com.mynote.mapper.UserMapper;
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

@RestController
@RequestMapping("/api/admin")
public class AdminClubEstablishmentController {

    @Autowired
    private ClubEstablishmentApplicationMapper clubEstablishmentApplicationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ClubMapper clubMapper;

    @PostMapping("/getClubEstablishmentApplicationList")
    public Map<String, Object> getClubEstablishmentApplicationList(
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String applyTimeBegin,
            @RequestParam(required = false) String applyTimeEnd,
            @RequestParam(required = false, defaultValue = "1") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ClubEstablishmentApplication> applications = clubEstablishmentApplicationMapper.selectAll(clubName, status, applyTimeBegin, applyTimeEnd, offset, pageSize);
            int total = clubEstablishmentApplicationMapper.countAll(clubName, status, applyTimeBegin, applyTimeEnd);
            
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

    @PostMapping("/getClubEstablishmentApplicationDetail")
    public Map<String, Object> getClubEstablishmentApplicationDetail(
            @RequestParam Integer applicationId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ClubEstablishmentApplication application = clubEstablishmentApplicationMapper.selectById(applicationId);
            if (application == null) {
                result.put("success", false);
                result.put("message", "申请记录不存在");
                return result;
            }
            
            result.put("success", true);
            result.put("message", "获取申请详情成功");
            result.put("data", application);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取申请详情失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/approveClubEstablishmentApplication")
    public Map<String, Object> approveClubEstablishmentApplication(
            @RequestParam Integer applicationId,
            @RequestParam Integer reviewerId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ClubEstablishmentApplication application = clubEstablishmentApplicationMapper.selectById(applicationId);
            if (application == null) {
                result.put("success", false);
                result.put("message", "申请记录不存在");
                return result;
            }
            
            if (!"审核中".equals(application.getStatus())) {
                result.put("success", false);
                result.put("message", "该申请已处理，无法重复审批");
                return result;
            }
            
            application.setStatus("已通过");
            application.setReviewTime(new Date());
            application.setReviewerId(reviewerId);
            clubEstablishmentApplicationMapper.update(application);
            
            // 将发起人的身份修改为负责人
            User founder = userMapper.findById(application.getStudentId());
            if (founder != null) {
                founder.setRole("负责人");
                userMapper.updateUser(founder);
            }
            
            // 往板块表新增一条数据
            Club club = new Club();
            club.setClubName(application.getClubName());
            if (application.getCategoryId() != null) {
                club.setCategoryId(String.valueOf(application.getCategoryId()));
            }
            club.setLogo(application.getLogo());
            club.setDescription(application.getDescription());
            club.setFoundingTime(application.getFoundingTime());
            club.setPresidentId(application.getStudentId());
            club.setStatus("正常");
            clubMapper.addClub(club);
            
            result.put("success", true);
            result.put("message", "审批通过成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审批通过失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/rejectClubEstablishmentApplication")
    public Map<String, Object> rejectClubEstablishmentApplication(
            @RequestParam Integer applicationId,
            @RequestParam Integer reviewerId,
            @RequestParam String rejectReason) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ClubEstablishmentApplication application = clubEstablishmentApplicationMapper.selectById(applicationId);
            if (application == null) {
                result.put("success", false);
                result.put("message", "申请记录不存在");
                return result;
            }
            
            if (!"审核中".equals(application.getStatus())) {
                result.put("success", false);
                result.put("message", "该申请已处理，无法重复审批");
                return result;
            }
            
            application.setStatus("已拒绝");
            application.setReviewTime(new Date());
            application.setReviewerId(reviewerId);
            application.setRejectReason(rejectReason);
            clubEstablishmentApplicationMapper.update(application);
            
            result.put("success", true);
            result.put("message", "审批拒绝成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审批拒绝失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    @PostMapping("/exportClubEstablishmentApplicationList")
    public void exportClubEstablishmentApplicationList(
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String applyTimeBegin,
            @RequestParam(required = false) String applyTimeEnd,
            HttpServletResponse response) {
        try {
            List<ClubEstablishmentApplication> applications = clubEstablishmentApplicationMapper.selectAll(clubName, status, applyTimeBegin, applyTimeEnd, 0, 10000);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("板块成立申请列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "板块名称", "板块分类", "板块简介", "成立时间", "负责人电话", "发起人", "学号", "申请状态", "申请时间", "审核时间", "拒绝原因"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < applications.size(); i++) {
                ClubEstablishmentApplication application = applications.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(application.getId());
                row.createCell(1).setCellValue(application.getClubName() != null ? application.getClubName() : "");
                row.createCell(2).setCellValue(application.getCategoryName() != null ? application.getCategoryName() : "");
                row.createCell(3).setCellValue(application.getDescription() != null ? application.getDescription() : "");
                row.createCell(4).setCellValue(application.getFoundingTime() != null ? new SimpleDateFormat("yyyy-MM-dd").format(application.getFoundingTime()) : "");
                row.createCell(5).setCellValue(application.getPresidentPhone() != null ? application.getPresidentPhone() : "");
                row.createCell(6).setCellValue(application.getStudentName() != null ? application.getStudentName() : "");
                row.createCell(7).setCellValue(application.getStudentIdNo() != null ? application.getStudentIdNo() : "");
                row.createCell(8).setCellValue(application.getStatus() != null ? application.getStatus() : "");
                row.createCell(9).setCellValue(application.getApplyTime() != null ? sdf.format(application.getApplyTime()) : "");
                row.createCell(10).setCellValue(application.getReviewTime() != null ? sdf.format(application.getReviewTime()) : "");
                row.createCell(11).setCellValue(application.getRejectReason() != null ? application.getRejectReason() : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"club_establishment_application_list.xlsx\"");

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

