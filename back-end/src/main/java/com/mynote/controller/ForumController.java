package com.mynote.controller;

import com.mynote.entity.Club;
import com.mynote.entity.ForumPost;
import com.mynote.entity.ForumReply;
import com.mynote.mapper.ClubMapper;
import com.mynote.mapper.ClubMemberMapper;
import com.mynote.mapper.ForumPostMapper;
import com.mynote.mapper.ForumReplyMapper;
import com.mynote.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 论坛控制器（学生端）
 */
@RestController
@RequestMapping("/api/student")
public class ForumController {

    @Autowired
    private ForumPostMapper forumPostMapper;

    @Autowired
    private ForumReplyMapper forumReplyMapper;

    @Autowired
    private ClubMemberMapper clubMemberMapper;

    @Autowired
    private ClubMapper clubMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 检查用户是否有权限访问该板块的论坛
     * @param clubId 板块ID
     * @param userId 用户ID
     * @return true表示有权限，false表示无权限
     */
    private boolean checkForumAccess(Integer clubId, Integer userId) {
        // 检查是否是板块成员
        int memberCount = clubMemberMapper.checkExists(clubId, userId);
        if (memberCount > 0) {
            return true;
        }
        // 如果不是成员，检查是否是负责人
        Club club = clubMapper.selectById(clubId);
        if (club != null && club.getPresidentId() != null && club.getPresidentId().equals(userId)) {
            return true;
        }
        return false;
    }

    /**
     * 获取论坛帖子列表
     */
    @PostMapping("/getForumPostList")
    public Map<String, Object> getForumPostList(
            @RequestParam Integer clubId,
            @RequestParam Integer studentId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String createTimeBegin,
            @RequestParam(required = false) String createTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查用户是否有权限访问该板块的论坛（成员或负责人）
            if (!checkForumAccess(clubId, studentId)) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法访问论坛");
                return result;
            }
            
            int offset = (pageNumber - 1) * pageSize;
            List<ForumPost> posts = forumPostMapper.selectByClubId(clubId, title, studentName, createTimeBegin, createTimeEnd, offset, pageSize);
            long total = forumPostMapper.countByClubId(clubId, title, studentName, createTimeBegin, createTimeEnd);
            
            // 检查每个帖子的点赞和收藏状态
            for (ForumPost post : posts) {
                int likeCount = forumPostMapper.checkLike(post.getId(), studentId);
                post.setIsLiked(likeCount > 0);
                int favoriteCount = forumPostMapper.checkFavorite(post.getId(), studentId);
                post.setIsFavorited(favoriteCount > 0);
            }
            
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
     * 获取帖子详情
     */
    @PostMapping("/getForumPostDetail")
    public Map<String, Object> getForumPostDetail(
            @RequestParam Integer postId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 检查用户是否有权限访问该板块的论坛（成员或负责人）
            if (!checkForumAccess(post.getClubId(), studentId)) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法访问论坛");
                return result;
            }
            
            // 增加浏览量
            forumPostMapper.updateViewCount(postId);
            post.setViewCount(post.getViewCount() + 1);
            
            // 检查点赞和收藏状态
            int likeCount = forumPostMapper.checkLike(postId, studentId);
            post.setIsLiked(likeCount > 0);
            int favoriteCount = forumPostMapper.checkFavorite(postId, studentId);
            post.setIsFavorited(favoriteCount > 0);
            
            // 获取回复列表
            List<ForumReply> replies = forumReplyMapper.selectByPostId(postId);
            
            // 格式化回复列表的时间
            List<Map<String, Object>> replyList = new java.util.ArrayList<>();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (ForumReply reply : replies) {
                Map<String, Object> replyMap = new HashMap<>();
                replyMap.put("id", reply.getId());
                replyMap.put("postId", reply.getPostId());
                replyMap.put("studentId", reply.getStudentId());
                replyMap.put("studentName", reply.getStudentName());
                replyMap.put("avatar", reply.getAvatar());
                replyMap.put("content", reply.getContent());
                replyMap.put("createTime", reply.getCreateTime() != null ? sdf.format(reply.getCreateTime()) : "");
                replyList.add(replyMap);
            }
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
            data.put("isLiked", post.getIsLiked());
            data.put("isFavorited", post.getIsFavorited());
            data.put("images", post.getImages());
            data.put("video", post.getVideo());
            data.put("replies", replyList);
            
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
     * 上传论坛图片
     */
    @PostMapping("/uploadForumImage")
    public Map<String, Object> uploadForumImage(
            @RequestParam MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        if (file == null || file.isEmpty()) {
            result.put("success", false);
            result.put("message", "请选择要上传的文件");
            return result;
        }
        
        if (file.getSize() > maxSize) {
            result.put("success", false);
            result.put("message", "文件大小不能超过" + (maxSize / 1024 / 1024) + "MB");
            return result;
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            result.put("success", false);
            result.put("message", "请上传图片文件");
            return result;
        }
        
        try {
            byte[] fileBytes = file.getBytes();
            String originalFilename = file.getOriginalFilename();
            String extension = "jpg";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            }
            String imageUrl = FileUploadUtil.uploadFile(fileBytes, uploadPath, urlPrefix, extension);
            
            if (imageUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                return result;
            }
            
            result.put("success", true);
            result.put("message", "图片上传成功");
            result.put("data", new HashMap<String, Object>() {{
                put("imageUrl", imageUrl);
            }});
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "图片上传异常: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 上传论坛视频
     */
    @PostMapping("/uploadForumVideo")
    public Map<String, Object> uploadForumVideo(
            @RequestParam MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        
        if (file == null || file.isEmpty()) {
            result.put("success", false);
            result.put("message", "请选择要上传的文件");
            return result;
        }
        
        // 视频大小限制：200MB
        long videoMaxSize = 200 * 1024 * 1024;
        if (file.getSize() > videoMaxSize) {
            result.put("success", false);
            result.put("message", "视频文件大小不能超过200MB");
            return result;
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            result.put("success", false);
            result.put("message", "请上传视频文件");
            return result;
        }
        
        try {
            byte[] fileBytes = file.getBytes();
            String originalFilename = file.getOriginalFilename();
            String extension = "mp4";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            }
            String videoUrl = FileUploadUtil.uploadFile(fileBytes, uploadPath, urlPrefix, extension);
            
            if (videoUrl == null) {
                result.put("success", false);
                result.put("message", "文件上传失败");
                return result;
            }
            
            result.put("success", true);
            result.put("message", "视频上传成功");
            result.put("data", new HashMap<String, Object>() {{
                put("videoUrl", videoUrl);
            }});
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "视频上传异常: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 发布帖子
     */
    @PostMapping("/publishForumPost")
    public Map<String, Object> publishForumPost(
            @RequestParam Integer clubId,
            @RequestParam Integer studentId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String images,
            @RequestParam(required = false) String video) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查用户是否有权限访问该板块的论坛（成员或负责人）
            if (!checkForumAccess(clubId, studentId)) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法发布帖子");
                return result;
            }
            
            ForumPost post = new ForumPost();
            post.setClubId(clubId);
            post.setStudentId(studentId);
            post.setTitle(title);
            post.setContent(content);
            post.setViewCount(0);
            post.setReplyCount(0);
            post.setLikeCount(0);
            post.setIsTop("否");
            post.setIsEssence("否");
            post.setCreateTime(new Date());
            post.setImages(images);
            post.setVideo(video);
            
            int rows = forumPostMapper.insert(post);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "发布帖子成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("postId", post.getId());
                }});
            } else {
                result.put("success", false);
                result.put("message", "发布帖子失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "发布帖子异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 回复帖子
     */
    @PostMapping("/replyForumPost")
    public Map<String, Object> replyForumPost(
            @RequestParam Integer postId,
            @RequestParam Integer studentId,
            @RequestParam String content) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查帖子是否存在
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 检查用户是否有权限访问该板块的论坛（成员或负责人）
            if (!checkForumAccess(post.getClubId(), studentId)) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法回复");
                return result;
            }
            
            ForumReply reply = new ForumReply();
            reply.setPostId(postId);
            reply.setStudentId(studentId);
            reply.setContent(content);
            reply.setCreateTime(new Date());
            
            int rows = forumReplyMapper.insert(reply);
            if (rows > 0) {
                // 更新帖子回复数
                forumPostMapper.updateReplyCount(postId);
                
                result.put("success", true);
                result.put("message", "回复成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("replyId", reply.getId());
                }});
            } else {
                result.put("success", false);
                result.put("message", "回复失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "回复异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 点赞/取消点赞帖子
     */
    @PostMapping("/toggleForumPostLike")
    public Map<String, Object> toggleForumPostLike(
            @RequestParam Integer postId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查帖子是否存在
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 检查用户是否有权限访问该板块的论坛（成员或负责人）
            if (!checkForumAccess(post.getClubId(), studentId)) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法点赞");
                return result;
            }
            
            int likeCount = forumPostMapper.checkLike(postId, studentId);
            if (likeCount > 0) {
                // 取消点赞
                forumPostMapper.deleteLike(postId, studentId);
                forumPostMapper.decreaseLikeCount(postId);
                result.put("success", true);
                result.put("message", "取消点赞成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("isLiked", false);
                }});
            } else {
                // 点赞
                forumPostMapper.insertLike(postId, studentId);
                forumPostMapper.updateLikeCount(postId);
                result.put("success", true);
                result.put("message", "点赞成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("isLiked", true);
                }});
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "点赞操作异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 收藏/取消收藏帖子
     */
    @PostMapping("/toggleForumPostFavorite")
    public Map<String, Object> toggleForumPostFavorite(
            @RequestParam Integer postId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查帖子是否存在
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            // 检查用户是否有权限访问该板块的论坛（成员或负责人）
            if (!checkForumAccess(post.getClubId(), studentId)) {
                result.put("success", false);
                result.put("message", "您尚未加入该板块，无法收藏");
                return result;
            }
            
            int favoriteCount = forumPostMapper.checkFavorite(postId, studentId);
            if (favoriteCount > 0) {
                // 取消收藏
                forumPostMapper.deleteFavorite(postId, studentId);
                result.put("success", true);
                result.put("message", "取消收藏成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("isFavorited", false);
                }});
            } else {
                // 收藏
                forumPostMapper.insertFavorite(postId, studentId);
                result.put("success", true);
                result.put("message", "收藏成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("isFavorited", true);
                }});
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "收藏操作异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取我的评论列表
     */
    @PostMapping("/getMyReplyList")
    public Map<String, Object> getMyReplyList(
            @RequestParam Integer studentId,
            @RequestParam(required = false) String postTitle,
            @RequestParam(required = false) String createTimeBegin,
            @RequestParam(required = false) String createTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ForumReply> replies = forumReplyMapper.selectByStudentId(studentId, postTitle, createTimeBegin, createTimeEnd, offset, pageSize);
            long total = forumReplyMapper.countByStudentId(studentId, postTitle, createTimeBegin, createTimeEnd);
            
            // 格式化时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<Map<String, Object>> replyList = new java.util.ArrayList<>();
            for (ForumReply reply : replies) {
                Map<String, Object> replyMap = new HashMap<>();
                replyMap.put("id", reply.getId());
                replyMap.put("postId", reply.getPostId());
                replyMap.put("studentId", reply.getStudentId());
                replyMap.put("studentName", reply.getStudentName());
                replyMap.put("content", reply.getContent());
                replyMap.put("createTime", reply.getCreateTime() != null ? sdf.format(reply.getCreateTime()) : "");
                replyMap.put("postTitle", reply.getPostTitle());
                replyMap.put("postImages", reply.getPostImages());
                replyMap.put("postVideo", reply.getPostVideo());
                replyList.add(replyMap);
            }
            
            result.put("success", true);
            result.put("message", "获取我的评论列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("replies", replyList);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取我的评论列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 删除我的评论
     */
    @PostMapping("/deleteMyReply")
    public Map<String, Object> deleteMyReply(
            @RequestParam Integer replyId,
            @RequestParam Integer studentId) {
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查评论是否存在
            ForumReply reply = forumReplyMapper.selectById(replyId);
            if (reply == null) {
                result.put("success", false);
                result.put("message", "评论不存在");
                return result;
            }
            
            // 检查是否是评论的发布者
            if (!reply.getStudentId().equals(studentId)) {
                result.put("success", false);
                result.put("message", "无权删除该评论");
                return result;
            }
            
            // 删除评论
            int rows = forumReplyMapper.delete(replyId);
            if (rows > 0) {
                // 更新帖子的回复数（减少1）
                ForumPost post = forumPostMapper.selectById(reply.getPostId());
                if (post != null && post.getReplyCount() > 0) {
                    forumPostMapper.decreaseReplyCount(reply.getPostId());
                }
                
                result.put("success", true);
                result.put("message", "删除评论成功");
            } else {
                result.put("success", false);
                result.put("message", "删除评论失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除评论异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}

