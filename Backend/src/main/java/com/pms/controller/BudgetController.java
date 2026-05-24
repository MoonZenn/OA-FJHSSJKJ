package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Budget;
import com.pms.entity.Project;
import com.pms.entity.SysUser;
import com.pms.service.BudgetService;
import com.pms.service.ProjectService;
import com.pms.service.SysUserService;
import com.pms.vo.BudgetVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<BudgetVO>> list(@RequestParam(required = false) Integer projectId) {
        List<Budget> list = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(projectId != null, Budget::getProjectId, projectId)
                        .orderByDesc(Budget::getCreateTime)
        );

        List<Integer> projectIds = list.stream()
                .map(Budget::getProjectId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> projectMap = projectIds.isEmpty() ? new java.util.HashMap<>() :
                projectService.listByIds(projectIds).stream()
                        .collect(Collectors.toMap(Project::getId, Project::getName));

        List<Integer> userIds = list.stream()
                .map(Budget::getCreateBy)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> userMap = userIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        List<Integer> approverIds = list.stream()
                .map(Budget::getApproverId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> approverMap = approverIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(approverIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        List<BudgetVO> voList = list.stream().map(budget -> {
            BudgetVO vo = new BudgetVO();
            vo.setId(budget.getId());
            vo.setProjectId(budget.getProjectId());
            vo.setProject(projectMap.get(budget.getProjectId()));
            vo.setName(budget.getName());
            vo.setAmount(budget.getAmount());
            vo.setYear(budget.getYear());
            vo.setType(budget.getType());
            vo.setStatus(budget.getStatus() != null ? budget.getStatus() : "草稿");
            vo.setStatusClass(getStatusClass(budget.getStatus()));
            vo.setCreator(userMap.get(budget.getCreateBy()));
            vo.setSubmitTime(budget.getSubmitTime() != null ? budget.getSubmitTime().toString() : "");
            vo.setApproveTime(budget.getApproveTime() != null ? budget.getApproveTime().toString() : "");
            vo.setApproverId(budget.getApproverId());
            vo.setApprover(approverMap.get(budget.getApproverId()));
            vo.setRemark(budget.getRemark());
            vo.setCreateTime(budget.getCreateTime() != null ? budget.getCreateTime().toString() : "");
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    private String getStatusClass(String status) {
        if ("已通过".equals(status)) return "success";
        if ("待审核".equals(status)) return "warning";
        return "default";
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<BudgetVO>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Integer projectId,
                      @RequestParam(required = false) String status,
                      @RequestParam(required = false) Integer createBy) {
        IPage<Budget> pageInfo = budgetService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Budget>()
                        .eq(projectId != null, Budget::getProjectId, projectId)
                        .eq(status != null && !status.isEmpty(), Budget::getStatus, status)
                        .eq(createBy != null, Budget::getCreateBy, createBy)
                        .orderByDesc(Budget::getCreateTime));

        List<Integer> projectIds = pageInfo.getRecords().stream()
                .map(Budget::getProjectId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> projectMap = projectIds.isEmpty() ? new java.util.HashMap<>() :
                projectService.listByIds(projectIds).stream()
                        .collect(Collectors.toMap(Project::getId, Project::getName));

        List<Integer> userIds = pageInfo.getRecords().stream()
                .map(Budget::getCreateBy)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> userMap = userIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        List<Integer> approverIds = pageInfo.getRecords().stream()
                .map(Budget::getApproverId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> approverMap = approverIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(approverIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        List<BudgetVO> voList = pageInfo.getRecords().stream().map(budget -> {
            BudgetVO vo = new BudgetVO();
            vo.setId(budget.getId());
            vo.setProjectId(budget.getProjectId());
            vo.setProject(projectMap.get(budget.getProjectId()));
            vo.setName(budget.getName());
            vo.setAmount(budget.getAmount());
            vo.setYear(budget.getYear());
            vo.setType(budget.getType());
            vo.setStatus(budget.getStatus() != null ? budget.getStatus() : "草稿");
            vo.setStatusClass(getStatusClass(budget.getStatus()));
            vo.setCreator(userMap.get(budget.getCreateBy()));
            vo.setSubmitTime(budget.getSubmitTime() != null ? budget.getSubmitTime().toString() : "");
            vo.setApproveTime(budget.getApproveTime() != null ? budget.getApproveTime().toString() : "");
            vo.setApproverId(budget.getApproverId());
            vo.setApprover(approverMap.get(budget.getApproverId()));
            vo.setRemark(budget.getRemark());
            vo.setCreateTime(budget.getCreateTime() != null ? budget.getCreateTime().toString() : "");
            return vo;
        }).collect(Collectors.toList());

        return Result.success(new PageResult<BudgetVO>(pageInfo.getTotal(), voList));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result add(@RequestBody Budget budget) {
        if (budget.getProjectId() == null) {
            return Result.error("请选择项目");
        }
        
        Project project = projectService.getById(budget.getProjectId());
        if (project == null) {
            return Result.error("项目不存在");
        }
        
        java.math.BigDecimal contractAmount = project.getContractAmount();
        if (contractAmount == null || contractAmount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return Result.error("项目合同金额未设置，请先设置合同金额");
        }
        
        java.math.BigDecimal existingTotal = getProjectBudgetTotal(budget.getProjectId(), null);
        java.math.BigDecimal newTotal = existingTotal.add(budget.getAmount());
        
        if (newTotal.compareTo(contractAmount) > 0) {
            return Result.error("预算总额(" + newTotal + ")将超过合同金额(" + contractAmount + ")，请调整预算金额");
        }
        
        budgetService.save(budget);
        return Result.success();
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result update(@RequestBody Budget budget) {
        if (budget.getId() == null) {
            return Result.error("预算ID不能为空");
        }
        
        Budget existing = budgetService.getById(budget.getId());
        if (existing == null) {
            return Result.error("预算记录不存在");
        }
        
        if (budget.getProjectId() == null) {
            return Result.error("请选择项目");
        }
        
        Project project = projectService.getById(budget.getProjectId());
        if (project == null) {
            return Result.error("项目不存在");
        }
        
        java.math.BigDecimal contractAmount = project.getContractAmount();
        if (contractAmount == null || contractAmount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return Result.error("项目合同金额未设置，请先设置合同金额");
        }
        
        java.math.BigDecimal existingTotal = getProjectBudgetTotal(budget.getProjectId(), budget.getId());
        java.math.BigDecimal newTotal = existingTotal.add(budget.getAmount());
        
        if (newTotal.compareTo(contractAmount) > 0) {
            return Result.error("预算总额(" + newTotal + ")将超过合同金额(" + contractAmount + ")，请调整预算金额");
        }
        
        budgetService.updateById(budget);
        return Result.success();
    }

    private java.math.BigDecimal getProjectBudgetTotal(Integer projectId, Integer excludeId) {
        List<Budget> list = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(Budget::getProjectId, projectId)
                        .ne(excludeId != null, Budget::getId, excludeId)
        );
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (Budget b : list) {
            if (b.getAmount() != null) {
                total = total.add(b.getAmount());
            }
        }
        return total;
    }

    @DeleteMapping("/{id}")
    @RequiresRoles("admin")
    public Result delete(@PathVariable Integer id) {
        budgetService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(budgetService.getById(id));
    }

    @GetMapping("/stat")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result statistics(@RequestParam(required = false) Integer projectId) {
        List<Budget> list = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(projectId != null, Budget::getProjectId, projectId)
        );

        java.math.BigDecimal totalBudget = java.math.BigDecimal.ZERO;
        for (Budget budget : list) {
            totalBudget = totalBudget.add(budget.getAmount());
        }

        java.util.Map<String, Object> stat = new java.util.HashMap<>();
        stat.put("totalBudget", totalBudget);
        stat.put("totalCount", list.size());

        return Result.success(stat);
    }

    @GetMapping("/check")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result checkBudget(@RequestParam Integer projectId,
                              @RequestParam java.math.BigDecimal amount,
                              @RequestParam(required = false) Integer excludeId) {
        Project project = projectService.getById(projectId);
        if (project == null) {
            return Result.error("项目不存在");
        }
        
        java.math.BigDecimal contractAmount = project.getContractAmount();
        if (contractAmount == null || contractAmount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("valid", false);
            result.put("message", "项目合同金额未设置");
            result.put("contractAmount", 0);
            result.put("existingBudget", 0);
            result.put("newTotal", 0);
            return Result.success(result);
        }
        
        java.math.BigDecimal existingTotal = getProjectBudgetTotal(projectId, excludeId);
        java.math.BigDecimal newTotal = existingTotal.add(amount);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("contractAmount", contractAmount);
        result.put("existingBudget", existingTotal);
        result.put("newTotal", newTotal);
        result.put("valid", newTotal.compareTo(contractAmount) <= 0);
        
        if (newTotal.compareTo(contractAmount) > 0) {
            result.put("message", "预算总额将超过合同金额");
        } else {
            result.put("message", "校验通过");
        }
        
        return Result.success(result);
    }

    @PostMapping("/{id}/submit")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result submit(@PathVariable Integer id) {
        Budget budget = budgetService.getById(id);
        if (budget != null) {
            budget.setStatus("待审核");
            budget.setSubmitTime(java.time.LocalDateTime.now());
            budgetService.updateById(budget);
        }
        return Result.success();
    }

    @PostMapping("/{id}/approve")
    @RequiresRoles("admin")
    public Result approve(@PathVariable Integer id) {
        Budget budget = budgetService.getById(id);
        if (budget != null) {
            budget.setStatus("已通过");
            budget.setApproveTime(java.time.LocalDateTime.now());
            budgetService.updateById(budget);
        }
        return Result.success();
    }
}
