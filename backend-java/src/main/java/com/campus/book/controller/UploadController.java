package com.campus.book.controller;

import com.campus.book.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.path}")
    private String uploadPath;

    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    @PostMapping("/image")
    public Result upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return Result.error("未选择文件");

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            return Result.error("文件名不正确");
        }
        String ext = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED.contains(ext)) {
            return Result.error("仅支持 png/jpg/jpeg/gif/webp 格式图片");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();

        try {
            file.transferTo(new File(dir.getAbsolutePath() + File.separator + filename));
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }

        String url = "/uploads/" + filename;
        return Result.ok("上传成功", Map.of("url", url, "filename", filename));
    }
}
