package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class IncomeDTO implements Serializable {
    private Integer incomeId;
    private Integer userId;
    private Double incomeAmount;
    private String incomeType;
    private String incomeSource;
    private LocalDateTime incomeTime;
    private String remark;
    private String attachmentPath;
}