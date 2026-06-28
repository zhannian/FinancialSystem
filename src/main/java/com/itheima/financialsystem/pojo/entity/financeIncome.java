package com.itheima.financialsystem.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class financeIncome {
    private Integer incomeId;
    private Integer userId;
    private Double incomeAmount;
    private String incomeType;
    private String incomeSource;
    private LocalDateTime incomeTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String status;
    private String attachmentPath;
    private Integer reviewerId;
    private LocalDateTime reviewTime;
    private String reviewComment;
}