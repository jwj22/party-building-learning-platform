package com.mynote.util;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传工具类
 */
public class FileUploadUtil {
    
    /**
     * 上传头像文件
     */
    public static String uploadAvatar(byte[] fileBytes, String uploadPath, String uploadUrl) {
        if (fileBytes == null || fileBytes.length == 0) {
            return null;
        }
        
        try {
            // 生成按日期分类的目录结构：yyyy/MM/dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
            String datePath = sdf.format(new Date());
            
            // 创建完整的上传目录
            String fullUploadPath = uploadPath + datePath + "/";
            File uploadDir = new File(fullUploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 生成唯一文件名：UUID + 扩展名
            String fileName = UUID.randomUUID().toString().replace("-", "") + ".jpg";
            String filePath = fullUploadPath + fileName;
            
            // 保存文件
            File file = new File(filePath);
            java.nio.file.Files.write(file.toPath(), fileBytes);
            
            // 返回文件URL
            return uploadUrl + datePath + "/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 上传文件（通用方法，支持图片和视频）
     */
    public static String uploadFile(byte[] fileBytes, String uploadPath, String uploadUrl, String fileExtension) {
        if (fileBytes == null || fileBytes.length == 0) {
            return null;
        }
        
        try {
            // 生成按日期分类的目录结构：yyyy/MM/dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
            String datePath = sdf.format(new Date());
            
            // 创建完整的上传目录
            String fullUploadPath = uploadPath + datePath + "/";
            File uploadDir = new File(fullUploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 生成唯一文件名：UUID + 扩展名
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + fileExtension;
            String filePath = fullUploadPath + fileName;
            
            // 保存文件
            File file = new File(filePath);
            java.nio.file.Files.write(file.toPath(), fileBytes);
            
            // 返回文件URL
            return uploadUrl + datePath + "/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 删除文件
     */
    public static boolean deleteFile(String fileUrl, String uploadPath, String uploadUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }
        
        try {
            // 从URL提取相对路径
            String relativePath = fileUrl.replace(uploadUrl, "");
            String filePath = uploadPath + relativePath;
            
            File file = new File(filePath);
            if (file.exists()) {
                return file.delete();
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

