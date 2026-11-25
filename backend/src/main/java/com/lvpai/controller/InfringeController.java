package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.PageResult;
import com.lvpai.common.Result;
import com.lvpai.entity.InfringeReport;
import com.lvpai.service.InfringeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/** 侵权投诉：提交、我的投诉、运营列表与处理（需求 3.3） */
@RestController
@RequestMapping("/api/infringe")
public class InfringeController {

    @Resource
    private InfringeService infringeService;

    @PostMapping
    @OpLog(module = "侵权投诉", action = "提交侵权投诉")
    public Result<Map<String, Object>> submit(@RequestBody Map<String, Object> body) {
        return Result.ok(infringeService.submit(body));
    }

    @GetMapping("/my")
    public Result<PageResult<InfringeReport>> my(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword) {
        return Result.ok(infringeService.my(page, size, status, keyword));
    }

    @GetMapping("/list")
    public Result<PageResult<InfringeReport>> list(@RequestParam(required = false) Integer page,
                                                   @RequestParam(required = false) Integer size,
                                                   @RequestParam(required = false) Integer status,
                                                   @RequestParam(required = false) String keyword) {
        return Result.ok(infringeService.list(page, size, status, keyword));
    }

    @PutMapping("/{id}/handle")
    @OpLog(module = "侵权投诉", action = "处理侵权投诉")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer st = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        String note = body.get("handleNote") == null ? null : String.valueOf(body.get("handleNote"));
        infringeService.handle(id, st, note);
        return Result.ok();
    }
}
