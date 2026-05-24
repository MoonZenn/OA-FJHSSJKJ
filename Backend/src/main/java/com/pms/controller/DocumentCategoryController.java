package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Document;
import com.pms.entity.DocumentCategory;
import com.pms.service.DocumentCategoryService;
import com.pms.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/document/category")
public class DocumentCategoryController {

    @Autowired
    private DocumentCategoryService documentCategoryService;

    @Autowired
    private DocumentService documentService;

    @Value("${upload.path:C:/Users/MECHREVO/Desktop/项目管理系统/Backend/files}")
    private String uploadPath;

    @GetMapping("/list")
    public Result<List<DocumentCategory>> list() {
        LambdaQueryWrapper<DocumentCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(DocumentCategory::getSort);
        applyVisibleRangeFilter(wrapper);
        List<DocumentCategory> list = documentCategoryService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<DocumentCategory>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) String name) {
        LambdaQueryWrapper<DocumentCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, DocumentCategory::getName, name);
        applyVisibleRangeFilter(wrapper);
        IPage<DocumentCategory> pageInfo = documentCategoryService.page(new Page<>(page, size), wrapper);

        return Result.success(new PageResult<DocumentCategory>(pageInfo.getTotal(), pageInfo.getRecords()));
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

    private void applyVisibleRangeFilter(LambdaQueryWrapper<DocumentCategory> wrapper) {
        String role = getRole();
        if ("admin".equals(role)) {
            return;
        }

        wrapper.and(w -> {
            w.eq(DocumentCategory::getVisibleRange, "all")
             .or().isNull(DocumentCategory::getVisibleRange);
            switch (role) {
                case "departmentmanager":
                    w.or().eq(DocumentCategory::getVisibleRange, "staff")
                     .or().eq(DocumentCategory::getVisibleRange, "projectmanager")
                     .or().eq(DocumentCategory::getVisibleRange, "departmentmanager");
                    break;
                case "projectmanager":
                    w.or().eq(DocumentCategory::getVisibleRange, "staff")
                     .or().eq(DocumentCategory::getVisibleRange, "projectmanager");
                    break;
                case "staff":
                    w.or().eq(DocumentCategory::getVisibleRange, "staff");
                    break;
            }
        });
    }

    @PostMapping
    public Result add(@RequestBody DocumentCategory category) {
        documentCategoryService.save(category);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody DocumentCategory category) {
        if (category.getVisibleRange() == null) {
            category.setVisibleRange("all");
        }
        documentCategoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        List<Document> docs = documentService.list(
                new LambdaQueryWrapper<Document>().eq(Document::getCategoryId, id.intValue()));
        
        for (Document doc : docs) {
            try {
                if (doc.getFileUrl() != null) {
                    Path filePath = Paths.get(uploadPath, doc.getFileUrl().replace("/files/", ""));
                    Files.deleteIfExists(filePath);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        List<Long> docIds = docs.stream().map(d -> d.getId().longValue()).collect(Collectors.toList());
        if (!docIds.isEmpty()) {
            documentService.removeByIds(docIds);
        }
        
        documentCategoryService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(documentCategoryService.getById(id));
    }
}
