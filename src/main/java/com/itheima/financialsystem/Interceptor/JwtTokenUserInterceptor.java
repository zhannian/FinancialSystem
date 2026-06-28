package com.itheima.financialsystem.Interceptor;


import com.itheima.financialsystem.Common.Constant.JwtClaimsConstant;
import com.itheima.financialsystem.Common.Context.BaseContext;
import com.itheima.financialsystem.Common.Utils.JwtUtil;
import com.itheima.financialsystem.Common.property.JwtProperties;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;



/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
public class JwtTokenUserInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 校验jwt
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        //1、从请求头中获取令牌
        String token = request.getHeader(jwtProperties.getUserTokenName());

        //2、校验令牌
        try {
            log.info("jwt校验:{}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getUserSecretKey(), token);
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.USER_ID).toString());
            String role = claims.get(JwtClaimsConstant.USER_ROLE, String.class);
            log.info("当前用户id：{}，角色：{}", userId, role);
            BaseContext.setCurrentId(userId);
            BaseContext.setCurrentRole(role);
            return true;
        } catch (Exception ex) {
            response.setStatus(401);
            return false;
        }
    }
}