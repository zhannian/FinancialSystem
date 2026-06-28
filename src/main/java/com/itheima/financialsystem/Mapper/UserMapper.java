package com.itheima.financialsystem.Mapper;

import com.itheima.financialsystem.pojo.DTO.UserPageQueryDTO;
import com.itheima.financialsystem.pojo.entity.user;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UserMapper {
    user getByUsername(String username);
    void insert(user user);
    void deleteById(Integer userId);
    void update(user user);
    user getById(Integer userId);
    List<user> pageQuery(UserPageQueryDTO userPageQueryDTO);
    Long countPageQuery(UserPageQueryDTO userPageQueryDTO);
}