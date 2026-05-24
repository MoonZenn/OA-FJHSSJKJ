package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("customerdemand")
public class CustomerDemand {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String code;
    
    private String title;
    
    private Integer customerId;
    
    private String priority;
    
    private String status;
    
    private String content;
    
    private Integer handlerId;
    
    private LocalDateTime completeTime;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
