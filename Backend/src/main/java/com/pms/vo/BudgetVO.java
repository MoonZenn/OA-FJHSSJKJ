package com.pms.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetVO {
    private Integer id;
    private Integer projectId;
    private String name;
    private String project;
    private BigDecimal amount;
    private Integer year;
    private String type;
    private String status;
    private String statusClass;
    private String creator;
    private String submitTime;
    private String approveTime;
    private Integer approverId;
    private String approver;
    private String remark;
    private String createTime;
}
