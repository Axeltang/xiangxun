package com.xiangxun.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 上传控制器
 * 处理图片上传等文件上传请求
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@RestController
@RequestMapping("/upload")
public class UploadController {

    /**
     * 图片上传路径
     * 注意：在实际生产环境中，应该使用配置文件来配置上传路径
     */
    private static final String UPLOAD_PATH = "D:/xiangxun/uploads/";

    /**
     * 图片访问URL前缀
     */
    private static final String IMAGE_URL_PREFIX = "http://localhost:8090/api/uploads/";

    /**
     * 上传图片
     *
     * @param file 上传的图片文件
     * @return 图片URL
     */
    @PostMapping("/image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "上传文件不能为空");
            return ResponseEntity.ok(response);
        }

        try {
            // 确保上传目录存在
            File uploadDir = new File(UPLOAD_PATH);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一的文件名，避免文件名冲突
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            // 保存文件到本地磁盘
            File dest = new File(UPLOAD_PATH + uniqueFilename);
            file.transferTo(dest);

            // 构建图片访问URL
            String imageUrl = IMAGE_URL_PREFIX + uniqueFilename;

            // 返回成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("message", "上传成功");
            response.put("data", imageUrl);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "图片上传失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "图片上传失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}
