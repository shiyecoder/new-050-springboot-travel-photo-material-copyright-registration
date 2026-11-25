package com.lvpai.common;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登出令牌黑名单（需求 5.2：logout 将令牌加入黑名单）。
 * 文档用 Redis 实现；单机部署用带过期时间的本地 Map 等价替代，读取时惰性清理。
 */
@Component
public class TokenBlacklist {

    private final Map<String, Long> revoked = new ConcurrentHashMap<>();

    public void revoke(String token, long ttlSeconds) {
        revoked.put(token, System.currentTimeMillis() + ttlSeconds * 1000);
    }

    public boolean contains(String token) {
        Long exp = revoked.get(token);
        if (exp == null) {
            return false;
        }
        if (exp < System.currentTimeMillis()) {
            revoked.remove(token);
            return false;
        }
        return true;
    }
}
