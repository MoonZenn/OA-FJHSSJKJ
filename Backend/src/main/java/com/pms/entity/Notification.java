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
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("user_id")
    private Integer userId;
    
    private String title;
    
    private String content;
    
    private String type;
    
    @TableField("related_id")
    private Integer relatedId;

    private String color;

    @TableField("is_read")
    private Boolean isRead;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}
