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
@TableName("payment")
public class Payment {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private BigDecimal contractAmount;
    
    private Integer ratio;
    
    private BigDecimal paymentAmount;
    
    private LocalDate receiveDate;
    
    private LocalDate actualDate;
    
    private String status;
    
    private String remark;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
