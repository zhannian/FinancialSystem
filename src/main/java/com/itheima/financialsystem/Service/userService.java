package com.itheima.financialsystem.Service;

import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.pojo.DTO.UserDTO;
import com.itheima.financialsystem.pojo.DTO.UserPageQueryDTO;
import com.itheima.financialsystem.pojo.DTO.userLoginDTO;
import com.itheima.financialsystem.pojo.entity.user;

public interface userService {
    user login(userLoginDTO userLoginDTO);

    void save(UserDTO userDTO);

    void deleteById(Integer userId);

    void update(UserDTO userDTO);

    user getById(Integer userId);

    PageResult pageQuery(UserPageQueryDTO userPageQueryDTO);
}
