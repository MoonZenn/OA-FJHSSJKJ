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
@TableName("demand")
public class Demand {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String code;

    private String title;

    private String customer;

    private String priority;

    private String status;

    private String handler;

    @TableField("handler_id")
    private Integer handlerId;

    @TableField("project_id")
    private Integer projectId;

    private String description;

    @TableField("create_by")
    private Integer createBy;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
