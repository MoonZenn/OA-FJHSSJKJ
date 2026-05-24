package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("announcement")
public class Announcement {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String title;
    
    private String content;
    
    private String type;
    
    private Integer priority;
    
    private Integer important;
    
    @TableField("publish_time")
    private LocalDateTime publishTime;
    
    @TableField("expire_time")
    private LocalDateTime expireTime;
    
    @TableField("create_by")
    private Integer createBy;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}
