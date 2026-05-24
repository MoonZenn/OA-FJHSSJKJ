package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("budget")
public class Budget {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private String name;
    
    private BigDecimal amount;
    
    private Integer year;
    
    private String type;
    
    private String status;
    
    private LocalDateTime submitTime;
    
    private LocalDateTime approveTime;
    
    private Integer approverId;
    
    private String remark;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
