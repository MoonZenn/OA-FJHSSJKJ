package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sysuser")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String username;
    
    private String password;
    
    private String name;
    
    private String avatar;
    
    private String phone;
    
    private String email;
    
    private Integer deptId;
    
    private Integer status;
    
    private String position;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
