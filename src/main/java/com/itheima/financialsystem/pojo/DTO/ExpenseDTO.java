package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ExpenseDTO implements Serializable {
    private Integer expenseId;
    private Integer userId;
    private Double expenseAmount;
    private String expenseType;
    private String payWay;
    private LocalDateTime expenseTime;
    private String remark;
    private String attachmentPath;
}