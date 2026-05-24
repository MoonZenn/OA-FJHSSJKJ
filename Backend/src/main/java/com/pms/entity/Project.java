package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("project")
public class Project {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String code;
    
    private String name;
    
    private Integer customerId;
    
    private Integer deptId;
    
    private Integer leaderId;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private BigDecimal contractAmount;
    
    private Integer progress;
    
    private String status;
    
    private String description;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private BigDecimal totalBudget;
    
    @TableField(exist = false)
    private BigDecimal totalActual;
    
    @TableField(exist = false)
    private Integer budgetExecutionRate;
    
    @TableField(exist = false)
    private BigDecimal remainingBudget;
    
    @TableField(exist = false)
    private BigDecimal totalActualCost;
    
    @TableField(exist = false)
    private BigDecimal projectProfit;
    
    @TableField(exist = false)
    private BigDecimal totalPaymentAmount;
    
    @TableField(exist = false)
    private BigDecimal receivedAmount;
    
    @TableField(exist = false)
    private BigDecimal pendingPaymentAmount;
}
