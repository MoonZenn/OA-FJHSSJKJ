package com.pms.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CostTrackingVO {
    private Integer id;
    private Integer projectId;
    private String projectName;
    private String type;
    private BigDecimal budget;
    private BigDecimal actual;
    private BigDecimal diff;
    private Integer rate;
    private String month;
    private String remark;
    private Integer createBy;
    private String creator;
    private String createTime;
}
