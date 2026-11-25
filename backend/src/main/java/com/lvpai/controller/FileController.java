package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.Result;
import com.lvpai.service.FileService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Map;

/** 通用文件上传：/api/file/upload */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Resource
    private FileService fileService;

    @PostMapping("/upload")
    @OpLog(module = "文件", action = "上传文件")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(value = "bizType", required = false) String bizType) {
        return Result.ok(fileService.upload(file, bizType));
    }
}
