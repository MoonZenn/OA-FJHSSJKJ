package com.pms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("messagefile")
public class MessageFile {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer messageId;

    private String fileName;

    private String fileUrl;

    private Long fileSize;

    private LocalDateTime createTime;
}