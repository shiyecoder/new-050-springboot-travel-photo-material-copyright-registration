package com.lvpai.controller;

import com.lvpai.common.OpLog;
import com.lvpai.common.Result;
import com.lvpai.common.TokenBlacklist;
import com.lvpai.common.JwtUtil;
import com.lvpai.entity.SysMenu;
import com.lvpai.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 登录、登出、资料、密码、注册、菜单 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @Resource
    private TokenBlacklist blacklist;

    @Resource
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        return Result.ok(authService.login(str(body.get("username")), str(body.get("password"))));
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody Map<String, Object> body) {
        authService.register(body);
        return Result.ok();
    }

    /** 登出：令牌加入黑名单（需求 5.2） */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            blacklist.revoke(token, jwtUtil.ttlSeconds(token));
        }
        return Result.ok();
    }

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        return Result.ok(authService.profile());
    }

    @PutMapping("/profile")
    @OpLog(module = "个人中心", action = "修改个人资料")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> body) {
        authService.updateProfile(body);
        return Result.ok();
    }

    @PutMapping("/password")
    @OpLog(module = "个人中心", action = "修改密码")
    public Result<Void> password(@RequestBody Map<String, Object> body) {
        authService.changePassword(str(body.get("oldPassword")), str(body.get("newPassword")));
        return Result.ok();
    }

    @GetMapping("/menus")
    public Result<List<SysMenu>> menus() {
        return Result.ok(authService.menus());
    }

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> m = new HashMap<>();
        m.put("status", "up");
        m.put("app", "lvpai-copyright");
        return Result.ok(m);
    }

    private String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }
}
