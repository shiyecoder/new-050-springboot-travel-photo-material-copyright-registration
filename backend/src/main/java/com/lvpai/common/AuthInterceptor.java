package com.lvpai.common;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 鉴权拦截器：
 * 1) 解析 Authorization: Bearer &lt;token&gt;，校验黑名单后写入 LoginUser；
 * 2) 按路径前缀校验角色：未登录 401，角色不符 403（需求 5.1）。
 *
 * <p>前缀约定（对应需求 1.3 的三个角色）：
 * <ul>
 *   <li>{@code /api/ops/**} 平台运营（登记审核、投诉处理、结算、系统管理）</li>
 *   <li>{@code /api/photographer/**} 摄影师（上传登记、定价、我的收益）</li>
 *   <li>{@code /api/client/**} 商用客户（作品库检索、下单、我的授权）</li>
 * </ul>
 * 共享前缀（/api/artwork、/api/license、/api/order、/api/infringe、/api/stat）
 * 由 Service 层 Guard 做归属与角色校验。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private TokenBlacklist blacklist;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            write(response, 401, "未登录或登录已过期");
            return false;
        }
        String raw = token.substring(7);
        if (blacklist.contains(raw)) {
            write(response, 401, "登录已退出，请重新登录");
            return false;
        }
        LoginUser user;
        try {
            Claims c = jwtUtil.parse(raw);
            user = new LoginUser();
            user.setUserId(Long.valueOf(c.getSubject()));
            user.setUsername((String) c.get("username"));
            user.setRealName((String) c.get("realName"));
            user.setRoleCode((String) c.get("role"));
            LoginUser.set(user);
        } catch (Exception e) {
            write(response, 401, "登录令牌无效，请重新登录");
            return false;
        }

        String role = user.getRoleCode();
        if (uri.startsWith("/api/ops/") && !"OPERATOR".equals(role)) {
            return deny(response, "无权限访问平台运营接口");
        }
        if (uri.startsWith("/api/photographer/") && !"PHOTOGRAPHER".equals(role)) {
            return deny(response, "无权限访问摄影师工作台接口");
        }
        if (uri.startsWith("/api/client/") && !"CLIENT".equals(role)) {
            return deny(response, "无权限访问商用客户接口");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUser.clear();
    }

    private boolean deny(HttpServletResponse response, String msg) throws IOException {
        write(response, 403, msg);
        return false;
    }

    private void write(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + msg + "\",\"data\":null}");
    }
}
