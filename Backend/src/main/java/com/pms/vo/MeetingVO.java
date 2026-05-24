package com.pms.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MeetingVO {
    private Integer id;
    private String title;
    private Integer projectId;
    private String projectName;
    private String content;
    private LocalDateTime meetingTime;
    private String location;
    private String participants;
    private Integer hostId;
    private String hostName;
    private String status;
    private String statusClass;
    private String conclusion;
    private Integer createBy;
    private String creatorName;
    private LocalDateTime createTime;
    private Boolean completed;
}
