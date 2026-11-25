package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.PageResult;
import com.lvpai.common.Result;
import com.lvpai.entity.LicenseOrder;
import com.lvpai.entity.LicenseType;
import com.lvpai.service.LicenseService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 授权设置、下单、支付、授权书（需求 5.3）。
 *
 * <p>POST /api/license                  设置授权（摄影师）
 * POST /api/license/order              购买授权（商用客户）
 * GET  /api/license/cert/{orderNo}     下载授权书（HTML，可直接打印为 PDF）
 */
@RestController
@RequestMapping("/api")
public class LicenseController {

    @Resource
    private LicenseService licenseService;

    @PostMapping("/license")
    @OpLog(module = "授权定价", action = "设置授权价格")
    public Result<Long> setPricing(@RequestBody Map<String, Object> body) {
        return Result.ok(licenseService.setPricing(body));
    }

    @GetMapping("/license/artwork/{artworkId}")
    public Result<List<LicenseType>> byArtwork(@PathVariable Long artworkId) {
        return Result.ok(licenseService.byArtwork(artworkId));
    }

    @PutMapping("/license/{id}/status")
    @OpLog(module = "授权定价", action = "上架或下架授权")
    public Result<Void> status(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer st = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        licenseService.updateStatus(id, st);
        return Result.ok();
    }

    @PostMapping("/license/order")
    @OpLog(module = "授权交易", action = "购买授权")
    public Result<Map<String, Object>> order(@RequestBody Map<String, Object> body) {
        return Result.ok(licenseService.order(body));
    }

    /** 授权书：text/html，浏览器打开可直接打印为 PDF */
    @GetMapping(value = "/license/cert/{orderNo}", produces = MediaType.TEXT_HTML_VALUE)
    public String cert(@PathVariable String orderNo) {
        Map<String, Object> data = licenseService.issueCert(orderNo);
        return String.valueOf(data.get("html"));
    }

    /** 授权书数据（前端详情页渲染用） */
    @GetMapping("/license/detail/{orderNo}")
    public Result<LicenseOrder> detail(@PathVariable String orderNo) {
        return Result.ok(licenseService.detail(orderNo));
    }
}
