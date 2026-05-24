package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("projectmember")
public class ProjectMember {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer projectId;
    
    private Integer userId;
    
    private String role;
    
    private LocalDate joinDate;
}
