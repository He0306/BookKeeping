package com.hc.controller;

import com.hc.common.lang.Result;
import com.hc.entity.User;
import com.hc.service.IUserService;
import com.hc.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "用户接口")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    IUserService userService;

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/info")
    public Result getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        User user = userService.getById(userId);
        return Result.success(user);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/update")
    public Result updateUser(@RequestBody User user) {
        Long userId = SecurityUtils.getUserId();
        user.setId(userId);
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "根据用户ID获取用户信息")
    @GetMapping("/{id}")
    public Result getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setOpenid(null);
        }
        return Result.success(user);
    }
}
