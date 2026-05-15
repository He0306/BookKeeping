package com.hc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hc.common.lang.Result;
import com.hc.entity.BookMoney;
import com.hc.service.IBookMoneyService;
import com.hc.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/bookMoney")
@Tag(name = "记账接口")
public class BookMoneyController {

    private static final Logger logger = LoggerFactory.getLogger(BookMoneyController.class);

    @Autowired
    IBookMoneyService bookMoneyService;

    @Operation(summary = "添加记账记录")
    @PostMapping("/add")
    public Result add(@RequestBody BookMoney bookMoney) {
        Long userId = SecurityUtils.getUserId();
        bookMoney.setCreateBy(userId);
        bookMoney.setCreateTime(new Date());
        bookMoney.setStatus("1");
        if (bookMoney.getBookTime() == null) {
            bookMoney.setBookTime(new Date());
        }
        bookMoneyService.save(bookMoney);
        return Result.success(bookMoney);
    }

    @Operation(summary = "更新记账记录")
    @PutMapping("/update")
    public Result update(@RequestBody BookMoney bookMoney) {
        Long userId = SecurityUtils.getUserId();
        bookMoney.setUpdateBy(userId);
        bookMoney.setUpdateTime(new Date());
        bookMoneyService.updateById(bookMoney);
        return Result.success();
    }

    @Operation(summary = "删除记账记录")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        BookMoney bookMoney = bookMoneyService.getById(id);
        if (bookMoney != null) {
            bookMoney.setStatus("0");
            bookMoneyService.updateById(bookMoney);
        }
        return Result.success();
    }

    @Operation(summary = "获取记账记录详情")
    @GetMapping("/{id}")
    public Result getDetail(@PathVariable Long id) {
        BookMoney bookMoney = bookMoneyService.getById(id);
        return Result.success(bookMoney);
    }

    @Operation(summary = "分页查询账本记账记录")
    @GetMapping("/page")
    public Result page(@RequestParam Long bookId,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "20") Integer pageSize,
                       @RequestParam(required = false) Integer type,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<BookMoney> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookMoney::getBookId, bookId);
        wrapper.eq(BookMoney::getStatus, "1");
        if (type != null) {
            wrapper.eq(BookMoney::getType, type);
        }
        if (categoryId != null) {
            wrapper.eq(BookMoney::getCategoryId, categoryId);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(BookMoney::getBookTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(BookMoney::getBookTime, endDate + " 23:59:59");
        }
        wrapper.orderByDesc(BookMoney::getBookTime);

        Page<BookMoney> page = new Page<>(pageNum, pageSize);
        Page<BookMoney> result = bookMoneyService.page(page, wrapper);
        return Result.success(result);
    }

    @Operation(summary = "获取月度统计")
    @GetMapping("/monthlyStats")
    public Result monthlyStats(@RequestParam Long bookId,
                               @RequestParam String yearMonth) {
        String startDate = yearMonth + "-01 00:00:00";
        String endDate = yearMonth + "-31 23:59:59";

        LambdaQueryWrapper<BookMoney> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookMoney::getBookId, bookId);
        wrapper.eq(BookMoney::getStatus, "1");
        wrapper.ge(BookMoney::getBookTime, startDate);
        wrapper.le(BookMoney::getBookTime, endDate);
        List<BookMoney> list = bookMoneyService.list(wrapper);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        Map<String, BigDecimal> categoryStats = new HashMap<>();

        for (BookMoney item : list) {
            BigDecimal money = item.getMoney() != null ? item.getMoney() : BigDecimal.ZERO;
            if (item.getType() == 0) {
                totalIncome = totalIncome.add(money);
            } else {
                totalExpense = totalExpense.add(money);
            }
            String categoryName = item.getCategoryName();
            categoryStats.merge(categoryName, money, BigDecimal::add);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("totalExpense", totalExpense);
        result.put("balance", totalIncome.subtract(totalExpense));
        result.put("categoryStats", categoryStats);
        result.put("recordCount", list.size());
        return Result.success(result);
    }

    @Operation(summary = "获取分类统计（按时间范围）")
    @GetMapping("/categoryStats")
    public Result categoryStats(@RequestParam Long bookId,
                                @RequestParam(required = false) String startDate,
                                @RequestParam(required = false) String endDate,
                                @RequestParam(required = false) Integer type) {
        LambdaQueryWrapper<BookMoney> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookMoney::getBookId, bookId);
        wrapper.eq(BookMoney::getStatus, "1");
        if (type != null) {
            wrapper.eq(BookMoney::getType, type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(BookMoney::getBookTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(BookMoney::getBookTime, endDate + " 23:59:59");
        }
        List<BookMoney> list = bookMoneyService.list(wrapper);

        Map<Long, Map<String, Object>> statsMap = new LinkedHashMap<>();
        for (BookMoney item : list) {
            Long categoryId = item.getCategoryId();
            statsMap.computeIfAbsent(categoryId, k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("categoryId", categoryId);
                m.put("categoryName", item.getCategoryName());
                m.put("total", BigDecimal.ZERO);
                m.put("count", 0);
                return m;
            });
            Map<String, Object> stat = statsMap.get(categoryId);
            BigDecimal currentTotal = (BigDecimal) stat.get("total");
            stat.put("total", currentTotal.add(item.getMoney() != null ? item.getMoney() : BigDecimal.ZERO));
            stat.put("count", (Integer) stat.get("count") + 1);
        }

        return Result.success(new ArrayList<>(statsMap.values()));
    }
}

