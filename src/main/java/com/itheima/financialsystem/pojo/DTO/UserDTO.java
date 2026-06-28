package com.itheima.financialsystem.pojo.DTO;

import lombok.Data;
import java.io.Serializable;

@Data
public class UserDTO implements Serializable {
    private Integer userId;
    private String userName;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String role;
    private Integer status;
}