package com.itheima.financialsystem.Service.Impl;

import com.itheima.financialsystem.Common.Constant.MessageConstant;
import com.itheima.financialsystem.Common.Constant.StatusConstant;
import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.Common.exception.PasswordErrorException;
import com.itheima.financialsystem.Mapper.UserMapper;
import com.itheima.financialsystem.Service.userService;
import com.itheima.financialsystem.pojo.DTO.UserDTO;
import com.itheima.financialsystem.pojo.DTO.UserPageQueryDTO;
import com.itheima.financialsystem.pojo.DTO.userLoginDTO;
import com.itheima.financialsystem.pojo.entity.user;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class userServiceImpl implements userService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public user login(userLoginDTO userLoginDTO) {
        String username = userLoginDTO.getUsername();
        String inputPassword = userLoginDTO.getPassword();
        user user = userMapper.getByUsername(username);
        if (user == null) {
            throw new RuntimeException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        String fullHash = DigestUtils.md5DigestAsHex(inputPassword.getBytes());
        String storedPwd = user.getPassword();
        boolean passwordMatched = inputPassword.equals(storedPwd)
                || fullHash.equals(storedPwd)
                || (storedPwd != null && storedPwd.length() == 16 && fullHash.substring(8, 24).equals(storedPwd));
        if (!passwordMatched) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        if (user.getStatus() == StatusConstant.DISABLE) {
            throw new RuntimeException(MessageConstant.ACCOUNT_LOCKED);
        }
        return user;
    }

    @Override
    public void save(UserDTO userDTO) {
        user user = new user();
        BeanUtils.copyProperties(userDTO, user);
        user.setPassword(DigestUtils.md5DigestAsHex(userDTO.getPassword().getBytes()));
        user.setStatus(StatusConstant.ENABLE);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    @Override
    public void deleteById(Integer userId) {
        userMapper.deleteById(userId);
    }

    @Override
    public void update(UserDTO userDTO) {
        user user = new user();
        BeanUtils.copyProperties(userDTO, user);
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            user.setPassword(DigestUtils.md5DigestAsHex(userDTO.getPassword().getBytes()));
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    @Override
    public user getById(Integer userId) {
        return userMapper.getById(userId);
    }

    @Override
    public PageResult pageQuery(UserPageQueryDTO userPageQueryDTO) {
        Integer page = userPageQueryDTO.getPage();
        Integer pageSize = userPageQueryDTO.getPageSize();
        if (page == null || pageSize == null) { return new PageResult(0, Collections.emptyList()); }
        userPageQueryDTO.setOffset((page - 1) * pageSize);
        Long total = userMapper.countPageQuery(userPageQueryDTO);
        if (total == null || total == 0) {
            return new PageResult(0, Collections.emptyList());
        }
        List<user> records = userMapper.pageQuery(userPageQueryDTO);
        return new PageResult(total, records);
    }
}