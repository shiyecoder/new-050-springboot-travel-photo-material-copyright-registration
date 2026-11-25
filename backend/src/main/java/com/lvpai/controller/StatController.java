package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.PageResult;
import com.lvpai.common.Result;
import com.lvpai.entity.Settlement;
import com.lvpai.service.StatService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 统计与结算（需求 5.3 GET /api/stat/settlement）。
 * 三个角色的工作台数据也在这里聚合，避免前端拼多次请求。
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    @Resource
    private StatService statService;

    /** 分成结算明细：运营看全部，摄影师看本人 */
    @GetMapping("/settlement")
    public Result<PageResult<Settlement>> settlement(@RequestParam(required = false) Integer page,
                                                     @RequestParam(required = false) Integer size,
                                                     @RequestParam(required = false) String month) {
        return Result.ok(statService.settlements(page, size, month));
    }

    @PostMapping("/settlement/generate")
    @OpLog(module = "分成结算", action = "生成月度结算单")
    public Result<Map<String, Object>> generate(@RequestBody(required = false) Map<String, Object> body) {
        String month = body == null || body.get("month") == null ? null : String.valueOf(body.get("month"));
        return Result.ok(statService.generateSettlement(month));
    }

    @GetMapping("/ops")
    public Result<Map<String, Object>> ops() {
        return Result.ok(statService.opsOverview());
    }

    @GetMapping("/photographer")
    public Result<Map<String, Object>> photographer() {
        return Result.ok(statService.photographerHome());
    }

    @GetMapping("/client")
    public Result<Map<String, Object>> client() {
        return Result.ok(statService.clientHome());
    }
}
