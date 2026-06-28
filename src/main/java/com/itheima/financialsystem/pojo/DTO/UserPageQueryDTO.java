package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;

@Data
public class UserPageQueryDTO implements Serializable {
    private Integer page;
    private Integer pageSize;
    private Integer offset;
    private String username;
    private String realName;
    private String role;
    private Integer status;
}