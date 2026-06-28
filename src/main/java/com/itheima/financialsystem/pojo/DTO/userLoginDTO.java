package com.itheima.financialsystem.pojo.DTO;


import lombok.Data;

import java.io.Serializable;

@Data

public class userLoginDTO implements Serializable {


    private String username;


    private String password;

}
