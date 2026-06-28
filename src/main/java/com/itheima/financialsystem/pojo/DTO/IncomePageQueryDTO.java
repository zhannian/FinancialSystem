package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;

@Data
public class IncomePageQueryDTO implements Serializable {
    private Integer page;
    private Integer pageSize;
    private Integer offset;
    private Integer userId;
    private String incomeType;
    private String incomeSource;
    private String beginTime;
    private String endTime;
    private String status;
}