package com.hc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hc.common.lang.Result;
import com.hc.entity.BookUser;
import com.hc.entity.User;
import com.hc.service.IBookUserService;
import com.hc.service.IUserService;
import com.hc.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bookUser")
@Tag(name = "账本成员接口")
public class BookUserController {

    private static final Logger logger = LoggerFactory.getLogger(BookUserController.class);

    @Autowired
    IBookUserService bookUserService;

    @Autowired
    IUserService userService;

    @Operation(summary = "获取账本成员列表")
    @GetMapping("/list")
    public Result list(@RequestParam Long bookId) {
        LambdaQueryWrapper<BookUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookUser::getBookId, bookId);
        wrapper.eq(BookUser::getAuditStatus, "1");
        List<BookUser> bookUsers = bookUserService.list(wrapper);

        List<Long> userIds = bookUsers.stream().map(BookUser::getUserId).collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Result.success(java.util.Collections.emptyList());
        }
        List<User> users = userService.listByIds(userIds);
        users.forEach(u -> u.setOpenid(null));
        return Result.success(users);
    }

    @Operation(summary = "加入账本")
    @PostMapping("/join")
    public Result join(@RequestParam Long bookId) {
        Long userId = SecurityUtils.getUserId();

        LambdaQueryWrapper<BookUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookUser::getBookId, bookId);
        wrapper.eq(BookUser::getUserId, userId);
        BookUser exist = bookUserService.getOne(wrapper);
        if (exist != null) {
            return Result.failure(400, "已加入该账本");
        }

        BookUser bookUser = new BookUser();
        bookUser.setBookId(bookId);
        bookUser.setUserId(userId);
        bookUser.setAuditStatus("1");
        bookUser.setAuth(0L);
        bookUser.setCreateTime(new Date());
        bookUserService.save(bookUser);
        return Result.success();
    }

    @Operation(summary = "退出账本")
    @DeleteMapping("/quit")
    public Result quit(@RequestParam Long bookId) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<BookUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookUser::getBookId, bookId);
        wrapper.eq(BookUser::getUserId, userId);
        bookUserService.remove(wrapper);
        return Result.success();
    }
}

