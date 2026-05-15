package com.hc.controller;

import com.hc.common.lang.Result;
import com.hc.service.impl.UploadServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: 何超
 * @date: 2023-07-05 09:46
 * @description: 图片上传接口
 */
@RestController
@Tag(name = "图片上传接口")
public class UploadController {

    @Autowired
    UploadServiceImpl uploadService;

    @Operation(summary = "图片上传")
    @PostMapping("/upload")
    public Result upload(MultipartFile img) {
        String url = uploadService.upload(img);
        return Result.success(url);
    }
}
