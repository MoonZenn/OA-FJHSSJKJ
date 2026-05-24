package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Notice;
import com.pms.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public Result<List<Notice>> list() {
        List<Notice> list = noticeService.list(
                new LambdaQueryWrapper<Notice>()
                        .orderByDesc(Notice::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<Notice>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) String title) {
        IPage<Notice> pageInfo = noticeService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Notice>()
                        .like(title != null, Notice::getTitle, title));

        return Result.success(new PageResult<Notice>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    public Result add(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody Notice notice) {
        noticeService.updateById(notice);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }
}
