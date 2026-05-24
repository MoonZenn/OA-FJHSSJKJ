package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Budget;
import com.pms.entity.CostTracking;
import com.pms.entity.Payment;
import com.pms.entity.Project;
import com.pms.service.BudgetService;
import com.pms.service.CostTrackingService;
import com.pms.service.PaymentService;
import com.pms.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private CostTrackingService costTrackingService;

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Project>> list() {
        List<Project> list = projectService.list(
                new LambdaQueryWrapper<Project>()
                        .orderByDesc(Project::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Project>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) String name,
                      @RequestParam(required = false) String status) {
        IPage<Project> pageInfo = projectService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Project>()
                        .like(name != null, Project::getName, name)
                        .eq(status != null, Project::getStatus, status));

        List<Project> records = pageInfo.getRecords();
        for (Project project : records) {
            fillBudgetStats(project);
        }

        return Result.success(new PageResult<Project>(pageInfo.getTotal(), records));
    }

    @GetMapping("/all")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Project>> all() {
        List<Project> list = projectService.list();
        return Result.success(list);
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody Project project) {
        projectService.save(project);
        return Result.success(project);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result update(@RequestBody Project project) {
        projectService.updateById(project);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result delete(@PathVariable Integer id) {
        projectService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        Project project = projectService.getById(id);
        if (project != null) {
            fillBudgetStats(project);
        }
        return Result.success(project);
    }

    @GetMapping("/stat")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result statistics() {
        long total = projectService.count();
        long running = projectService.count(new LambdaQueryWrapper<Project>().eq(Project::getStatus, "进行中"));
        long completed = projectService.count(new LambdaQueryWrapper<Project>().eq(Project::getStatus, "已完成"));
        long suspended = projectService.count(new LambdaQueryWrapper<Project>().eq(Project::getStatus, "已暂停"));

        Map<String, Object> stat = new java.util.HashMap<>();
        stat.put("total", total);
        stat.put("running", running);
        stat.put("completed", completed);
        stat.put("suspended", suspended);
        return Result.success(stat);
    }

    @GetMapping("/{id}/budget-summary")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<Map<String, Object>> getBudgetSummary(@PathVariable Integer id) {
        Project project = projectService.getById(id);
        if (project == null) {
            return Result.error("项目不存在");
        }

        List<Budget> budgets = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(Budget::getProjectId, id)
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
                        .eq(CostTracking::getProjectId, id)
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

        int executionRate = 0;
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            executionRate = totalActual.divide(totalBudget, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).intValue();
        }

        BigDecimal remainingBudget = totalBudget.subtract(totalActual);
        if (remainingBudget.compareTo(BigDecimal.ZERO) < 0) {
            remainingBudget = BigDecimal.ZERO;
        }

        BigDecimal contractAmount = project.getContractAmount() != null ? project.getContractAmount() : BigDecimal.ZERO;
        BigDecimal projectProfit = contractAmount.subtract(totalActual);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("contractAmount", project.getContractAmount());
        result.put("totalBudget", totalBudget);
        result.put("totalActual", totalActual);
        result.put("executionRate", executionRate);
        result.put("remainingBudget", remainingBudget);
        result.put("projectProfit", projectProfit);
        result.put("budgetByType", budgetByType);
        result.put("actualByType", actualByType);
        result.put("budgetDetails", budgets);

        return Result.success(result);
    }

    private void fillBudgetStats(Project project) {
        if (project == null || project.getId() == null) return;

        List<Budget> budgets = budgetService.list(
                new LambdaQueryWrapper<Budget>()
                        .eq(Budget::getProjectId, project.getId())
                        .eq(Budget::getStatus, "已通过")
        );

        BigDecimal totalBudget = BigDecimal.ZERO;
        for (Budget budget : budgets) {
            if (budget.getAmount() != null) {
                totalBudget = totalBudget.add(budget.getAmount());
            }
        }

        List<CostTracking> costs = costTrackingService.list(
                new LambdaQueryWrapper<CostTracking>()
                        .eq(CostTracking::getProjectId, project.getId())
        );

        BigDecimal totalActual = BigDecimal.ZERO;
        for (CostTracking cost : costs) {
            if (cost.getActual() != null) {
                totalActual = totalActual.add(cost.getActual());
            }
        }

        int executionRate = 0;
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            executionRate = totalActual.divide(totalBudget, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).intValue();
        }

        BigDecimal remainingBudget = totalBudget.subtract(totalActual);
        if (remainingBudget.compareTo(BigDecimal.ZERO) < 0) {
            remainingBudget = BigDecimal.ZERO;
        }

        BigDecimal contractAmount = project.getContractAmount() != null ? project.getContractAmount() : BigDecimal.ZERO;
        BigDecimal projectProfit = contractAmount.subtract(totalActual);

        List<Payment> payments = paymentService.list(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getProjectId, project.getId())
        );

        BigDecimal totalPaymentAmount = BigDecimal.ZERO;
        BigDecimal receivedAmount = BigDecimal.ZERO;

        for (Payment payment : payments) {
            BigDecimal amount = payment.getPaymentAmount() != null ? payment.getPaymentAmount() : BigDecimal.ZERO;
            totalPaymentAmount = totalPaymentAmount.add(amount);
            if ("已收款".equals(payment.getStatus())) {
                receivedAmount = receivedAmount.add(amount);
            }
        }

        BigDecimal pendingPaymentAmount = contractAmount.subtract(receivedAmount);
        if (pendingPaymentAmount.compareTo(BigDecimal.ZERO) < 0) {
            pendingPaymentAmount = BigDecimal.ZERO;
        }

        project.setTotalBudget(totalBudget);
        project.setTotalActual(totalActual);
        project.setBudgetExecutionRate(executionRate);
        project.setRemainingBudget(remainingBudget);
        project.setTotalActualCost(totalActual);
        project.setProjectProfit(projectProfit);
        project.setTotalPaymentAmount(totalPaymentAmount);
        project.setReceivedAmount(receivedAmount);
        project.setPendingPaymentAmount(pendingPaymentAmount);
    }
}
