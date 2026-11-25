package com.lvpai.controller;

import com.lvpai.common.Result;
import com.lvpai.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/** 商用客户首页：授权统计与推荐作品 */
@RestController
@RequestMapping("/api/client")
public class ClientController {

    @Resource
    private StatService statService;

    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        return Result.ok(statService.clientHome());
    }
}
