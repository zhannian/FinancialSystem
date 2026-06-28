package com.itheima.financialsystem.Controller;

import com.itheima.financialsystem.Common.Constant.JwtClaimsConstant;
import com.itheima.financialsystem.Common.Result.PageResult;
import com.itheima.financialsystem.Common.Result.Result;
import com.itheima.financialsystem.Common.Utils.JwtUtil;
import com.itheima.financialsystem.Common.property.JwtProperties;
import com.itheima.financialsystem.Service.userService;
import com.itheima.financialsystem.pojo.DTO.UserDTO;
import com.itheima.financialsystem.pojo.DTO.UserPageQueryDTO;
import com.itheima.financialsystem.pojo.DTO.userLoginDTO;
import com.itheima.financialsystem.pojo.VO.UserLoginVO;
import com.itheima.financialsystem.pojo.entity.user;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class userController {
    @Autowired
    private userService userService;
    @Autowired
    private JwtProperties jwtProperties;

    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody userLoginDTO userLoginDTO) {
        user user = userService.login(userLoginDTO);

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getUserId());
        claims.put(JwtClaimsConstant.USER_ROLE, user.getRole());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);
        UserLoginVO userLoginVO = UserLoginVO.builder()
                .userId(user.getUserId())
                .username(user.getUserName())
                .realName(user.getRealName())
                .role(user.getRole())
                .token(token)
                .build();
        return Result.success(userLoginVO);
    }

    @PostMapping("/logout")
    public Result logout() {
        return Result.success();
    }

    @PostMapping
    public Result save(@RequestBody UserDTO userDTO) {
        userService.save(userDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Integer id) {
        userService.deleteById(id);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody UserDTO userDTO) {
        userService.update(userDTO);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<user> getById(@PathVariable Integer id) {
        user user = userService.getById(id);
        return Result.success(user);
    }

    @GetMapping("/page")
    public Result<PageResult> pageQuery(UserPageQueryDTO userPageQueryDTO) {
        PageResult pageResult = userService.pageQuery(userPageQueryDTO);
        return Result.success(pageResult);
    }
}