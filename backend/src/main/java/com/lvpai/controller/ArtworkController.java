package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.PageResult;
import com.lvpai.common.Result;
import com.lvpai.entity.Artwork;
import com.lvpai.service.ArtworkService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 版权登记与作品检索（需求 5.3）。
 *
 * <p>POST /api/artwork            上传登记（摄影师）
 * PUT  /api/artwork/{id}/audit   审核登记（平台运营）
 * GET  /api/artwork/search       作品检索（按城市 / 风格 / 用途）
 * GET  /api/artwork/{id}         作品详情 + 三档授权
 */
@RestController
@RequestMapping("/api/artwork")
public class ArtworkController {

    @Resource
    private ArtworkService artworkService;

    @PostMapping
    @OpLog(module = "版权登记", action = "提交作品登记")
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        return Result.ok(artworkService.create(body));
    }

    @GetMapping("/search")
    public Result<PageResult<Artwork>> search(@RequestParam(required = false) Integer page,
                                              @RequestParam(required = false) Integer size,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String city,
                                              @RequestParam(required = false) String style,
                                              @RequestParam(required = false) Integer usageType,
                                              @RequestParam(required = false) Integer status) {
        return Result.ok(artworkService.search(page, size, keyword, city, style, usageType, status));
    }

    @GetMapping("/my")
    public Result<PageResult<Artwork>> my(@RequestParam(required = false) Integer page,
                                          @RequestParam(required = false) Integer size,
                                          @RequestParam(required = false) Integer status,
                                          @RequestParam(required = false) String keyword) {
        return Result.ok(artworkService.my(page, size, status, keyword));
    }

    @GetMapping("/my-licenses")
    public Result<List<Map<String, Object>>> myLicenses() {
        return Result.ok(artworkService.myLicenses());
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(artworkService.detail(id));
    }

    @PutMapping("/{id}")
    @OpLog(module = "版权登记", action = "修改作品信息")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        artworkService.update(id, body);
        return Result.ok();
    }

    /** 审核：pass=true 通过，false 驳回并记录原因 */
    @PutMapping("/{id}/audit")
    @OpLog(module = "版权登记", action = "审核登记")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean pass = body.get("pass") != null && Boolean.parseBoolean(String.valueOf(body.get("pass")));
        String reason = body.get("reason") == null ? null : String.valueOf(body.get("reason"));
        artworkService.audit(id, pass, reason);
        return Result.ok();
    }

    @PutMapping("/{id}/offline")
    @OpLog(module = "版权登记", action = "下架作品")
    public Result<Void> offline(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        String reason = body == null || body.get("reason") == null ? null : String.valueOf(body.get("reason"));
        artworkService.offline(id, reason);
        return Result.ok();
    }
}
