package com.lvpai.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvpai.entity.Artwork;
import com.lvpai.entity.InfringeReport;
import com.lvpai.entity.LicenseOrder;
import com.lvpai.entity.Settlement;
import com.lvpai.entity.SysOperationLog;
import com.lvpai.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 复杂查询集中在这里（多表联查、聚合统计）。
 *
 * <p>约定：
 * <ul>
 *   <li>全部带 {@code deleted = 0}，逻辑删除不由自定义 SQL 自动拼接；</li>
 *   <li>列别名统一 camelCase，与实体非落库字段对应；</li>
 *   <li>分页由 MyBatis-Plus 分页插件改写 SQL，size 上限 100。</li>
 * </ul>
 */
public interface QueryMapper {

    /* ----------------------------- 作品 ----------------------------- */

    @Select("<script>"
            + "SELECT a.*, u.real_name AS photographerName, "
            + "  (SELECT MIN(l.price) FROM license_type l WHERE l.artwork_id = a.id AND l.status = 1 AND l.deleted = 0) AS minPrice, "
            + "  (SELECT COUNT(*) FROM license_type l WHERE l.artwork_id = a.id AND l.status = 1 AND l.deleted = 0) AS licenseCount "
            + "FROM artwork a LEFT JOIN sys_user u ON u.id = a.photographer_id "
            + "WHERE a.deleted = 0 "
            + "<if test='keyword != null and keyword != \"\"'> AND (a.title LIKE CONCAT('%', #{keyword}, '%') OR a.city LIKE CONCAT('%', #{keyword}, '%') OR u.real_name LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "<if test='city != null and city != \"\"'> AND a.city LIKE CONCAT('%', #{city}, '%')</if>"
            + "<if test='style != null and style != \"\"'> AND a.style = #{style}</if>"
            + "<if test='usageType != null'> AND EXISTS (SELECT 1 FROM license_type l WHERE l.artwork_id = a.id AND l.usage_type = #{usageType} AND l.status = 1 AND l.deleted = 0)</if>"
            + "<if test='photographerId != null'> AND a.photographer_id = #{photographerId}</if>"
            + "<if test='status != null'> AND a.status = #{status}</if>"
            + "ORDER BY a.create_time DESC, a.id DESC"
            + "</script>")
    IPage<Artwork> artworkPage(Page<Artwork> page,
                               @Param("keyword") String keyword,
                               @Param("city") String city,
                               @Param("style") String style,
                               @Param("usageType") Integer usageType,
                               @Param("photographerId") Long photographerId,
                               @Param("status") Integer status);

    @Select("SELECT a.*, u.real_name AS photographerName "
            + "FROM artwork a LEFT JOIN sys_user u ON u.id = a.photographer_id "
            + "WHERE a.id = #{id} AND a.deleted = 0")
    Artwork artworkDetail(@Param("id") Long id);

    /* ----------------------------- 订单 ----------------------------- */

    @Select("<script>"
            + "SELECT o.*, a.title AS artworkTitle, a.artwork_no AS artworkNo, a.preview_url AS previewUrl, a.city AS city, "
            + "  b.real_name AS buyerName, p.real_name AS photographerName, l.usage_type AS usageType, l.period_months AS periodMonths "
            + "FROM license_order o "
            + "JOIN license_type l ON l.id = o.license_id "
            + "JOIN artwork a ON a.id = l.artwork_id "
            + "JOIN sys_user b ON b.id = o.buyer_id "
            + "JOIN sys_user p ON p.id = a.photographer_id "
            + "WHERE o.deleted = 0 "
            + "<if test='buyerId != null'> AND o.buyer_id = #{buyerId}</if>"
            + "<if test='photographerId != null'> AND a.photographer_id = #{photographerId}</if>"
            + "<if test='usageType != null'> AND l.usage_type = #{usageType}</if>"
            + "<if test='status != null'> AND o.status = #{status}</if>"
            + "<if test='keyword != null and keyword != \"\"'> AND (o.order_no LIKE CONCAT('%', #{keyword}, '%') OR a.title LIKE CONCAT('%', #{keyword}, '%') OR b.real_name LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "ORDER BY o.create_time DESC, o.id DESC"
            + "</script>")
    IPage<LicenseOrder> orderPage(Page<LicenseOrder> page,
                                  @Param("buyerId") Long buyerId,
                                  @Param("photographerId") Long photographerId,
                                  @Param("usageType") Integer usageType,
                                  @Param("status") Integer status,
                                  @Param("keyword") String keyword);

    @Select("SELECT o.*, a.title AS artworkTitle, a.artwork_no AS artworkNo, a.preview_url AS previewUrl, a.city AS city, "
            + "  b.real_name AS buyerName, p.real_name AS photographerName, l.usage_type AS usageType, l.period_months AS periodMonths "
            + "FROM license_order o "
            + "JOIN license_type l ON l.id = o.license_id "
            + "JOIN artwork a ON a.id = l.artwork_id "
            + "JOIN sys_user b ON b.id = o.buyer_id "
            + "JOIN sys_user p ON p.id = a.photographer_id "
            + "WHERE o.order_no = #{orderNo} AND o.deleted = 0")
    LicenseOrder orderByNo(@Param("orderNo") String orderNo);

    /* ----------------------------- 投诉 ----------------------------- */

    @Select("<script>"
            + "SELECT r.*, a.title AS artworkTitle, a.artwork_no AS artworkNo, a.preview_url AS previewUrl, "
            + "  a.file_hash AS registeredHash, u.real_name AS reporterName "
            + "FROM infringe_report r "
            + "JOIN artwork a ON a.id = r.artwork_id "
            + "JOIN sys_user u ON u.id = r.reporter_id "
            + "WHERE r.deleted = 0 "
            + "<if test='reporterId != null'> AND r.reporter_id = #{reporterId}</if>"
            + "<if test='status != null'> AND r.status = #{status}</if>"
            + "<if test='keyword != null and keyword != \"\"'> AND (r.report_no LIKE CONCAT('%', #{keyword}, '%') OR a.title LIKE CONCAT('%', #{keyword}, '%') OR r.url LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "ORDER BY r.create_time DESC, r.id DESC"
            + "</script>")
    IPage<InfringeReport> infringePage(Page<InfringeReport> page,
                                       @Param("reporterId") Long reporterId,
                                       @Param("status") Integer status,
                                       @Param("keyword") String keyword);

    /* ----------------------------- 结算 ----------------------------- */

    @Select("<script>"
            + "SELECT s.*, u.real_name AS photographerName FROM settlement s "
            + "JOIN sys_user u ON u.id = s.photographer_id "
            + "WHERE 1 = 1 "
            + "<if test='month != null and month != \"\"'> AND s.month = #{month}</if>"
            + "<if test='photographerId != null'> AND s.photographer_id = #{photographerId}</if>"
            + "ORDER BY s.month DESC, s.amount DESC"
            + "</script>")
    IPage<Settlement> settlementPage(Page<Settlement> page,
                                     @Param("month") String month,
                                     @Param("photographerId") Long photographerId);

    @Select("SELECT s.*, u.real_name AS photographerName FROM settlement s "
            + "JOIN sys_user u ON u.id = s.photographer_id "
            + "ORDER BY s.month DESC, s.amount DESC LIMIT 6")
    List<Settlement> settlementTop();

    /* ----------------------------- 用户 ----------------------------- */

    @Select("<script>"
            + "SELECT id, username, real_name AS realName, phone, avatar, role_code AS roleCode, city, intro, "
            + "  status, last_login_at AS lastLoginAt, create_time AS createTime FROM sys_user WHERE deleted = 0 "
            + "<if test='keyword != null and keyword != \"\"'> AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%') OR phone LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "<if test='roleCode != null and roleCode != \"\"'> AND role_code = #{roleCode}</if>"
            + "<if test='status != null'> AND status = #{status}</if>"
            + "ORDER BY id ASC"
            + "</script>")
    IPage<SysUser> userPage(Page<SysUser> page,
                            @Param("keyword") String keyword,
                            @Param("roleCode") String roleCode,
                            @Param("status") Integer status);

    /* ----------------------------- 操作日志 ----------------------------- */

    @Select("<script>"
            + "SELECT l.*, u.real_name AS operatorName FROM sys_operation_log l "
            + "LEFT JOIN sys_user u ON u.id = l.operator_id WHERE 1 = 1 "
            + "<if test='keyword != null and keyword != \"\"'> AND (l.action LIKE CONCAT('%', #{keyword}, '%') OR l.module LIKE CONCAT('%', #{keyword}, '%') OR l.request_uri LIKE CONCAT('%', #{keyword}, '%'))</if>"
            + "ORDER BY l.create_time DESC, l.id DESC"
            + "</script>")
    IPage<SysOperationLog> logPage(Page<SysOperationLog> page, @Param("keyword") String keyword);

    /* ----------------------------- 统计 ----------------------------- */

    @Select("SELECT status, COUNT(*) AS c FROM artwork WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> artworkStatusCount();

    @Select("SELECT DATE_FORMAT(o.create_time, '%Y-%m') AS m, COUNT(*) AS c, IFNULL(SUM(o.amount), 0) AS amt "
            + "FROM license_order o WHERE o.deleted = 0 AND o.status >= 1 "
            + "GROUP BY m ORDER BY m")
    List<Map<String, Object>> orderMonthly();

    @Select("SELECT style, COUNT(*) AS c FROM artwork WHERE deleted = 0 AND status = 1 GROUP BY style ORDER BY c DESC")
    List<Map<String, Object>> styleDistribution();

    /** 结算按月归集：总览页「结算进度」柱图用，避免取前 6 条明细导致月份重复（结算表无逻辑删除列） */
    @Select("SELECT month AS m, COUNT(*) AS c, IFNULL(SUM(photographer_fee), 0) AS fee "
            + "FROM settlement GROUP BY month ORDER BY month")
    List<Map<String, Object>> settlementMonthly();

    @Select("SELECT IFNULL(SUM(amount), 0) FROM license_order WHERE deleted = 0 AND status >= 1 "
            + "AND DATE_FORMAT(create_time, '%Y-%m') = #{month}")
    java.math.BigDecimal monthAmount(@Param("month") String month);

    @Select("SELECT COUNT(*) FROM license_order WHERE deleted = 0 AND status >= 1 "
            + "AND DATE_FORMAT(create_time, '%Y-%m') = #{month}")
    int monthOrders(@Param("month") String month);

    @Select("SELECT COUNT(*) FROM license_order o JOIN license_type l ON l.id = o.license_id "
            + "JOIN artwork a ON a.id = l.artwork_id "
            + "WHERE o.deleted = 0 AND o.status >= 1 AND a.photographer_id = #{photographerId}")
    int photoOrderCount(@Param("photographerId") Long photographerId);

    @Select("SELECT IFNULL(SUM(o.amount), 0) FROM license_order o JOIN license_type l ON l.id = o.license_id "
            + "JOIN artwork a ON a.id = l.artwork_id "
            + "WHERE o.deleted = 0 AND o.status >= 1 AND a.photographer_id = #{photographerId}")
    java.math.BigDecimal photoOrderAmount(@Param("photographerId") Long photographerId);

    @Select("SELECT IFNULL(SUM(o.amount), 0) FROM license_order o JOIN license_type l ON l.id = o.license_id "
            + "JOIN artwork a ON a.id = l.artwork_id "
            + "WHERE o.deleted = 0 AND o.status >= 1 AND a.photographer_id = #{photographerId} "
            + "AND DATE_FORMAT(o.create_time, '%Y-%m') = #{month}")
    java.math.BigDecimal photoMonthAmount(@Param("photographerId") Long photographerId, @Param("month") String month);

    @Select("SELECT COUNT(*) FROM license_order WHERE deleted = 0 AND buyer_id = #{buyerId}")
    int buyerOrderCount(@Param("buyerId") Long buyerId);

    @Select("SELECT IFNULL(SUM(amount), 0) FROM license_order WHERE deleted = 0 AND status >= 1 AND buyer_id = #{buyerId}")
    java.math.BigDecimal buyerAmount(@Param("buyerId") Long buyerId);

    @Select("SELECT COUNT(*) FROM license_order WHERE deleted = 0 AND buyer_id = #{buyerId} AND status = 0")
    int buyerUnpaid(@Param("buyerId") Long buyerId);

    @Select("SELECT COUNT(*) FROM license_order o JOIN license_type l ON l.id = o.license_id "
            + "JOIN artwork a ON a.id = l.artwork_id "
            + "WHERE o.deleted = 0 AND o.status = 2 AND a.photographer_id = #{photographerId} "
            + "AND o.expire_date IS NOT NULL AND o.expire_date <= DATE_ADD(CURDATE(), INTERVAL 60 DAY)")
    int buyerExpiring(@Param("photographerId") Long photographerId);

    /* ----------------------------- 菜单 ----------------------------- */

    @Select("SELECT m.* FROM sys_menu m "
            + "JOIN sys_role_menu rm ON rm.menu_id = m.id "
            + "JOIN sys_role r ON r.id = rm.role_id "
            + "WHERE r.code = #{roleCode} AND m.visible = 1 "
            + "ORDER BY m.sort ASC, m.id ASC")
    List<com.lvpai.entity.SysMenu> menusByRole(@Param("roleCode") String roleCode);

    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId} ORDER BY menu_id")
    List<Long> menuIdsOfRole(@Param("roleId") Long roleId);
}
