package com.hc.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hc.common.constants.Constants;
import com.hc.common.lang.HttpCodeEnum;
import com.hc.common.lang.Result;
import com.hc.config.RedisUtils;
import com.hc.entity.User;
import com.hc.service.IUserService;
import com.hc.util.IpUtils;
import com.hc.util.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
@Tag(name = "微信登录接口")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private WxMaService wxMaService;

    @Autowired
    private IUserService userService;

    @Autowired
    private RedisUtils redisUtils;

    @Operation(summary = "微信小程序登录")
    @PostMapping("/login")
    public Result login(@RequestParam String code,
                        @RequestParam(required = false) String nickName,
                        @RequestParam(required = false) String avatarUrl,
                        @RequestParam(required = false) Integer gender,
                        HttpServletRequest request) {
        try {
            WxMaJscode2SessionResult session = wxMaService.getUserService().getSessionInfo(code);
            String openid = session.getOpenid();
            logger.info("微信登录openid: {}", openid);

            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getOpenid, openid);
            User user = userService.getOne(wrapper);

            if (user == null) {
                user = new User();
                user.setOpenid(openid);
                user.setNickName(nickName != null ? nickName : "");
                user.setAvatarUrl(avatarUrl != null ? avatarUrl : "");
                user.setGender(gender != null ? gender : 0);
                user.setIpAddress(IpUtils.getIpAddr(request));
                user.setCreateTime(new Date());
                userService.save(user);
                logger.info("新用户注册成功，openid: {}", openid);
            } else {
                user.setNickName(nickName != null ? nickName : user.getNickName());
                user.setAvatarUrl(avatarUrl != null ? avatarUrl : user.getAvatarUrl());
                user.setGender(gender != null ? gender : user.getGender());
                user.setIpAddress(IpUtils.getIpAddr(request));
                userService.updateById(user);
                logger.info("老用户登录成功，openid: {}", openid);
            }

            String token = JwtUtils.createToken(user.getId(), openid);
            redisUtils.setCacheObject(Constants.TOKEN_KEY + token, token, 7, TimeUnit.DAYS);

            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("token", token);
            resultMap.put("user", user);
            return Result.success(resultMap);
        } catch (Exception e) {
            logger.error("微信登录失败", e);
            return Result.failure(HttpCodeEnum.SYSTEM_ERROR);
        }
    }
}
