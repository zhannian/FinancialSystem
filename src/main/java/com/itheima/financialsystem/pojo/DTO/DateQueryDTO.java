package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DateQueryDTO implements Serializable {
    private String date;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
    private Integer userId;
}