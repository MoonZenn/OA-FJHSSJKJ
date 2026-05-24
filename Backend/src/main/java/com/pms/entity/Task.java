package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("task")
public class Task {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private String title;
    
    private String description;
    
    private String priority;
    
    private String status;
    
    private LocalDate deadline;
    
    private Integer handlerId;
    
    private java.time.LocalDateTime completeTime;
    
    private Integer createBy;
    
    private java.time.LocalDateTime createTime;
    
    private java.time.LocalDateTime updateTime;
}
