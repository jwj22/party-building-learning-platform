package com.mynote.controller;

import com.mynote.entity.ClubNews;
import com.mynote.mapper.ClubNewsMapper;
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
 * 学生端板块资讯控制器
 */
@RestController
@RequestMapping("/api/student")
public class StudentNewsController {

    @Autowired
    private ClubNewsMapper clubNewsMapper;

    /**
     * 获取资讯列表（学生端，只查询已发布的资讯）
     */
    @PostMapping("/getNewsList")
    public Map<String, Object> getNewsList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer clubId,
            @RequestParam(required = false) String publishTimeBegin,
            @RequestParam(required = false) String publishTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();

        int offset = (pageNumber - 1) * pageSize;
        List<ClubNews> newsList = clubNewsMapper.selectPublished(title, clubId, publishTimeBegin, publishTimeEnd, offset, pageSize);
        int total = clubNewsMapper.countPublished(title, clubId, publishTimeBegin, publishTimeEnd);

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
     * 获取资讯详情（学生端，只查询已发布的资讯）
     */
    @PostMapping("/getNewsDetail")
    public Map<String, Object> getNewsDetail(@RequestParam Integer newsId) {
        Map<String, Object> result = new HashMap<>();

        ClubNews clubNews = clubNewsMapper.selectById(newsId);
        if (clubNews != null && "已发布".equals(clubNews.getStatus())) {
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
        } else {
            result.put("success", false);
            result.put("message", "资讯不存在或未发布");
            result.put("data", null);
        }

        return result;
    }
}

