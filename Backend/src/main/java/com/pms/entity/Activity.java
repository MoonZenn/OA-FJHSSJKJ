package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("activity")
public class Activity {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer userId;
    
    private String action;
    
    private String target;
    
    private String targetType;
    
    private LocalDateTime createTime;
}
