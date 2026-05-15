package com.hc.handler.filter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.hc.common.constants.Constants;
import com.hc.config.RedisUtils;
import com.hc.entity.User;
import com.hc.handler.security.LoginUser;
import com.hc.mapper.UserMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * @author: 何超
 * @date: 2023-07-10 20:23
 * @description: token过滤器
 */
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationTokenFilter.class);

    @Autowired
    RedisUtils redisUtils;

    @Autowired
    UserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("token");
        logger.info("token: " + token);
        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String hasToken = redisUtils.getCacheObject(Constants.TOKEN_KEY + token);
        if (!StringUtils.hasText(hasToken)) {
            filterChain.doFilter(request, response);
            return;
        }

        Long id;
        User user;
        try {
            id = Long.valueOf(JWT.decode(token).getAudience().get(0));
            user = userMapper.selectById(id);
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

        if (null == user) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(user.getOpenid())).build();
            jwtVerifier.verify(token);
        } catch (JWTVerificationException e) {
            filterChain.doFilter(request, response);
            return;
        }

        LoginUser loginUser = new LoginUser(user);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        filterChain.doFilter(request, response);
    }
}
