package com.mynote.controller;

import com.mynote.entity.ForumPost;
import com.mynote.entity.ForumReply;
import com.mynote.mapper.ForumPostMapper;
import com.mynote.mapper.ForumReplyMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.mynote.util.FileUploadUtil;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 论坛控制器（管理员端）
 */
@RestController
@RequestMapping("/api/admin")
public class AdminForumController {

    @Autowired
    private ForumPostMapper forumPostMapper;

    @Autowired
    private ForumReplyMapper forumReplyMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.url-prefix}")
    private String urlPrefix;

    @Value("${file.upload.max-size}")
    private long maxSize;

    /**
     * 获取论坛帖子列表（管理员端，查询所有帖子）
     */
    @PostMapping("/getForumPostList")
    public Map<String, Object> getForumPostList(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String clubName,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String createTimeBegin,
            @RequestParam(required = false) String createTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ForumPost> posts = forumPostMapper.selectAll(title, clubName, studentName, createTimeBegin, createTimeEnd, offset, pageSize);
            long total = forumPostMapper.countAll(title, clubName, studentName, createTimeBegin, createTimeEnd);
            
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
     * 获取帖子详情（管理员端）
     */
    @PostMapping("/getForumPostDetail")
    public Map<String, Object> getForumPostDetail(
            @RequestParam Integer postId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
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
     * 新增帖子（管理员端）
     */
    @PostMapping("/addForumPost")
    public Map<String, Object> addForumPost(
            @RequestParam Integer clubId,
            @RequestParam Integer studentId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String isTop,
            @RequestParam(required = false) String isEssence,
            @RequestParam(required = false) String images,
            @RequestParam(required = false) String video) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = new ForumPost();
            post.setClubId(clubId);
            post.setStudentId(studentId);
            post.setTitle(title);
            post.setContent(content);
            post.setViewCount(0);
            post.setReplyCount(0);
            post.setLikeCount(0);
            post.setIsTop(isTop != null ? isTop : "否");
            post.setIsEssence(isEssence != null ? isEssence : "否");
            post.setCreateTime(new Date());
            post.setImages(images);
            post.setVideo(video);
            
            int rows = forumPostMapper.insert(post);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "新增帖子成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("postId", post.getId());
                }});
            } else {
                result.put("success", false);
                result.put("message", "新增帖子失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增帖子异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 编辑帖子（管理员端）
     */
    @PostMapping("/updateForumPost")
    public Map<String, Object> updateForumPost(
            @RequestParam Integer postId,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String isTop,
            @RequestParam(required = false) String isEssence,
            @RequestParam(required = false) String images,
            @RequestParam(required = false) String video) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
                return result;
            }
            
            post.setTitle(title);
            post.setContent(content);
            post.setIsTop(isTop != null ? isTop : "否");
            post.setIsEssence(isEssence != null ? isEssence : "否");
            post.setImages(images);
            post.setVideo(video);
            
            int rows = forumPostMapper.update(post);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "编辑帖子成功");
            } else {
                result.put("success", false);
                result.put("message", "编辑帖子失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "编辑帖子异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 删除帖子（管理员端）
     */
    @PostMapping("/deleteForumPost")
    public Map<String, Object> deleteForumPost(
            @RequestParam Integer postId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumPost post = forumPostMapper.selectById(postId);
            if (post == null) {
                result.put("success", false);
                result.put("message", "帖子不存在");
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
     * 上传论坛图片（管理员端）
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
     * 上传论坛视频（管理员端）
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
     * 获取评论列表（管理员端）
     */
    @PostMapping("/getForumReplyList")
    public Map<String, Object> getForumReplyList(
            @RequestParam(required = false) String postTitle,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String createTimeBegin,
            @RequestParam(required = false) String createTimeEnd,
            @RequestParam(defaultValue = "1") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            int offset = (pageNumber - 1) * pageSize;
            List<ForumReply> replies = forumReplyMapper.selectAll(postTitle, studentName, createTimeBegin, createTimeEnd, offset, pageSize);
            long total = forumReplyMapper.countAll(postTitle, studentName, createTimeBegin, createTimeEnd);
            
            result.put("success", true);
            result.put("message", "获取评论列表成功");
            result.put("data", new HashMap<String, Object>() {{
                put("replies", replies);
                put("total", total);
                put("pageNumber", pageNumber);
                put("pageSize", pageSize);
            }});
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取评论列表失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 获取评论详情（管理员端）
     */
    @PostMapping("/getForumReplyDetail")
    public Map<String, Object> getForumReplyDetail(
            @RequestParam Integer replyId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumReply reply = forumReplyMapper.selectById(replyId);
            if (reply == null) {
                result.put("success", false);
                result.put("message", "评论不存在");
                return result;
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Map<String, Object> data = new HashMap<>();
            data.put("id", reply.getId());
            data.put("postId", reply.getPostId());
            data.put("postTitle", reply.getPostTitle());
            data.put("postImages", reply.getPostImages());
            data.put("postVideo", reply.getPostVideo());
            data.put("studentId", reply.getStudentId());
            data.put("studentName", reply.getStudentName());
            data.put("content", reply.getContent());
            data.put("createTime", reply.getCreateTime() != null ? sdf.format(reply.getCreateTime()) : "");
            
            result.put("success", true);
            result.put("message", "获取评论详情成功");
            result.put("data", data);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取评论详情失败: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 新增评论（管理员端）
     */
    @PostMapping("/addForumReply")
    public Map<String, Object> addForumReply(
            @RequestParam Integer postId,
            @RequestParam Integer studentId,
            @RequestParam String content) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumReply reply = new ForumReply();
            reply.setPostId(postId);
            reply.setStudentId(studentId);
            reply.setContent(content);
            reply.setCreateTime(new Date());
            
            int rows = forumReplyMapper.insert(reply);
            if (rows > 0) {
                // 更新帖子的回复数
                ForumPost post = forumPostMapper.selectById(postId);
                if (post != null) {
                    forumPostMapper.updateReplyCount(postId);
                }
                
                result.put("success", true);
                result.put("message", "新增评论成功");
                result.put("data", new HashMap<String, Object>() {{
                    put("replyId", reply.getId());
                }});
            } else {
                result.put("success", false);
                result.put("message", "新增评论失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增评论异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 编辑评论（管理员端）
     */
    @PostMapping("/updateForumReply")
    public Map<String, Object> updateForumReply(
            @RequestParam Integer replyId,
            @RequestParam String content) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumReply reply = forumReplyMapper.selectById(replyId);
            if (reply == null) {
                result.put("success", false);
                result.put("message", "评论不存在");
                return result;
            }
            
            reply.setContent(content);
            int rows = forumReplyMapper.update(reply);
            if (rows > 0) {
                result.put("success", true);
                result.put("message", "编辑评论成功");
            } else {
                result.put("success", false);
                result.put("message", "编辑评论失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "编辑评论异常: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 删除评论（管理员端）
     */
    @PostMapping("/deleteForumReply")
    public Map<String, Object> deleteForumReply(
            @RequestParam Integer replyId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ForumReply reply = forumReplyMapper.selectById(replyId);
            if (reply == null) {
                result.put("success", false);
                result.put("message", "评论不存在");
                return result;
            }
            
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

    /**
     * 导出评论列表为Excel（管理员端）
     */
    @PostMapping("/exportForumReplyList")
    public void exportForumReplyList(
            @RequestParam(required = false) String postTitle,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String createTimeBegin,
            @RequestParam(required = false) String createTimeEnd,
            HttpServletResponse response) {
        try {
            List<ForumReply> replies = forumReplyMapper.selectAll(postTitle, studentName, createTimeBegin, createTimeEnd, 0, 10000);
            
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("评论列表");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "帖子ID", "帖子标题", "学生ID", "学生姓名", "评论内容", "评论时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 填充数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < replies.size(); i++) {
                ForumReply reply = replies.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(reply.getId());
                row.createCell(1).setCellValue(reply.getPostId());
                row.createCell(2).setCellValue(reply.getPostTitle() != null ? reply.getPostTitle() : "");
                row.createCell(3).setCellValue(reply.getStudentId());
                row.createCell(4).setCellValue(reply.getStudentName() != null ? reply.getStudentName() : "");
                row.createCell(5).setCellValue(reply.getContent() != null ? reply.getContent() : "");
                row.createCell(6).setCellValue(reply.getCreateTime() != null ? sdf.format(reply.getCreateTime()) : "");
            }
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"forum_reply_list.xlsx\"");
            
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

