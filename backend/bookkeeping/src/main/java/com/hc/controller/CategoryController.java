package com.hc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hc.common.lang.Result;
import com.hc.entity.Category;
import com.hc.service.ICategoryService;
import com.hc.util.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/category")
@Api(tags = "分类接口")
public class CategoryController {

    @Autowired
    ICategoryService categoryService;

    @ApiOperation(value = "获取账本分类列表")
    @GetMapping("/list")
    public Result list(@RequestParam Long bookId, @RequestParam(required = false) Integer type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getBookId, bookId);
        wrapper.eq(Category::getStatus, "1");
        if (type != null) {
            wrapper.eq(Category::getType, String.valueOf(type));
        }
        wrapper.orderByAsc(Category::getId);
        List<Category> list = categoryService.list(wrapper);
        return Result.success(list);
    }

    @ApiOperation(value = "添加分类")
    @PostMapping("/add")
    public Result add(@RequestBody Category category) {
        Long userId = SecurityUtils.getUserId();
        category.setCreateBy(userId);
        category.setCreateTime(new Date());
        category.setStatus("1");
        categoryService.save(category);
        return Result.success(category);
    }

    @ApiOperation(value = "更新分类")
    @PutMapping("/update")
    public Result update(@RequestBody Category category) {
        Long userId = SecurityUtils.getUserId();
        category.setUpdateBy(userId);
        category.setUpdateTime(new Date());
        categoryService.updateById(category);
        return Result.success();
    }

    @ApiOperation(value = "删除分类")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        if (category != null) {
            category.setStatus("0");
            categoryService.updateById(category);
        }
        return Result.success();
    }
}

