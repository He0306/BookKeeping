package com.hc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hc.common.lang.Result;
import com.hc.entity.CategoryBase;
import com.hc.service.ICategoryBaseService;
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
@RequestMapping("/categoryBase")
@Tag(name = "默认分类库接口")
public class CategoryBaseController {

    private static final Logger logger = LoggerFactory.getLogger(CategoryBaseController.class);

    @Autowired
    ICategoryBaseService categoryBaseService;

    @Operation(summary = "获取默认分类列表")
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) Integer type) {
        LambdaQueryWrapper<CategoryBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryBase::getStatus, "1");
        if (type != null) {
            wrapper.eq(CategoryBase::getType, String.valueOf(type));
        }
        wrapper.orderByAsc(CategoryBase::getId);
        List<CategoryBase> list = categoryBaseService.list(wrapper);
        return Result.success(list);
    }
}

