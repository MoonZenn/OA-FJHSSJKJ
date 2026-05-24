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
@TableName("purchase")
public class Purchase {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String code;
    
    private Integer supplierId;
    
    private Integer projectId;
    
    private String itemName;
    
    private Integer quantity;
    
    private BigDecimal price;
    
    private BigDecimal totalAmount;
    
    private String status;
    
    private LocalDate purchaseDate;
    
    private LocalDate receiveDate;
    
    private String remark;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
