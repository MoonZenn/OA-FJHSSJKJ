package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("projectplan")
public class ProjectPlan {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private String name;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private Integer leaderId;
    
    private Integer progress;
    
    private String status;
    
    private Integer createBy;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
