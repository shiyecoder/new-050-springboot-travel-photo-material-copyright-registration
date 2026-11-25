package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.PageResult;
import com.lvpai.common.Result;
import com.lvpai.entity.LicenseOrder;
import com.lvpai.service.LicenseService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/** 授权订单：支付、我的授权、授权销售、运营总表 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private LicenseService licenseService;

    @PostMapping("/{orderNo}/pay")
    @OpLog(module = "授权交易", action = "支付授权订单")
    public Result<Map<String, Object>> pay(@PathVariable String orderNo) {
        return Result.ok(licenseService.pay(orderNo));
    }

    @GetMapping("/my")
    public Result<PageResult<LicenseOrder>> my(@RequestParam(required = false) Integer page,
                                               @RequestParam(required = false) Integer size,
                                               @RequestParam(required = false) Integer status,
                                               @RequestParam(required = false) String keyword) {
        return Result.ok(licenseService.myOrders(page, size, status, keyword));
    }

    @GetMapping("/sales")
    public Result<PageResult<LicenseOrder>> sales(@RequestParam(required = false) Integer page,
                                                  @RequestParam(required = false) Integer size,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String keyword) {
        return Result.ok(licenseService.sales(page, size, status, keyword));
    }

    @GetMapping("/list")
    public Result<PageResult<LicenseOrder>> list(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) Integer usageType,
                                                 @RequestParam(required = false) String keyword) {
        return Result.ok(licenseService.allOrders(page, size, status, usageType, keyword));
    }

    @GetMapping("/{orderNo}")
    public Result<LicenseOrder> detail(@PathVariable String orderNo) {
        return Result.ok(licenseService.detail(orderNo));
    }
}
