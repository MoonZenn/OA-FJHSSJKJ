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
@TableName("document")
public class Document {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer categoryId;
    
    private String name;
    
    private String fileUrl;
    
    private Long fileSize;
    
    private String fileType;
    
    private String visibleRange;
    
    private Integer editable;
    
    private Integer downloadable;
    
    private Integer uploadBy;
    
    @TableField(exist = false)
    private String uploader;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
