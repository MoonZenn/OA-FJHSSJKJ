package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Task;
import com.pms.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Task>> list(@RequestParam(required = false) Integer projectId,
                      @RequestParam(required = false) Integer assigneeId) {
        List<Task> list = taskService.list(
                new LambdaQueryWrapper<Task>()
                        .eq(projectId != null, Task::getProjectId, projectId)
                        .eq(assigneeId != null, Task::getHandlerId, assigneeId)
                        .orderByDesc(Task::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Task>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Integer projectId,
                      @RequestParam(required = false) Integer assigneeId,
                      @RequestParam(required = false) String status) {
        IPage<Task> pageInfo = taskService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Task>()
                        .eq(projectId != null, Task::getProjectId, projectId)
                        .eq(assigneeId != null, Task::getHandlerId, assigneeId)
                        .eq(status != null, Task::getStatus, status));

        return Result.success(new PageResult<Task>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody Task task) {
        taskService.save(task);
        return Result.success();
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result update(@RequestBody Task task) {
        taskService.updateById(task);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result delete(@PathVariable Integer id) {
        taskService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(taskService.getById(id));
    }
}
