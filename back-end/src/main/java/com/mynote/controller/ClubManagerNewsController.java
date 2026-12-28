package com.mynote.controller;

import com.mynote.entity.Club;
import com.mynote.entity.ClubNews;
import com.mynote.mapper.ClubMapper;
import com.mynote.mapper.ClubNewsMapper;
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
 * 板块资讯控制器（负责人端）
 */
@RestController
@RequestMapping("/api/clubManager")
public class ClubManagerNewsController {

    @Autowired
    private ClubNewsMapper clubNewsMapper;

    @Autowired
    private ClubMapper clubMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 检查用户是否有权限操作该资讯
     * 权限条件：用户是该资讯的发布人，或者是该资讯所属板块的社长
     */
    private boolean hasPermission(ClubNews clubNews, Integer userId) {
        // 如果是发布人，有权限
        if (clubNews.getPublisherId() != null && clubNews.getPublisherId().equals(userId)) {
            return true;
        }
        // 如果是该资讯所属板块的社长，也有权限
        if (clubNews.getClubId() != null) {
            Club club = clubMapper.selectById(clubNews.getClubId());
            if (club != null && club.getPresidentId() != null && club.getPresidentId().equals(userId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取资讯列表（负责人端）
     */
    @PostMapping("/getNewsList")
    public Map<String, Object> getNewsList(
            @RequestParam(required = false) Integer publisherId,
            @RequestParam(required = false) String title,
            @RequestParam Integer clubId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String publishTimeBegin,
            @RequestParam(required = false) String publishTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        int offset = (pageNumber - 1) * pageSize;
        List<ClubNews> newsList = clubNewsMapper.selectByClubId(clubId, title, status, publishTimeBegin, publishTimeEnd, offset, pageSize);
        int total = clubNewsMapper.countByClubId(clubId, title, status, publishTimeBegin, publishTimeEnd);

        Map<String, Object> data = new HashMap<>();
        data.put("newsList", newsList);
        data.put("total", total);
        data.put("pageNumber", pageNumber);
        data.put("pageSize", pageSize);

        result.put("success", true);
        result.put("message", "获取资讯列表成功");
        result.put("data", data);

        return result;
    }

    /**
     * 新增资讯（负责人端）
     */
    @PostMapping("/addNews")
    public Map<String, Object> addNews(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String coverImage,
            @RequestParam Integer publisherId,
            @RequestParam(required = false) Integer clubId,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();

        if (status == null || status.isEmpty()) {
            status = "草稿";
        }

        ClubNews clubNews = new ClubNews();
        clubNews.setTitle(title);
        clubNews.setContent(content);
        clubNews.setCoverImage(coverImage);
        clubNews.setPublisherId(publisherId);
        clubNews.setClubId(clubId);
        clubNews.setStatus(status);
        clubNews.setCreateTime(new Date());

        if ("已发布".equals(status)) {
            clubNews.setPublishTime(new Date());
        }

        int rows = clubNewsMapper.insert(clubNews);
        if (rows > 0) {
            Map<String, Object> data = new HashMap<>();
            data.put("newsId", clubNews.getId());
            data.put("title", clubNews.getTitle());

            result.put("success", true);
            result.put("message", "新增资讯成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "新增资讯失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 编辑资讯（负责人端）
     */
    @PostMapping("/updateNews")
    public Map<String, Object> updateNews(
            @RequestParam Integer newsId,
            @RequestParam Integer publisherId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String coverImage,
            @RequestParam(required = false) Integer clubId,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();

        ClubNews clubNews = clubNewsMapper.selectById(newsId);
        if (clubNews == null) {
            result.put("success", false);
            result.put("message", "资讯不存在");
            result.put("data", null);
            return result;
        }

        if (!hasPermission(clubNews, publisherId)) {
            result.put("success", false);
            result.put("message", "无权编辑该资讯");
            result.put("data", null);
            return result;
        }

        clubNews.setTitle(title);
        clubNews.setContent(content);
        clubNews.setCoverImage(coverImage);
        clubNews.setPublisherId(publisherId);
        clubNews.setClubId(clubId);

        if (status != null && !status.isEmpty()) {
            clubNews.setStatus(status);
            if ("已发布".equals(status) && clubNews.getPublishTime() == null) {
                clubNews.setPublishTime(new Date());
            }
        }

        int rows = clubNewsMapper.update(clubNews);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "编辑资讯成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "编辑资讯失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 删除资讯（负责人端）
     */
    @PostMapping("/deleteNews")
    public Map<String, Object> deleteNews(
            @RequestParam Integer newsId,
            @RequestParam Integer publisherId) {
        Map<String, Object> result = new HashMap<>();

        ClubNews clubNews = clubNewsMapper.selectById(newsId);
        if (clubNews == null) {
            result.put("success", false);
            result.put("message", "资讯不存在");
            result.put("data", null);
            return result;
        }

        if (!hasPermission(clubNews, publisherId)) {
            result.put("success", false);
            result.put("message", "无权删除该资讯");
            result.put("data", null);
            return result;
        }

        int rows = clubNewsMapper.delete(newsId);
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "删除资讯成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "删除资讯失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 获取资讯详情（负责人端）
     */
    @PostMapping("/getNewsDetail")
    public Map<String, Object> getNewsDetail(
            @RequestParam Integer newsId,
            @RequestParam Integer publisherId) {
        Map<String, Object> result = new HashMap<>();

        ClubNews clubNews = clubNewsMapper.selectById(newsId);
        if (clubNews == null) {
            result.put("success", false);
            result.put("message", "资讯不存在");
            result.put("data", null);
            return result;
        }

        if (!hasPermission(clubNews, publisherId)) {
            result.put("success", false);
            result.put("message", "无权查看该资讯");
            result.put("data", null);
            return result;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Map<String, Object> data = new HashMap<>();
        data.put("id", clubNews.getId());
        data.put("clubId", clubNews.getClubId());
        data.put("clubName", clubNews.getClubName());
        data.put("title", clubNews.getTitle());
        data.put("content", clubNews.getContent());
        data.put("coverImage", clubNews.getCoverImage());
        data.put("publishTime", clubNews.getPublishTime() != null ? sdf.format(clubNews.getPublishTime()) : "");
        data.put("publisherId", clubNews.getPublisherId());
        data.put("publisherName", clubNews.getPublisherName());
        data.put("status", clubNews.getStatus());
        data.put("createTime", clubNews.getCreateTime() != null ? sdf.format(clubNews.getCreateTime()) : "");

        result.put("success", true);
        result.put("message", "获取资讯详情成功");
        result.put("data", data);

        return result;
    }

    /**
     * 上传封面图片（负责人端）
     */
    @PostMapping("/uploadNewsCoverImage")
    public Map<String, Object> uploadNewsCoverImage(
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
            String coverImageUrl = FileUploadUtil.uploadAvatar(
                    fileBytes,
                    uploadPath,
                    urlPrefix);

            if (coverImageUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                result.put("data", null);
                return result;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("coverImageUrl", coverImageUrl);

            result.put("success", true);
            result.put("message", "封面图片上传成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "封面图片上传异常");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 发布资讯（负责人端）
     */
    @PostMapping("/publishNews")
    public Map<String, Object> publishNews(
            @RequestParam Integer newsId,
            @RequestParam Integer publisherId) {
        Map<String, Object> result = new HashMap<>();

        ClubNews clubNews = clubNewsMapper.selectById(newsId);
        if (clubNews == null) {
            result.put("success", false);
            result.put("message", "资讯不存在");
            result.put("data", null);
            return result;
        }

        if (!hasPermission(clubNews, publisherId)) {
            result.put("success", false);
            result.put("message", "无权发布该资讯");
            result.put("data", null);
            return result;
        }

        if ("已发布".equals(clubNews.getStatus())) {
            result.put("success", false);
            result.put("message", "该资讯已发布，无需重复发布");
            result.put("data", null);
            return result;
        }

        int rows = clubNewsMapper.updateStatus(newsId, "已发布", new Date());
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "发布资讯成功");
            result.put("data", null);
        } else {
            result.put("success", false);
            result.put("message", "发布资讯失败");
            result.put("data", null);
        }

        return result;
    }

    /**
     * 导出资讯列表为Excel（负责人端）
     */
    @PostMapping("/exportNewsList")
    public void exportNewsList(
            @RequestParam(required = false) Integer publisherId,
            @RequestParam(required = false) String title,
            @RequestParam Integer clubId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String publishTimeBegin,
            @RequestParam(required = false) String publishTimeEnd,
            HttpServletResponse response) {
        try {
            List<ClubNews> newsList = clubNewsMapper.selectByClubId(clubId, title, status, publishTimeBegin, publishTimeEnd, 0, 10000);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("资讯列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "资讯标题", "资讯内容", "封面图片", "发布时间", "发布人", "状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < newsList.size(); i++) {
                ClubNews news = newsList.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(news.getId());
                row.createCell(1).setCellValue(news.getTitle());
                row.createCell(2).setCellValue(news.getContent() != null ? news.getContent() : "");
                row.createCell(3).setCellValue(news.getCoverImage() != null ? news.getCoverImage() : "");
                row.createCell(4).setCellValue(news.getPublishTime() != null ? sdf.format(news.getPublishTime()) : "");
                row.createCell(5).setCellValue(news.getPublisherName() != null ? news.getPublisherName() : "");
                row.createCell(6).setCellValue(news.getStatus());
                row.createCell(7).setCellValue(news.getCreateTime() != null ? sdf.format(news.getCreateTime()) : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"news_list.xlsx\"");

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

