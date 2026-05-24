package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("costtracking")
public class CostTracking {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private String type;
    
    private BigDecimal budget;
    
    private BigDecimal actual;
    
    private LocalDate month;
    
    private String remark;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
