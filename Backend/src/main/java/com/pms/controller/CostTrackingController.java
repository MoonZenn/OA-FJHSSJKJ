package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Budget;
import com.pms.entity.CostTracking;
import com.pms.entity.Project;
import com.pms.entity.SysUser;
import com.pms.service.BudgetService;
import com.pms.service.CostTrackingService;
import com.pms.service.ProjectService;
import com.pms.service.SysUserService;
import com.pms.vo.CostTrackingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cost")
public class CostTrackingController {

    @Autowired
    private CostTrackingService costTrackingService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<CostTrackingVO>> list(@RequestParam(required = false) Integer projectId) {
        List<CostTracking> list = costTrackingService.list(
                new LambdaQueryWrapper<CostTracking>()
                        .eq(projectId != null, CostTracking::getProjectId, projectId)
                        .orderByDesc(CostTracking::getMonth)
        );

        List<Integer> projectIds = list.stream()
                .map(CostTracking::getProjectId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> projectMap = projectService.listByIds(projectIds).stream()
                .collect(Collectors.toMap(Project::getId, Project::getName));

        List<CostTrackingVO> voList = list.stream().map(cost -> {
            CostTrackingVO vo = new CostTrackingVO();
            vo.setId(cost.getId());
            vo.setProjectId(cost.getProjectId());
            vo.setProjectName(projectMap.get(cost.getProjectId()));
            vo.setType(cost.getType());
            vo.setBudget(cost.getBudget());
            vo.setActual(cost.getActual());
            vo.setMonth(cost.getMonth() != null ? cost.getMonth().toString() : "");
            vo.setRemark(cost.getRemark());

            BigDecimal diff = cost.getBudget().subtract(cost.getActual());
            vo.setDiff(diff);
            if (cost.getBudget().compareTo(BigDecimal.ZERO) > 0) {
                int rate = cost.getActual().divide(cost.getBudget(), 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).intValue();
                vo.setRate(rate);
            } else {
                vo.setRate(0);
            }
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<CostTrackingVO>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Integer projectId,
                      @RequestParam(required = false) String projectName,
                      @RequestParam(required = false) String type,
                      @RequestParam(required = false) Integer createBy) {
        List<Project> allProjects = projectService.list();
        Map<Integer, String> projectMap = allProjects.stream()
                .collect(Collectors.toMap(Project::getId, Project::getName));
        
        List<Integer> filteredProjectIds = null;
        if (projectName != null && !projectName.isEmpty()) {
            filteredProjectIds = allProjects.stream()
                    .filter(p -> projectName.equals(p.getName()))
                    .map(Project::getId)
                    .collect(Collectors.toList());
            if (filteredProjectIds.isEmpty()) {
                return Result.success(new PageResult<CostTrackingVO>(0L, new java.util.ArrayList<>()));
            }
        }
        
        LambdaQueryWrapper<CostTracking> wrapper = new LambdaQueryWrapper<CostTracking>()
                .eq(projectId != null, CostTracking::getProjectId, projectId)
                .in(filteredProjectIds != null, CostTracking::getProjectId, filteredProjectIds)
                .eq(type != null && !type.isEmpty(), CostTracking::getType, type)
                .eq(createBy != null, CostTracking::getCreateBy, createBy)
                .orderByDesc(CostTracking::getMonth);
        
        IPage<CostTracking> pageInfo = costTrackingService.page(new Page<>(page, size), wrapper);

        List<Integer> userIds = pageInfo.getRecords().stream()
                .map(CostTracking::getCreateBy)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> userMap = userIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        List<CostTrackingVO> voList = pageInfo.getRecords().stream().map(cost -> {
            CostTrackingVO vo = new CostTrackingVO();
            vo.setId(cost.getId());
            vo.setProjectId(cost.getProjectId());
            vo.setProjectName(projectMap.get(cost.getProjectId()));
            vo.setType(cost.getType());
            vo.setBudget(cost.getBudget());
            vo.setActual(cost.getActual());
            vo.setMonth(cost.getMonth() != null ? cost.getMonth().toString() : "");
            vo.setRemark(cost.getRemark());
            vo.setCreateBy(cost.getCreateBy());
            vo.setCreator(userMap.get(cost.getCreateBy()));
            vo.setCreateTime(cost.getCreateTime() != null ? cost.getCreateTime().toString() : "");

            BigDecimal diff = cost.getBudget().subtract(cost.getActual());
            vo.setDiff(diff);
            if (cost.getBudget().compareTo(BigDecimal.ZERO) > 0) {
                int rate = cost.getActual().divide(cost.getBudget(), 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).intValue();
                vo.setRate(rate);
            } else {
                vo.setRate(0);
            }
            return vo;
        }).collect(Collectors.toList());

        return Result.success(new PageResult<CostTrackingVO>(pageInfo.getTotal(), voList));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody CostTracking costTracking) {
        Integer userId = getUserId();
        String role = getRole();
        
        if (costTracking.getProjectId() == null) {
            return Result.error("请选择项目");
        }
        
        if ("projectmanager".equals(role) || "staff".equals(role)) {
            Project project = projectService.getById(costTracking.getProjectId());
            if (project == null || !userId.equals(project.getLeaderId())) {
                return Result.error("您只能为自己负责的项目添加成本记录");
            }
        }
        
        if (costTracking.getBudget() != null && costTracking.getBudget().compareTo(BigDecimal.ZERO) > 0) {
            List<Budget> budgets = budgetService.list(
                    new LambdaQueryWrapper<Budget>()
                            .eq(Budget::getProjectId, costTracking.getProjectId())
                            .eq(Budget::getStatus, "已通过")
            );
            
            BigDecimal totalBudget = BigDecimal.ZERO;
            for (Budget budget : budgets) {
                if (budget.getAmount() != null) {
                    totalBudget = totalBudget.add(budget.getAmount());
                }
            }
            
            List<CostTracking> existingCosts = costTrackingService.list(
                    new LambdaQueryWrapper<CostTracking>()
                            .eq(CostTracking::getProjectId, costTracking.getProjectId())
            );
            
            BigDecimal totalActual = BigDecimal.ZERO;
            for (CostTracking cost : existingCosts) {
                if (cost.getActual() != null) {
                    totalActual = totalActual.add(cost.getActual());
                }
            }
            
            BigDecimal remainingBudget = totalBudget.subtract(totalActual);
            
            if (remainingBudget.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("该项目预算已用完，剩余预算为0，无法新增成本记录");
            }
            
            if (costTracking.getActual() != null && costTracking.getActual().compareTo(remainingBudget) > 0) {
                return Result.error("实际支出(" + costTracking.getActual() + ")超过剩余预算(" + remainingBudget + ")，请调整支出金额");
            }
        }
        
        costTracking.setCreateBy(userId);
        costTrackingService.save(costTracking);
        return Result.success();
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result update(@RequestBody CostTracking costTracking) {
        Integer userId = getUserId();
        String role = getRole();
        
        if (costTracking.getProjectId() == null) {
            return Result.error("请选择项目");
        }
        
        CostTracking existing = costTrackingService.getById(costTracking.getId());
        if (existing == null) {
            return Result.error("记录不存在");
        }
        
        if ("admin".equals(role)) {
        } else if ("departmentmanager".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能修改自己创建的成本记录");
            }
        } else if ("projectmanager".equals(role) || "staff".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能修改自己创建的成本记录");
            }
            Project project = projectService.getById(existing.getProjectId());
            if (project == null || !userId.equals(project.getLeaderId())) {
                return Result.error("您只能修改自己负责项目下的成本记录");
            }
        }
        
        if (costTracking.getActual() != null && costTracking.getActual().compareTo(BigDecimal.ZERO) > 0) {
            List<Budget> budgets = budgetService.list(
                    new LambdaQueryWrapper<Budget>()
                            .eq(Budget::getProjectId, costTracking.getProjectId())
                            .eq(Budget::getStatus, "已通过")
            );
            
            BigDecimal totalBudget = BigDecimal.ZERO;
            for (Budget budget : budgets) {
                if (budget.getAmount() != null) {
                    totalBudget = totalBudget.add(budget.getAmount());
                }
            }
            
            List<CostTracking> existingCosts = costTrackingService.list(
                    new LambdaQueryWrapper<CostTracking>()
                            .eq(CostTracking::getProjectId, costTracking.getProjectId())
                            .ne(CostTracking::getId, costTracking.getId())
            );
            
            BigDecimal totalActual = BigDecimal.ZERO;
            for (CostTracking cost : existingCosts) {
                if (cost.getActual() != null) {
                    totalActual = totalActual.add(cost.getActual());
                }
            }
            
            BigDecimal newTotal = totalActual.add(costTracking.getActual());
            
            if (newTotal.compareTo(totalBudget) > 0) {
                return Result.error("更新后的总支出(" + newTotal + ")将超过预算总额(" + totalBudget + ")，请调整支出金额");
            }
        }
        
        costTrackingService.updateById(costTracking);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result delete(@PathVariable Integer id) {
        Integer userId = getUserId();
        String role = getRole();
        
        CostTracking existing = costTrackingService.getById(id);
        if (existing == null) {
            return Result.error("记录不存在");
        }
        
        if ("admin".equals(role)) {
            costTrackingService.removeById(id);
            return Result.success();
        }
        
        if ("departmentmanager".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能删除自己创建的成本记录");
            }
            costTrackingService.removeById(id);
            return Result.success();
        }
        
        if ("projectmanager".equals(role) || "staff".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能删除自己创建的成本记录");
            }
            Project project = projectService.getById(existing.getProjectId());
            if (project == null || !userId.equals(project.getLeaderId())) {
                return Result.error("您只能删除自己负责项目下的成本记录");
            }
            costTrackingService.removeById(id);
            return Result.success();
        }
        
        return Result.error("无权限");
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(costTrackingService.getById(id));
    }

    @GetMapping("/stat")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<Map<String, Object>> statistics(@RequestParam(required = false) Integer projectId) {
        List<CostTracking> list = costTrackingService.list(
                new LambdaQueryWrapper<CostTracking>()
                        .eq(projectId != null, CostTracking::getProjectId, projectId)
        );

        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal totalActual = BigDecimal.ZERO;
        Map<String, BigDecimal> categoryCost = new java.util.HashMap<>();

        for (CostTracking cost : list) {
            totalBudget = totalBudget.add(cost.getBudget());
            totalActual = totalActual.add(cost.getActual());
            String category = cost.getType();
            categoryCost.put(category,
                    categoryCost.getOrDefault(category, BigDecimal.ZERO).add(cost.getActual()));
        }

        Map<String, Object> stat = new java.util.HashMap<>();
        stat.put("totalBudget", totalBudget);
        stat.put("totalActual", totalActual);
        stat.put("totalCount", list.size());
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            int rate = totalActual.divide(totalBudget, 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).intValue();
            stat.put("rate", rate);
        } else {
            stat.put("rate", 0);
        }

        return Result.success(stat);
    }

    @GetMapping("/budget-by-type")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<Map<String, Object>> getBudgetByType(@RequestParam Integer projectId, @RequestParam String type) {
        List<Budget> budgets = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(Budget::getProjectId, projectId)
                        .eq(Budget::getType, type)
                        .eq(Budget::getStatus, "已通过")
        );
        
        BigDecimal totalBudget = BigDecimal.ZERO;
        for (Budget budget : budgets) {
            if (budget.getAmount() != null) {
                totalBudget = totalBudget.add(budget.getAmount());
            }
        }
        
        Project project = projectService.getById(projectId);
        BigDecimal contractAmount = project != null ? project.getContractAmount() : BigDecimal.ZERO;
        
        List<CostTracking> costs = costTrackingService.list(
                new LambdaQueryWrapper<CostTracking>()
                        .eq(CostTracking::getProjectId, projectId)
        );
        
        BigDecimal totalActual = BigDecimal.ZERO;
        for (CostTracking cost : costs) {
            if (cost.getActual() != null) {
                totalActual = totalActual.add(cost.getActual());
            }
        }
        
        BigDecimal remainingBudget = totalBudget.subtract(totalActual);
        if (remainingBudget.compareTo(BigDecimal.ZERO) < 0) {
            remainingBudget = BigDecimal.ZERO;
        }
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("budgetAmount", totalBudget);
        result.put("contractAmount", contractAmount);
        result.put("hasBudget", totalBudget.compareTo(BigDecimal.ZERO) > 0);
        result.put("totalActual", totalActual);
        result.put("remainingBudget", remainingBudget);
        
        return Result.success(result);
    }

    @GetMapping("/project-budget-summary")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<Map<String, Object>> getProjectBudgetSummary(@RequestParam Integer projectId) {
        List<Budget> budgets = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(Budget::getProjectId, projectId)
                        .eq(Budget::getStatus, "已通过")
        );
        
        BigDecimal totalBudget = BigDecimal.ZERO;
        Map<String, BigDecimal> budgetByType = new java.util.HashMap<>();
        for (Budget budget : budgets) {
            if (budget.getAmount() != null) {
                totalBudget = totalBudget.add(budget.getAmount());
                String type = budget.getType() != null ? budget.getType() : "其他";
                budgetByType.put(type, budgetByType.getOrDefault(type, BigDecimal.ZERO).add(budget.getAmount()));
            }
        }
        
        List<CostTracking> costs = costTrackingService.list(
                new LambdaQueryWrapper<CostTracking>()
                        .eq(CostTracking::getProjectId, projectId)
        );
        
        BigDecimal totalActual = BigDecimal.ZERO;
        Map<String, BigDecimal> actualByType = new java.util.HashMap<>();
        for (CostTracking cost : costs) {
            if (cost.getActual() != null) {
                totalActual = totalActual.add(cost.getActual());
                String type = cost.getType() != null ? cost.getType() : "其他";
                actualByType.put(type, actualByType.getOrDefault(type, BigDecimal.ZERO).add(cost.getActual()));
            }
        }
        
        Project project = projectService.getById(projectId);
        BigDecimal contractAmount = project != null ? project.getContractAmount() : BigDecimal.ZERO;
        
        int executionRate = 0;
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            executionRate = totalActual.divide(totalBudget, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).intValue();
        }
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("contractAmount", contractAmount);
        result.put("totalBudget", totalBudget);
        result.put("totalActual", totalActual);
        result.put("executionRate", executionRate);
        result.put("budgetByType", budgetByType);
        result.put("actualByType", actualByType);
        
        return Result.success(result);
    }

    private Integer getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object credentials = authentication.getCredentials();
            if (credentials instanceof Integer) {
                return (Integer) credentials;
            }
        }
        return null;
    }

    private String getRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            for (org.springframework.security.core.GrantedAuthority auth : authentication.getAuthorities()) {
                String authority = auth.getAuthority();
                if (authority.startsWith("ROLE_")) {
                    return authority.substring(5);
                }
                return authority;
            }
        }
        return "";
    }
}
