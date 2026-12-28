package com.mynote.controller;

import com.mynote.entity.ForumPost;
import com.mynote.mapper.ClubMapper;
import com.mynote.mapper.ForumPostMapper;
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
 * 论坛控制器（负责人端）
 */
@RestController
@RequestMapping("/api/clubManager")
public class ClubManagerForumController {

    @Autowired
    private ForumPostMapper forumPostMapper;

    @Autowired
    private ClubMapper clubMapper;

    /**
     * 获取论坛帖子列表（负责人端，查询该负责人管理的所有板块的帖子）
     */
    @PostMapping("/getForumPostList")
    public Map<String, Object> getForumPostList(
            @RequestParam Integer presidentId,
            @RequestParam(required = false) Integer clubId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String createTimeBegin,
            @RequestParam(required = false) String createTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ForumPost> posts = forumPostMapper.selectByPresidentId(presidentId, clubId, title, studentName, createTimeBegin, createTimeEnd, offset, pageSize);
            long total = forumPostMapper.countByPresidentId(presidentId, clubId, title, studentName, createTimeBegin, createTimeEnd);
            
            result.put("success", true);
            result.put("message", "获取帖子列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("posts", posts);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取帖子列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取帖子详情（负责人端）
     */
    @PostMapping("/getForumPostDetail")
    public Map<String, Object> getForumPostDetail(
            @RequestParam Integer postId,
            @RequestParam Integer presidentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 验证该帖子是否属于该负责人管理的板块
            List<com.mynote.entity.Club> clubs = clubMapper.getClubList(null, null, presidentId, null, 0, 1000);
            boolean isManaged = false;
            for (com.mynote.entity.Club club : clubs) {
                if (club.getId().equals(post.getClubId())) {
                    isManaged = true;
                    break;
                }
            }
            if (!isManaged) {
                result.put("success", false);
                result.put("message", "您无权访问该帖子");
                return result;
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Map<String, Object> data = new HashMap<>();
            data.put("id", post.getId());
            data.put("clubId", post.getClubId());
            data.put("clubName", post.getClubName());
            data.put("studentId", post.getStudentId());
            data.put("studentName", post.getStudentName());
            data.put("title", post.getTitle());
            data.put("content", post.getContent());
            data.put("viewCount", post.getViewCount());
            data.put("replyCount", post.getReplyCount());
            data.put("likeCount", post.getLikeCount());
            data.put("isTop", post.getIsTop());
            data.put("isEssence", post.getIsEssence());
            data.put("createTime", post.getCreateTime() != null ? sdf.format(post.getCreateTime()) : "");
            data.put("images", post.getImages());
            data.put("video", post.getVideo());
            
            result.put("success", true);
            result.put("message", "获取帖子详情成功");
            result.put("data", data);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取帖子详情失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 删除帖子（负责人端）
     */
    @PostMapping("/deleteForumPost")
    public Map<String, Object> deleteForumPost(
            @RequestParam Integer postId,
            @RequestParam Integer presidentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 验证该帖子是否属于该负责人管理的板块
            List<com.mynote.entity.Club> clubs = clubMapper.getClubList(null, null, presidentId, null, 0, 1000);
            boolean isManaged = false;
            for (com.mynote.entity.Club club : clubs) {
                if (club.getId().equals(post.getClubId())) {
                    isManaged = true;
                    break;
                }
            }
            if (!isManaged) {
                result.put("success", false);
                result.put("message", "您无权删除该帖子");
                return result;
            }
            
            int rows = forumPostMapper.delete(postId);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "删除帖子成功");
            } else {
                result.put("success", false);
                result.put("message", "删除帖子失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除帖子异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 置顶/取消置顶帖子（负责人端）
     */
    @PostMapping("/toggleForumPostTop")
    public Map<String, Object> toggleForumPostTop(
            @RequestParam Integer postId,
            @RequestParam Integer presidentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 验证该帖子是否属于该负责人管理的板块
            List<com.mynote.entity.Club> clubs = clubMapper.getClubList(null, null, presidentId, null, 0, 1000);
            boolean isManaged = false;
            for (com.mynote.entity.Club club : clubs) {
                if (club.getId().equals(post.getClubId())) {
                    isManaged = true;
                    break;
                }
            }
            if (!isManaged) {
                result.put("success", false);
                result.put("message", "您无权操作该帖子");
                return result;
            }
            
            // 切换置顶状态
            String newIsTop = "是".equals(post.getIsTop()) ? "否" : "是";
            post.setIsTop(newIsTop);
            
            int rows = forumPostMapper.update(post);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "是".equals(newIsTop) ? "置顶成功" : "取消置顶成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("isTop", newIsTop);
                }});
            } else {
                result.put("success", false);
                result.put("message", "操作失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "操作异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 设置/取消精华帖子（负责人端）
     */
    @PostMapping("/toggleForumPostEssence")
    public Map<String, Object> toggleForumPostEssence(
            @RequestParam Integer postId,
            @RequestParam Integer presidentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 验证该帖子是否属于该负责人管理的板块
            List<com.mynote.entity.Club> clubs = clubMapper.getClubList(null, null, presidentId, null, 0, 1000);
            boolean isManaged = false;
            for (com.mynote.entity.Club club : clubs) {
                if (club.getId().equals(post.getClubId())) {
                    isManaged = true;
                    break;
                }
            }
            if (!isManaged) {
                result.put("success", false);
                result.put("message", "您无权操作该帖子");
                return result;
            }
            
            // 切换精华状态
            String newIsEssence = "是".equals(post.getIsEssence()) ? "否" : "是";
            post.setIsEssence(newIsEssence);
            
            int rows = forumPostMapper.update(post);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "是".equals(newIsEssence) ? "设置精华成功" : "取消精华成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("isEssence", newIsEssence);
                }});
            } else {
                result.put("success", false);
                result.put("message", "操作失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "操作异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}

