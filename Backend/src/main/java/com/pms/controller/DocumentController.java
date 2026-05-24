package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Document;
import com.pms.entity.DocumentCategory;
import com.pms.entity.SysUser;
import com.pms.service.DocumentService;
import com.pms.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/api/document")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private SysUserService sysUserService;

    @Value("${upload.path:C:/Users/MECHREVO/Desktop/项目管理系统/Backend/files}")
    private String uploadPath;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) Long categoryId) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(categoryId != null, Document::getCategoryId, categoryId);
        wrapper.orderByDesc(Document::getCreateTime);
        java.util.List<Document> docs = documentService.list(wrapper);
        fillUploaderName(docs);
        return Result.success(docs);
    }

    @GetMapping("/page")
    public Result<PageResult<Document>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Long categoryId,
                      @RequestParam(required = false) String title,
                      @RequestParam(required = false) String startDate,
                      @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Document::getCategoryId, categoryId.intValue());
        }
        if (title != null && !title.isEmpty()) {
            wrapper.like(Document::getName, title);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Document::getCreateTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Document::getCreateTime, endDate + " 23:59:59");
        }
        wrapper.orderByDesc(Document::getCreateTime);
        
        IPage<Document> pageInfo = documentService.page(new Page<>(page, size), wrapper);
        java.util.List<Document> records = pageInfo.getRecords();
        fillUploaderName(records);
        return Result.success(new PageResult<Document>(pageInfo.getTotal(), records));
    }

    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file,
                           @RequestParam(value = "categoryId", required = false) Long categoryId) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        
        try {
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String newFilename = UUID.randomUUID().toString() + extension;
            String relativePath = "/files/" + newFilename;
            
            Path targetPath = Paths.get(uploadPath, newFilename);
            Files.copy(file.getInputStream(), targetPath);
            
            Document document = new Document();
            document.setCategoryId(categoryId != null ? categoryId.intValue() : null);
            document.setName(originalFilename);
            document.setFileUrl(relativePath);
            document.setFileSize(file.getSize());
            document.setFileType(extension.replace(".", "").toLowerCase());
            document.setVisibleRange("all");
            document.setUploadBy(getCurrentUserId());
            document.setCreateTime(LocalDateTime.now());
            document.setUpdateTime(LocalDateTime.now());
            
            documentService.save(document);
            
            return Result.success(document);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<?> add(@RequestBody Document document) {
        document.setUploadBy(getCurrentUserId());
        documentService.save(document);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Document document) {
        Document existing = documentService.getById(document.getId());
        if (existing == null) {
            return Result.error("文档不存在");
        }
        if (document.getName() != null) {
            existing.setName(document.getName());
        }
        if (document.getFileType() != null) {
            existing.setFileType(document.getFileType());
        }
        if (document.getVisibleRange() != null) {
            existing.setVisibleRange(document.getVisibleRange());
        }
        if (document.getUploadBy() != null) {
            existing.setUploadBy(document.getUploadBy());
        }
        documentService.updateById(existing);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Document document = documentService.getById(id);
        if (document == null) {
            return Result.error("文档不存在");
        }
        
        if (!canDelete(document)) {
            return Result.error("无权限删除该文档，只有上传者或管理员可以删除");
        }
        
        try {
            Path filePath = Paths.get(uploadPath, document.getFileUrl().replace("/files/", ""));
            Files.deleteIfExists(filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        documentService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(documentService.getById(id));
    }

    @GetMapping("/check-name")
    public Result<?> checkName(@RequestParam String name, @RequestParam(required = false) Long categoryId, @RequestParam(required = false) Long excludeId) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Document::getName, name);
        if (categoryId != null) {
            wrapper.eq(Document::getCategoryId, categoryId.intValue());
        }
        if (excludeId != null) {
            wrapper.ne(Document::getId, excludeId);
        }
        long count = documentService.count(wrapper);
        return Result.success(count > 0);
    }

    private String getRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            if (authorities != null && !authorities.isEmpty()) {
                for (GrantedAuthority authority : authorities) {
                    String role = authority.getAuthority();
                    if (role.startsWith("ROLE_")) {
                        return role.substring(5);
                    }
                    return role;
                }
            }
        }
        return "staff";
    }

    private void applyVisibleRangeFilter(LambdaQueryWrapper<Document> wrapper) {
        String role = getRole();
        if ("admin".equals(role)) {
            return;
        }

        wrapper.and(w -> {
            w.eq(Document::getVisibleRange, "all")
             .or().isNull(Document::getVisibleRange);
            switch (role) {
                case "departmentmanager":
                    w.or().eq(Document::getVisibleRange, "staff")
                     .or().eq(Document::getVisibleRange, "projectmanager")
                     .or().eq(Document::getVisibleRange, "departmentmanager");
                    break;
                case "projectmanager":
                    w.or().eq(Document::getVisibleRange, "staff")
                     .or().eq(Document::getVisibleRange, "projectmanager");
                    break;
                case "staff":
                    w.or().eq(Document::getVisibleRange, "staff");
                    break;
            }
        });
    }

    private boolean canDelete(Document document) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        if (authorities != null) {
            for (GrantedAuthority authority : authorities) {
                if ("ROLE_admin".equals(authority.getAuthority())) {
                    return true;
                }
            }
        }
        
        Integer currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(document.getUploadBy());
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object credentials = authentication.getCredentials();
            if (credentials instanceof Integer) {
                return (Integer) credentials;
            }
        }
        return null;
    }

    private void fillUploaderName(java.util.List<Document> docs) {
        if (docs == null || docs.isEmpty()) {
            return;
        }
        for (Document doc : docs) {
            if (doc.getUploadBy() != null) {
                SysUser user = sysUserService.getById(doc.getUploadBy());
                if (user != null) {
                    doc.setUploader(user.getName());
                }
            }
        }
    }
}
