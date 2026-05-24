package com.pms.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentVO {
    private Integer id;
    private Integer projectId;
    private String projectName;
    private BigDecimal contractAmount;
    private Integer ratio;
    private BigDecimal paymentAmount;
    private String receiveDate;
    private String status;
    private String statusClass;
    private Integer createBy;
    private String creator;
    private String createTime;
}
