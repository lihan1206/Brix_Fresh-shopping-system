package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.utils.FileUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Api(tags = "文件上传")
@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    private final FileUtils fileUtils;

    public FileUploadController(FileUtils fileUtils) {
        this.fileUtils = fileUtils;
    }

    @ApiOperation("上传图片")
    @PostMapping("/image")
    public R<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileUtils.uploadImage(file);
        return R.ok(url);
    }
}
