package com.hc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hc.common.lang.Result;
import com.hc.entity.Message;
import com.hc.service.IMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/message")
@Tag(name = "消息接口")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    IMessageService messageService;

    @Operation(summary = "根据类型获取消息列表")
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) Long type) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getStatus, "1");
        if (type != null) {
            wrapper.eq(Message::getType, type);
        }
        wrapper.orderByAsc(Message::getId);
        List<Message> list = messageService.list(wrapper);
        return Result.success(list);
    }
}

