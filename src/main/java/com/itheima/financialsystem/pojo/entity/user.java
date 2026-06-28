package com.itheima.financialsystem.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class user {
    private Integer userId;//用户id
    private String userName;//用户名
    private String password;//密码
    private String realName;//真实姓名
    private String phone;//手机号
    private String email;//邮箱
    private String role;//工位
    private Integer status;//状态
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
