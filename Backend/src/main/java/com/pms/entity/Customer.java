package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("customer")
public class Customer {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String code;

    private String name;

    private String level;

    private String industry;

    private String contact;

    private String phone;

    private String email;

    private String address;

    private Integer status;

    private Integer createBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
