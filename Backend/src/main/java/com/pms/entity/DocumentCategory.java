package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("documentcategory")
public class DocumentCategory {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String name;
    
    private Integer parentId;
    
    private Integer sort;
    
    private Integer status;
    
    private String visibleRange;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
