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
@TableName("supplier")
public class Supplier {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String code;

    private String name;

    private String category;

    private String contact;

    private String phone;

    private String email;

    private String address;

    private String status;

    @TableField("create_by")
    private Integer createBy;

    @TableField("approve_by")
    private Integer approveBy;

    @TableField("approve_time")
    private LocalDateTime approveTime;

    @TableField("reject_reason")
    private String rejectReason;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
