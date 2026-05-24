package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pms.common.Result;
import com.pms.entity.MessageFile;
import com.pms.service.MessageFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/project/message/file")
public class MessageFileController {

    @Autowired
    private MessageFileService messageFileService;

    @Value("${upload.path:C:/Users/MECHREVO/Desktop/项目管理系统/Backend/files}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file, @RequestParam Integer messageId) {
        try {
            String dirPath = uploadPath + "/messages";
            File dir = new File(dirPath);
            if (!dir.exists()) dir.mkdirs();

            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String savedName = UUID.randomUUID().toString().replace("-", "") + ext;
            Path filePath = Paths.get(dirPath, savedName);
            Files.write(filePath, file.getBytes());

            MessageFile messageFile = new MessageFile();
            messageFile.setMessageId(messageId);
            messageFile.setFileName(originalFilename);
            messageFile.setFileUrl("messages/" + savedName);
            messageFile.setFileSize(file.getSize());
            messageFile.setCreateTime(LocalDateTime.now());
            messageFileService.save(messageFile);

            return Result.success(messageFile);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/list/{messageId}")
    public Result<?> list(@PathVariable Integer messageId) {
        List<MessageFile> files = messageFileService.list(
                new LambdaQueryWrapper<MessageFile>()
                        .eq(MessageFile::getMessageId, messageId)
        );
        return Result.success(files);
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable Integer fileId) {
        MessageFile messageFile = messageFileService.getById(fileId);
        if (messageFile == null) {
            return ResponseEntity.notFound().build();
        }

        File file = new File(uploadPath, messageFile.getFileUrl());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        String encodedName;
        try {
            encodedName = URLEncoder.encode(messageFile.getFileName(), "UTF-8")
                    .replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            encodedName = messageFile.getFileName();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .body(resource);
    }
}