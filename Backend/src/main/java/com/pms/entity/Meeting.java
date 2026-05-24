package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.config.JsonIntegerListTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "meeting", autoResultMap = true)
public class Meeting {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String title;

    private Integer projectId;

    private String content;

    private LocalDateTime meetingTime;

    private String location;

    private String participants;

    private Integer hostId;

    private String status;

    private String conclusion;

    @TableField(typeHandler = JsonIntegerListTypeHandler.class)
    private List<Integer> completedUserIds;

    private Integer createBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
