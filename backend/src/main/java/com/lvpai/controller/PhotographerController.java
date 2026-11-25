package com.lvpai.controller;

import com.lvpai.common.Result;
import com.lvpai.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/** 摄影师工作台：作品、待办、当月收益聚合（前端一次请求渲染首页） */
@RestController
@RequestMapping("/api/photographer")
public class PhotographerController {

    @Resource
    private StatService statService;

    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        return Result.ok(statService.photographerHome());
    }
}
