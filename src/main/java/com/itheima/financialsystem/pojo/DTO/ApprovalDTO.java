package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;

@Data
public class ApprovalDTO implements Serializable {
    private Integer id;
    private String status;
    private String reviewComment;
}