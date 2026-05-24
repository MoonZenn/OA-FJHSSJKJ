package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("projectmessage")
public class ProjectMessage {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private Integer userId;
    
    private String content;
    
    private String title;
    
    private Integer parentId;
    
    private LocalDateTime createTime;
}
