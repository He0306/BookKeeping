package com.hc.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hc.common.lang.Result;
import com.hc.entity.Book;
import com.hc.entity.BookUser;
import com.hc.service.IBookService;
import com.hc.service.IBookUserService;
import com.hc.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/book")
@Tag(name = "账本接口")
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    @Autowired
    IBookService bookService;

    @Autowired
    IBookUserService bookUserService;

    @Operation(summary = "创建账本")
    @PostMapping("/create")
    public Result createBook(@RequestBody Book book) {
        Long userId = SecurityUtils.getUserId();
        book.setCreateBy(userId);
        book.setCreateTime(new Date());
        book.setStatus(String.valueOf(1));
        bookService.save(book);

        BookUser bookUser = new BookUser();
        bookUser.setBookId(book.getId());
        bookUser.setUserId(userId);
        bookUser.setDefaultBook(1L);
        bookUser.setAuth(2L);
        bookUser.setAuditStatus("1");
        bookUser.setCreateTime(new Date());
        bookUserService.save(bookUser);

        return Result.success(book);
    }

    @Operation(summary = "获取我的账本列表")
    @GetMapping("/myList")
    public Result myBookList() {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<BookUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookUser::getUserId, userId);
        wrapper.eq(BookUser::getAuditStatus, 1);
        List<BookUser> bookUsers = bookUserService.list(wrapper);

        List<Long> bookIds = bookUsers.stream().map(BookUser::getBookId).collect(java.util.stream.Collectors.toList());
        if (bookIds.isEmpty()) {
            return Result.success(java.util.Collections.emptyList());
        }
        List<Book> books = bookService.listByIds(bookIds);
        return Result.success(books);
    }

    @Operation(summary = "获取账本详情")
    @GetMapping("/{id}")
    public Result getBookDetail(@PathVariable Long id) {
        Book book = bookService.getById(id);
        return Result.success(book);
    }

    @Operation(summary = "更新账本信息")
    @PutMapping("/update")
    public Result updateBook(@RequestBody Book book) {
        Long userId = SecurityUtils.getUserId();
        book.setUpdateBy(userId);
        book.setUpdateTime(new Date());
        bookService.updateById(book);
        return Result.success();
    }

    @Operation(summary = "删除账本")
    @DeleteMapping("/{id}")
    public Result deleteBook(@PathVariable Long id) {
        Book book = bookService.getById(id);
        if (book != null) {
            book.setStatus(String.valueOf(0));
            bookService.updateById(book);
        }
        return Result.success();
    }

    @Operation(summary = "搜索公开账本")
    @GetMapping("/search")
    public Result searchBook(@RequestParam String keyword) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Book::getBookName, keyword);
        wrapper.eq(Book::getShowSearch, 1);
        wrapper.eq(Book::getStatus, 1);
        List<Book> books = bookService.list(wrapper);
        return Result.success(books);
    }
}

