package com.carfilm.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.carfilm.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.path:./uploads/}")
    private String uploadPath;

    @Value("${upload.access-url:http://localhost:8080/static/}")
    private String accessUrl;

    @PostMapping
    public Result<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.paramError("文件不能为空");
        }

        try {
            // 生成文件名
            String originalName = file.getOriginalFilename();
            String ext = FileUtil.extName(originalName != null ? originalName : "jpg");
            String newName = IdUtil.fastSimpleUUID() + "." + ext;

            // 按日期分目录存储
            String dateDir = cn.hutool.core.date.DateUtil.format(
                    cn.hutool.core.date.DateUtil.date(), "yyyyMMdd");
            File dir = new File(uploadPath + dateDir);
            if (!dir.exists()) dir.mkdirs();

            // 保存文件
            File dest = new File(dir, newName);
            file.transferTo(dest);

            // 返回访问URL
            String url = accessUrl + dateDir + "/" + newName;
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            return Result.ok(result);
        } catch (Exception e) {
            return Result.serverError("上传失败: " + e.getMessage());
        }
    }
}
