package com.mynote.controller;

import com.mynote.entity.Club;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 板块控制器
 */
@RestController
@RequestMapping("/api/admin")
public class ClubController {

    @Autowired
    private ClubService clubService;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 获取板块列表
     */
    @PostMapping("/getClubList")
    public Map<String, Object> getClubList(
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Integer presidentId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> data = clubService.getClubList(clubName, categoryId, presidentId, status, pageNumber, pageSize);

        result.put("success", true);
        result.put("message", "获取板块列表成功");
        result.put("data", data);

        return result;
    }

    /**
     * 新增板块
     */
    @PostMapping("/addClub")
    public Map<String, Object> addClub(
            @RequestParam String clubName,
            @RequestParam String categoryId,
            @RequestParam String logo,
            @RequestParam String description,
            @RequestParam String foundingTime,
            @RequestParam Integer presidentId) {
        Map<String, Object> result = new HashMap<>();

        Club club = new Club();
        club.setClubName(clubName);
        club.setCategoryId(categoryId);
        club.setLogo(logo);
        club.setDescription(description);
        club.setPresidentId(presidentId);
        club.setStatus("审核中");

        try {
            java.text.SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            club.setFoundingTime(sdf.parse(foundingTime));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Club newClub = clubService.addClub(club);
        if (newClub != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("clubId", newClub.getId());
            data.put("clubName", newClub.getClubName());

            result.put("success", true);
            result.put("message", "添加板块成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "添加板块失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 编辑板块
     */
    @PostMapping("/updateClub")
    public Map<String, Object> updateClub(
            @RequestParam Integer clubId,
            @RequestParam String clubName,
            @RequestParam String categoryId,
            @RequestParam String logo,
            @RequestParam String description,
            @RequestParam String foundingTime,
            @RequestParam Integer presidentId) {
        Map<String, Object> result = new HashMap<>();

        Club club = new Club();
        club.setId(clubId);
        club.setClubName(clubName);
        club.setCategoryId(categoryId);
        club.setLogo(logo);
        club.setDescription(description);
        club.setPresidentId(presidentId);

        try {
            java.text.SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            club.setFoundingTime(sdf.parse(foundingTime));
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean success = clubService.updateClub(club);
        if (success) {
            result.put("success", true);
            result.put("message", "编辑板块成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "编辑板块失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 更新板块状态
     */
    @PostMapping("/updateClubStatus")
    public Map<String, Object> updateClubStatus(
            @RequestParam Integer clubId,
            @RequestParam String status) {
        Map<String, Object> result = new HashMap<>();

        boolean success = clubService.updateClubStatus(clubId, status);
        if (success) {
            result.put("success", true);
            result.put("message", "更新板块状态成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "更新板块状态失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 删除板块
     */
    @PostMapping("/deleteClub")
    public Map<String, Object> deleteClub(@RequestParam Integer clubId) {
        Map<String, Object> result = new HashMap<>();

        boolean success = clubService.deleteClub(clubId);
        if (success) {
            result.put("success", true);
            result.put("message", "删除板块成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除板块失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 获取板块详情
     */
    @PostMapping("/getClubDetail")
    public Map<String, Object> getClubDetail(@RequestParam Integer clubId) {
        Map<String, Object> result = new HashMap<>();

        Club club = clubService.getClubById(clubId);
        if (club != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Map<String, Object> data = new HashMap<>();
            data.put("id", club.getId());
            data.put("clubName", club.getClubName());
            data.put("categoryId", club.getCategoryId());
            data.put("categoryName", club.getCategoryName());
            data.put("logo", club.getLogo());
            data.put("description", club.getDescription());
            data.put("foundingTime", club.getFoundingTime() != null ? sdf.format(club.getFoundingTime()) : "");
            data.put("presidentId", club.getPresidentId());
            data.put("presidentName", club.getPresidentName());
            data.put("presidentPhone", club.getPresidentPhone());
            data.put("status", club.getStatus());
            data.put("createTime", club.getCreateTime());

            result.put("success", true);
            result.put("message", "获取板块详情成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "板块不存在");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 上传板块logo
     */
    @PostMapping("/uploadClubLogo")
    public Map<String, Object> uploadClubLogo(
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
            String logoUrl = FileUploadUtil.uploadAvatar(
                    fileBytes,
                    uploadPath,
                    urlPrefix);

            if (logoUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                result.put("data", null);
                return result;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("logoUrl", logoUrl);

            result.put("success", true);
            result.put("message", "logo上传成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "logo上传异常");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 导出板块列表为Excel
     */
    @PostMapping("/exportClubList")
    public void exportClubList(
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Integer presidentId,
            @RequestParam(required = false) String status,
            HttpServletResponse response) {
        try {
            Map<String, Object> data = clubService.getClubList(clubName, categoryId, presidentId, status, 1, 10000);
            @SuppressWarnings("unchecked")
            List<Club> clubs = (List<Club>) data.get("clubs");

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("板块列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "板块名称", "分类", "成立时间", "负责人", "联系电话", "板块状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat dateSdf = new SimpleDateFormat("yyyy-MM-dd");
            for (int i = 0; i < clubs.size(); i++) {
                Club club = clubs.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(club.getId());
                row.createCell(1).setCellValue(club.getClubName());
                row.createCell(2).setCellValue(club.getCategoryName() != null ? club.getCategoryName() : "");
                row.createCell(3).setCellValue(club.getFoundingTime() != null ? dateSdf.format(club.getFoundingTime()) : "");
                row.createCell(4).setCellValue(club.getPresidentName() != null ? club.getPresidentName() : "");
                row.createCell(5).setCellValue(club.getPresidentPhone() != null ? club.getPresidentPhone() : "");
                row.createCell(6).setCellValue(club.getStatus());
                row.createCell(7).setCellValue(club.getCreateTime() != null ? sdf.format(club.getCreateTime()) : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"club_list.xlsx\"");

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

