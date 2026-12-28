package com.mynote.controller;

import com.mynote.entity.Announcement;
import com.mynote.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端公告控制器
 */
@RestController
@RequestMapping("/api/student")
public class StudentAnnouncementController {

    @Autowired
    private AnnouncementMapper announcementMapper;

    /**
     * 获取公告列表（学生端，只查询已发布的公告）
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
        List<Announcement> announcementList = announcementMapper.selectPublished(title, publishTimeBegin, publishTimeEnd, offset, pageSize);
        int total = announcementMapper.countPublished(title, publishTimeBegin, publishTimeEnd);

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
     * 获取公告详情（学生端，只查询已发布的公告）
     */
    @PostMapping("/getAnnouncementDetail")
    public Map<String, Object> getAnnouncementDetail(@RequestParam Integer announcementId) {
        Map<String, Object> result = new HashMap<>();

        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement != null && "已发布".equals(announcement.getStatus())) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Map<String, Object> data = new HashMap<>();
            data.put("id", announcement.getId());
            data.put("title", announcement.getTitle());
            data.put("content", announcement.getContent());
            data.put("images", announcement.getImages() != null ? announcement.getImages() : "");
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
            result.put("message", "公告不存在或未发布");
            result.put("data", null);
        }

        return result;
    }
}

