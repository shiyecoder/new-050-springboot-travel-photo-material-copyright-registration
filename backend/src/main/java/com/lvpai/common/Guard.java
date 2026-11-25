package com.lvpai.common;

import java.util.Arrays;

/**
 * 角色守卫 / 归属守卫。
 *
 * <p>共享接口（/api/artwork、/api/license、/api/order、/api/infringe）多角色都会访问，
 * 前缀无法区分角色，在 Service 层显式校验，避免「改别人的作品」「替别人下单」这类越权。
 */
public final class Guard {

    public static final String OPS = "OPERATOR";
    public static final String PHOTO = "PHOTOGRAPHER";
    public static final String CLIENT = "CLIENT";

    private Guard() {
    }

    /** 任一角色命中即通过 */
    public static void require(String... roles) {
        String current = LoginUser.role();
        if (current == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        if (Arrays.asList(roles).contains(current)) {
            return;
        }
        throw new BizException(403, "当前角色无权执行该操作");
    }

    public static boolean is(String role) {
        return role.equals(LoginUser.role());
    }

    /** 数据归属：平台运营可按职责操作全部数据，其余角色只能操作本人的数据 */
    public static void owned(Long ownerId) {
        if (OPS.equals(LoginUser.role())) {
            return;
        }
        if (ownerId == null || !ownerId.equals(LoginUser.id())) {
            throw new BizException(403, "只能操作本人创建的数据");
        }
    }

    /** 需求 3.1：只有摄影师本人可以登记与定价自己的作品 */
    public static void photographerSelf(Long photographerId) {
        if (!PHOTO.equals(LoginUser.role())) {
            throw new BizException(403, "只有摄影师可以执行该操作");
        }
        owned(photographerId);
    }
}
