package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Payment;
import com.pms.entity.Project;
import com.pms.entity.SysUser;
import com.pms.service.PaymentService;
import com.pms.service.ProjectService;
import com.pms.service.SysUserService;
import com.pms.vo.PaymentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<PaymentVO>> list(@RequestParam(required = false) Integer projectId) {
        List<Payment> list = paymentService.list(
                new LambdaQueryWrapper<Payment>()
                        .eq(projectId != null, Payment::getProjectId, projectId)
                        .orderByDesc(Payment::getReceiveDate)
        );

        List<Integer> projectIds = list.stream()
                .map(Payment::getProjectId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> projectMap = projectIds.isEmpty() ? new java.util.HashMap<>() :
                projectService.listByIds(projectIds).stream()
                        .collect(Collectors.toMap(Project::getId, Project::getName));

        List<Integer> userIds = list.stream()
                .map(Payment::getCreateBy)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> userMap = userIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<PaymentVO> voList = list.stream().map(payment -> {
            PaymentVO vo = new PaymentVO();
            vo.setId(payment.getId());
            vo.setProjectId(payment.getProjectId());
            vo.setProjectName(projectMap.get(payment.getProjectId()));
            vo.setContractAmount(payment.getContractAmount());
            vo.setRatio(payment.getRatio());
            vo.setPaymentAmount(payment.getPaymentAmount());
            vo.setReceiveDate(payment.getReceiveDate() != null ? payment.getReceiveDate().format(formatter) : "");
            vo.setStatus(payment.getStatus());
            vo.setStatusClass(getStatusClass(payment.getStatus()));
            vo.setCreateBy(payment.getCreateBy());
            vo.setCreator(userMap.get(payment.getCreateBy()));
            vo.setCreateTime(payment.getCreateTime() != null ? payment.getCreateTime().toString() : "");
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    private String getStatusClass(String status) {
        if ("已收款".equals(status)) return "success";
        if ("逾期".equals(status)) return "danger";
        return "warning";
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<PaymentVO>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Integer projectId,
                      @RequestParam(required = false) String projectName,
                      @RequestParam(required = false) String status,
                      @RequestParam(required = false) Integer createBy) {
        
        List<Integer> filteredProjectIds = null;
        if (projectName != null && !projectName.isEmpty()) {
            List<Project> projects = projectService.list(
                    new LambdaQueryWrapper<Project>().eq(Project::getName, projectName));
            if (projects.isEmpty()) {
                return Result.success(new PageResult<PaymentVO>(0L, new java.util.ArrayList<>()));
            }
            filteredProjectIds = projects.stream().map(Project::getId).collect(Collectors.toList());
        }
        
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(projectId != null, Payment::getProjectId, projectId)
                .in(filteredProjectIds != null, Payment::getProjectId, filteredProjectIds)
                .eq(status != null && !status.isEmpty(), Payment::getStatus, status)
                .eq(createBy != null, Payment::getCreateBy, createBy)
                .orderByDesc(Payment::getReceiveDate);
        
        IPage<Payment> pageInfo = paymentService.page(new Page<>(page, size), wrapper);

        List<Integer> projectIds = pageInfo.getRecords().stream()
                .map(Payment::getProjectId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> projectMap = projectIds.isEmpty() ? new java.util.HashMap<>() :
                projectService.listByIds(projectIds).stream()
                        .collect(Collectors.toMap(Project::getId, Project::getName));

        List<Integer> userIds = pageInfo.getRecords().stream()
                .map(Payment::getCreateBy)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> userMap = userIds.isEmpty() ? new java.util.HashMap<>() :
                sysUserService.listByIds(userIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, SysUser::getName));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<PaymentVO> voList = pageInfo.getRecords().stream().map(payment -> {
            PaymentVO vo = new PaymentVO();
            vo.setId(payment.getId());
            vo.setProjectId(payment.getProjectId());
            vo.setProjectName(projectMap.get(payment.getProjectId()));
            vo.setContractAmount(payment.getContractAmount());
            vo.setRatio(payment.getRatio());
            vo.setPaymentAmount(payment.getPaymentAmount());
            vo.setReceiveDate(payment.getReceiveDate() != null ? payment.getReceiveDate().format(formatter) : "");
            vo.setStatus(payment.getStatus());
            vo.setStatusClass(getStatusClass(payment.getStatus()));
            vo.setCreateBy(payment.getCreateBy());
            vo.setCreator(userMap.get(payment.getCreateBy()));
            vo.setCreateTime(payment.getCreateTime() != null ? payment.getCreateTime().toString() : "");
            return vo;
        }).collect(Collectors.toList());

        return Result.success(new PageResult<PaymentVO>(pageInfo.getTotal(), voList));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody Payment payment) {
        Integer userId = getUserId();
        String role = getRole();
        
        if ("projectmanager".equals(role) || "staff".equals(role)) {
            Project project = projectService.getById(payment.getProjectId());
            if (project == null || !userId.equals(project.getLeaderId())) {
                return Result.error("您只能为自己负责的项目添加收款记录");
            }
        }
        
        payment.setCreateBy(userId);
        paymentService.save(payment);
        return Result.success();
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result update(@RequestBody Payment payment) {
        Integer userId = getUserId();
        String role = getRole();
        
        Payment existing = paymentService.getById(payment.getId());
        if (existing == null) {
            return Result.error("记录不存在");
        }
        
        if ("admin".equals(role)) {
            paymentService.updateById(payment);
            return Result.success();
        }
        
        if ("departmentmanager".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能修改自己创建的收款记录");
            }
            paymentService.updateById(payment);
            return Result.success();
        }
        
        if ("projectmanager".equals(role) || "staff".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能修改自己创建的收款记录");
            }
            Project project = projectService.getById(existing.getProjectId());
            if (project == null || !userId.equals(project.getLeaderId())) {
                return Result.error("您只能修改自己负责项目下的收款记录");
            }
            paymentService.updateById(payment);
            return Result.success();
        }
        
        return Result.error("无权限");
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result delete(@PathVariable Integer id) {
        Integer userId = getUserId();
        String role = getRole();
        
        Payment existing = paymentService.getById(id);
        if (existing == null) {
            return Result.error("记录不存在");
        }
        
        if ("admin".equals(role)) {
            paymentService.removeById(id);
            return Result.success();
        }
        
        if ("departmentmanager".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能删除自己创建的收款记录");
            }
            paymentService.removeById(id);
            return Result.success();
        }
        
        if ("projectmanager".equals(role) || "staff".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能删除自己创建的收款记录");
            }
            Project project = projectService.getById(existing.getProjectId());
            if (project == null || !userId.equals(project.getLeaderId())) {
                return Result.error("您只能删除自己负责项目下的收款记录");
            }
            paymentService.removeById(id);
            return Result.success();
        }
        
        return Result.error("无权限");
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(paymentService.getById(id));
    }

    @GetMapping("/stat")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result statistics(@RequestParam(required = false) Integer projectId) {
        List<Payment> list = paymentService.list(
                new LambdaQueryWrapper<Payment>()
                        .eq(projectId != null, Payment::getProjectId, projectId)
        );

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal receivedAmount = BigDecimal.ZERO;
        BigDecimal pendingAmount = BigDecimal.ZERO;

        for (Payment payment : list) {
            totalAmount = totalAmount.add(payment.getPaymentAmount());
            if ("received".equals(payment.getStatus())) {
                receivedAmount = receivedAmount.add(payment.getPaymentAmount());
            } else {
                pendingAmount = pendingAmount.add(payment.getPaymentAmount());
            }
        }

        Map<String, Object> stat = new java.util.HashMap<>();
        stat.put("totalAmount", totalAmount);
        stat.put("receivedAmount", receivedAmount);
        stat.put("pendingAmount", pendingAmount);
        stat.put("totalCount", list.size());

        return Result.success(stat);
    }

    @GetMapping("/summary-by-project")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result summaryByProject() {
        List<Payment> allPayments = paymentService.list(
                new LambdaQueryWrapper<Payment>().orderByDesc(Payment::getReceiveDate)
        );

        List<Integer> projectIds = allPayments.stream()
                .map(Payment::getProjectId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, Project> projectMap = projectIds.isEmpty() ? new java.util.HashMap<>() :
                projectService.listByIds(projectIds).stream()
                        .collect(Collectors.toMap(Project::getId, p -> p));

        Map<Integer, Map<String, Object>> summaryMap = new java.util.LinkedHashMap<>();

        for (Payment payment : allPayments) {
            Integer pid = payment.getProjectId();
            if (pid == null) continue;

            Map<String, Object> summary = summaryMap.computeIfAbsent(pid, k -> {
                Map<String, Object> m = new java.util.HashMap<>();
                Project project = projectMap.get(k);
                m.put("projectId", k);
                m.put("projectName", project != null ? project.getName() : "未知项目");
                m.put("contractAmount", project != null && project.getContractAmount() != null ? project.getContractAmount() : BigDecimal.ZERO);
                m.put("totalPaymentAmount", BigDecimal.ZERO);
                m.put("receivedAmount", BigDecimal.ZERO);
                m.put("pendingAmount", BigDecimal.ZERO);
                m.put("receivedCount", 0);
                m.put("pendingCount", 0);
                return m;
            });

            BigDecimal paymentAmount = payment.getPaymentAmount() != null ? payment.getPaymentAmount() : BigDecimal.ZERO;
            summary.put("totalPaymentAmount", ((BigDecimal) summary.get("totalPaymentAmount")).add(paymentAmount));

            if ("已收款".equals(payment.getStatus())) {
                summary.put("receivedAmount", ((BigDecimal) summary.get("receivedAmount")).add(paymentAmount));
                summary.put("receivedCount", (Integer) summary.get("receivedCount") + 1);
            } else {
                summary.put("pendingAmount", ((BigDecimal) summary.get("pendingAmount")).add(paymentAmount));
                summary.put("pendingCount", (Integer) summary.get("pendingCount") + 1);
            }
        }

        List<Map<String, Object>> result = new java.util.ArrayList<>(summaryMap.values());
        return Result.success(result);
    }

    @GetMapping("/project-summary/{projectId}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result projectSummary(@PathVariable Integer projectId) {
        List<Payment> payments = paymentService.list(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getProjectId, projectId)
        );

        Project project = projectService.getById(projectId);
        BigDecimal contractAmount = project != null && project.getContractAmount() != null ? project.getContractAmount() : BigDecimal.ZERO;

        BigDecimal totalPaymentAmount = BigDecimal.ZERO;
        BigDecimal receivedAmount = BigDecimal.ZERO;
        BigDecimal pendingAmount = BigDecimal.ZERO;
        int receivedCount = 0;
        int pendingCount = 0;

        for (Payment payment : payments) {
            BigDecimal amount = payment.getPaymentAmount() != null ? payment.getPaymentAmount() : BigDecimal.ZERO;
            totalPaymentAmount = totalPaymentAmount.add(amount);

            if ("已收款".equals(payment.getStatus())) {
                receivedAmount = receivedAmount.add(amount);
                receivedCount++;
            } else {
                pendingAmount = pendingAmount.add(amount);
                pendingCount++;
            }
        }

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("projectId", projectId);
        result.put("projectName", project != null ? project.getName() : "未知项目");
        result.put("contractAmount", contractAmount);
        result.put("totalPaymentAmount", totalPaymentAmount);
        result.put("receivedAmount", receivedAmount);
        result.put("pendingAmount", pendingAmount);
        result.put("receivedCount", receivedCount);
        result.put("pendingCount", pendingCount);
        result.put("totalCount", payments.size());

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
