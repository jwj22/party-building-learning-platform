package com.mynote.controller;

import com.mynote.entity.Announcement;
import com.mynote.mapper.AnnouncementMapper;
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
 * 公告控制器（管理员端）
 */
@RestController
@RequestMapping("/api/admin")
public class AdminAnnouncementController {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 获取公告列表（管理员端）
     */
    @PostMapping("/getAnnouncementList")
    public Map<String, Object> getAnnouncementList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String publishTimeBegin,
            @RequestParam(required = false) String publishTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        int offset = (pageNumber - 1) * pageSize;
        List<Announcement> announcementList = announcementMapper.selectAll(title, publishTimeBegin, publishTimeEnd, offset, pageSize);
        int total = announcementMapper.countAll(title, publishTimeBegin, publishTimeEnd);

        Map<String, Object> data = new HashMap<>();
        data.put("announcementList", announcementList);
        data.put("total", total);
        data.put("pageNumber", pageNumber);
        data.put("pageSize", pageSize);

        result.put("success", true);
        result.put("message", "获取公告列表成功");
        result.put("data", data);

        return result;
    }

    /**
     * 新增公告（管理员端）
     */
    @PostMapping("/addAnnouncement")
    public Map<String, Object> addAnnouncement(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String images,
            @RequestParam Integer publisherId,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();

        if (status == null || status.isEmpty()) {
            status = "草稿";
        }

        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setImages(images);
        announcement.setPublisherId(publisherId);
        announcement.setStatus(status);
        announcement.setCreateTime(new Date());

        if ("已发布".equals(status)) {
            announcement.setPublishTime(new Date());
        }

        int rows = announcementMapper.insert(announcement);
        if (rows > 0) {
            Map<String, Object> data = new HashMap<>();
            data.put("announcementId", announcement.getId());
            data.put("title", announcement.getTitle());

            result.put("success", true);
            result.put("message", "新增公告成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "新增公告失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 编辑公告（管理员端）
     */
    @PostMapping("/updateAnnouncement")
    public Map<String, Object> updateAnnouncement(
            @RequestParam Integer announcementId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String images,
            @RequestParam Integer publisherId,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();

        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) {
            result.put("success", false);
            result.put("message", "公告不存在");
            result.put("data", null);
            return result;
        }

        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setImages(images);
        announcement.setPublisherId(publisherId);

        if (status != null && !status.isEmpty()) {
            announcement.setStatus(status);
            if ("已发布".equals(status) && announcement.getPublishTime() == null) {
                announcement.setPublishTime(new Date());
            }
        }

        int rows = announcementMapper.update(announcement);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "编辑公告成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "编辑公告失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 删除公告（管理员端）
     */
    @PostMapping("/deleteAnnouncement")
    public Map<String, Object> deleteAnnouncement(@RequestParam Integer announcementId) {
        Map<String, Object> result = new HashMap<>();

        int rows = announcementMapper.delete(announcementId);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "删除公告成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除公告失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 获取公告详情（管理员端）
     */
    @PostMapping("/getAnnouncementDetail")
    public Map<String, Object> getAnnouncementDetail(@RequestParam Integer announcementId) {
        Map<String, Object> result = new HashMap<>();

        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Map<String, Object> data = new HashMap<>();
            data.put("id", announcement.getId());
            data.put("title", announcement.getTitle());
            data.put("content", announcement.getContent());
            data.put("images", announcement.getImages());
            data.put("publishTime", announcement.getPublishTime() != null ? sdf.format(announcement.getPublishTime()) : "");
            data.put("publisherId", announcement.getPublisherId());
            data.put("publisherName", announcement.getPublisherName());
            data.put("status", announcement.getStatus());
            data.put("createTime", announcement.getCreateTime() != null ? sdf.format(announcement.getCreateTime()) : "");

            result.put("success", true);
            result.put("message", "获取公告详情成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "公告不存在");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 发布公告（管理员端）
     */
    @PostMapping("/publishAnnouncement")
    public Map<String, Object> publishAnnouncement(@RequestParam Integer announcementId) {
        Map<String, Object> result = new HashMap<>();

        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) {
            result.put("success", false);
            result.put("message", "公告不存在");
            result.put("data", null);
            return result;
        }

        if ("已发布".equals(announcement.getStatus())) {
            result.put("success", false);
            result.put("message", "该公告已发布，无需重复发布");
            result.put("data", null);
            return result;
        }

        int rows = announcementMapper.updateStatus(announcementId, "已发布", new Date());
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "发布公告成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "发布公告失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 导出公告列表为Excel（管理员端）
     */
    @PostMapping("/exportAnnouncementList")
    public void exportAnnouncementList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String publishTimeBegin,
            @RequestParam(required = false) String publishTimeEnd,
            HttpServletResponse response) {
        try {
            List<Announcement> announcementList = announcementMapper.selectAll(title, publishTimeBegin, publishTimeEnd, 0, 10000);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("公告列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "公告标题", "公告内容", "发布时间", "发布人", "状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < announcementList.size(); i++) {
                Announcement announcement = announcementList.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(announcement.getId());
                row.createCell(1).setCellValue(announcement.getTitle());
                row.createCell(2).setCellValue(announcement.getContent() != null ? announcement.getContent() : "");
                row.createCell(3).setCellValue(announcement.getPublishTime() != null ? sdf.format(announcement.getPublishTime()) : "");
                row.createCell(4).setCellValue(announcement.getPublisherName() != null ? announcement.getPublisherName() : "");
                row.createCell(5).setCellValue(announcement.getStatus());
                row.createCell(6).setCellValue(announcement.getCreateTime() != null ? sdf.format(announcement.getCreateTime()) : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"announcement_list.xlsx\"");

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
     * 上传公告图片（管理员端）
     */
    @PostMapping("/uploadAnnouncementImage")
    public Map<String, Object> uploadAnnouncementImage(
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
            String imageUrl = FileUploadUtil.uploadAvatar(
                    fileBytes,
                    uploadPath,
                    urlPrefix);

            if (imageUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                result.put("data", null);
                return result;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("imageUrl", imageUrl);

            result.put("success", true);
            result.put("message", "图片上传成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "图片上传异常");
            result.put("data", null);
        }

        return result;
    }

}

