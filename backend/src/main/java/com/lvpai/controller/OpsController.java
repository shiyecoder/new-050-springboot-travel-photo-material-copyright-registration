package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.PageResult;
import com.lvpai.common.Result;
import com.lvpai.entity.SysMenu;
import com.lvpai.entity.SysNotice;
import com.lvpai.entity.SysOperationLog;
import com.lvpai.entity.SysRole;
import com.lvpai.entity.SysUser;
import com.lvpai.service.OpsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 平台运营后台：用户、角色、菜单、公告、日志（需求 3 / 8）。
 * 路径前缀 /api/ops/** 由 AuthInterceptor 限制为 OPERATOR。
 */
@RestController
@RequestMapping("/api/ops")
public class OpsController {

    @Resource
    private OpsService opsService;

    /* ---------------- 用户 ---------------- */

    @GetMapping("/users")
    public Result<PageResult<SysUser>> users(@RequestParam(required = false) Integer page,
                                             @RequestParam(required = false) Integer size,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String roleCode,
                                             @RequestParam(required = false) Integer status) {
        return Result.ok(opsService.users(page, size, keyword, roleCode, status));
    }

    @PostMapping("/users")
    @OpLog(module = "用户管理", action = "新增或编辑用户")
    public Result<Long> saveUser(@RequestBody Map<String, Object> body) {
        return Result.ok(opsService.saveUser(body));
    }

    @PutMapping("/users/{id}/status")
    @OpLog(module = "用户管理", action = "启用或禁用用户")
    public Result<Void> userStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer st = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        opsService.userStatus(id, st);
        return Result.ok();
    }

    @PutMapping("/users/{id}/reset-password")
    @OpLog(module = "用户管理", action = "重置用户密码")
    public Result<Void> resetPassword(@PathVariable Long id) {
        opsService.resetPassword(id);
        return Result.ok();
    }

    /* ---------------- 角色与菜单 ---------------- */

    @GetMapping("/roles")
    public Result<List<SysRole>> roles() {
        return Result.ok(opsService.roles());
    }

    @PutMapping("/roles")
    @OpLog(module = "角色权限", action = "保存角色")
    public Result<Void> saveRole(@RequestBody Map<String, Object> body) {
        opsService.saveRole(body);
        return Result.ok();
    }

    @GetMapping("/roles/{id}/menus")
    public Result<Map<String, Object>> roleMenus(@PathVariable Long id) {
        return Result.ok(opsService.roleMenus(id));
    }

    @PutMapping("/roles/{id}/menus")
    @OpLog(module = "角色权限", action = "为角色分配菜单")
    public Result<Void> saveRoleMenus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Object raw = body.get("menuIds");
        List<Long> ids = new java.util.ArrayList<>();
        if (raw instanceof List) {
            for (Object o : (List<?>) raw) {
                ids.add(Long.valueOf(String.valueOf(o)));
            }
        }
        opsService.saveRoleMenus(id, ids);
        return Result.ok();
    }

    @GetMapping("/menus")
    public Result<List<SysMenu>> menus() {
        return Result.ok(opsService.menus());
    }

    @PutMapping("/menus")
    @OpLog(module = "菜单管理", action = "保存菜单")
    public Result<Void> saveMenu(@RequestBody Map<String, Object> body) {
        opsService.saveMenu(body);
        return Result.ok();
    }

    /* ---------------- 公告 ---------------- */

    @GetMapping("/notices")
    public Result<PageResult<SysNotice>> notices(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword) {
        return Result.ok(opsService.notices(page, size, status, keyword));
    }

    @PostMapping("/notices")
    @OpLog(module = "公告管理", action = "保存公告")
    public Result<Void> saveNotice(@RequestBody Map<String, Object> body) {
        opsService.saveNotice(body);
        return Result.ok();
    }

    @DeleteMapping("/notices/{id}")
    @OpLog(module = "公告管理", action = "删除公告")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        opsService.deleteNotice(id);
        return Result.ok();
    }

    /* ---------------- 日志 ---------------- */

    @GetMapping("/logs")
    public Result<PageResult<SysOperationLog>> logs(@RequestParam(required = false) Integer page,
                                                    @RequestParam(required = false) Integer size,
                                                    @RequestParam(required = false) String keyword) {
        return Result.ok(opsService.logs(page, size, keyword));
    }
}
