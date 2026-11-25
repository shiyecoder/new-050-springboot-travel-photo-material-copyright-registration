package com.lvpai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvpai.common.BizException;
import com.lvpai.common.Guard;
import com.lvpai.common.LoginUser;
import com.lvpai.common.PageResult;
import com.lvpai.common.Pages;
import com.lvpai.entity.Artwork;
import com.lvpai.entity.InfringeReport;
import com.lvpai.entity.LicenseOrder;
import com.lvpai.entity.LicenseType;
import com.lvpai.entity.Settlement;
import com.lvpai.entity.SysUser;
import com.lvpai.mapper.ArtworkMapper;
import com.lvpai.mapper.InfringeReportMapper;
import com.lvpai.mapper.LicenseOrderMapper;
import com.lvpai.mapper.LicenseTypeMapper;
import com.lvpai.mapper.QueryMapper;
import com.lvpai.mapper.SettlementMapper;
import com.lvpai.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计与结算服务。
 *
 * <p>分成口径（需求 3.3）：摄影师 80%、平台 20%；结算按月归集，只计「已发证 / 已付款」订单。
 */
@Service
public class StatService {

    private static final BigDecimal PHOTO_RATE = new BigDecimal("0.80");

    @Resource
    private QueryMapper queryMapper;

    @Resource
    private ArtworkMapper artworkMapper;

    @Resource
    private LicenseOrderMapper orderMapper;

    @Resource
    private LicenseTypeMapper licenseMapper;

    @Resource
    private SettlementMapper settlementMapper;

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private InfringeReportMapper reportMapper;

    /** 平台运营总览 */
    public Map<String, Object> opsOverview() {
        Guard.require(Guard.OPS);
        int pending = 0, registered = 0, rejected = 0;
        for (Map<String, Object> row : queryMapper.artworkStatusCount()) {
            int st = ((Number) row.get("status")).intValue();
            int c = ((Number) row.get("c")).intValue();
            if (st == 0) {
                pending = c;
            } else if (st == 1) {
                registered = c;
            } else {
                rejected = c;
            }
        }
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        BigDecimal monthAmount = queryMapper.monthAmount(month);
        int monthOrders = queryMapper.monthOrders(month);
        long totalOrders = orderMapper.selectCount(Wrappers.<LicenseOrder>lambdaQuery().isNotNull(LicenseOrder::getPayTime));
        long pendingReports = reportMapper.selectCount(Wrappers.<InfringeReport>lambdaQuery().eq(InfringeReport::getStatus, 0));

        Map<String, Object> data = new HashMap<>();
        data.put("pending", pending);
        data.put("registered", registered);
        data.put("rejected", rejected);
        data.put("artworkTotal", pending + registered + rejected);
        data.put("totalOrders", totalOrders);
        data.put("month", month);
        data.put("monthAmount", monthAmount);
        data.put("monthOrders", monthOrders);
        data.put("pendingReports", pendingReports);
        data.put("monthly", queryMapper.orderMonthly());
        data.put("styles", queryMapper.styleDistribution());
        data.put("settlements", queryMapper.settlementTop());
        data.put("settleMonthly", queryMapper.settlementMonthly());

        // 待审队列，取最近 5 件
        IPage<Artwork> page = queryMapper.artworkPage(Pages.of(1, 5), null, null, null, null, null, 0);
        data.put("recentAudits", page.getRecords());
        return data;
    }

    /** 结算列表：运营看全部，摄影师看本人 */
    public PageResult<Settlement> settlements(Integer page, Integer size, String month) {
        Guard.require(Guard.OPS, Guard.PHOTO);
        Long phId = Guard.is(Guard.PHOTO) ? LoginUser.id() : null;
        IPage<Settlement> p = queryMapper.settlementPage(Pages.of(page, size), month, phId);
        return PageResult.of(p);
    }

    /**
     * 生成某月结算单（幂等：已存在则更新金额，不重复插入）。
     * 口径：该月内「已付款 / 已发证」订单；分成 80% / 20%。
     */
    @Transactional
    public Map<String, Object> generateSettlement(String month) {
        Guard.require(Guard.OPS);
        if (!StringUtils.hasText(month)) {
            month = LocalDate.now().minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }
        List<SysUser> photos = userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getRoleCode, "PHOTOGRAPHER"));
        int created = 0, updated = 0;
        for (SysUser ph : photos) {
            List<LicenseOrder> orders = ordersOfMonth(ph.getId(), month);
            if (orders.isEmpty()) {
                continue;
            }
            BigDecimal amount = BigDecimal.ZERO;
            for (LicenseOrder o : orders) {
                amount = amount.add(o.getAmount());
            }
            BigDecimal fee = amount.multiply(PHOTO_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal plat = amount.subtract(fee);

            Settlement exist = settlementMapper.selectOne(Wrappers.<Settlement>lambdaQuery()
                    .eq(Settlement::getPhotographerId, ph.getId())
                    .eq(Settlement::getMonth, month));
            if (exist == null) {
                Settlement s = new Settlement();
                s.setPhotographerId(ph.getId());
                s.setMonth(month);
                s.setOrderCount(orders.size());
                s.setAmount(amount);
                s.setPhotographerFee(fee);
                s.setPlatformFee(plat);
                s.setStatus(0);
                s.setCreateTime(LocalDateTime.now());
                s.setUpdateTime(LocalDateTime.now());
                settlementMapper.insert(s);
                created++;
            } else if (exist.getStatus() == 0) {
                exist.setOrderCount(orders.size());
                exist.setAmount(amount);
                exist.setPhotographerFee(fee);
                exist.setPlatformFee(plat);
                exist.setUpdateTime(LocalDateTime.now());
                settlementMapper.updateById(exist);
                updated++;
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("month", month);
        data.put("created", created);
        data.put("updated", updated);
        return data;
    }

    /** 摄影师确认结算单（待确认 → 已打款由运营操作，这里只允许本人确认） */
    public void confirmSettlement(Long id) {
        Settlement s = settlementMapper.selectById(id);
        if (s == null) {
            throw new BizException(404, "结算单不存在");
        }
        Guard.photographerSelf(s.getPhotographerId());
        s.setUpdateTime(LocalDateTime.now());
        settlementMapper.updateById(s);
    }

    /** 摄影师工作台 */
    public Map<String, Object> photographerHome() {
        Guard.require(Guard.PHOTO);
        Long id = LoginUser.id();
        long total = artworkMapper.selectCount(Wrappers.<Artwork>lambdaQuery().eq(Artwork::getPhotographerId, id));
        long pending = artworkMapper.selectCount(Wrappers.<Artwork>lambdaQuery()
                .eq(Artwork::getPhotographerId, id).eq(Artwork::getStatus, 0));
        long registered = artworkMapper.selectCount(Wrappers.<Artwork>lambdaQuery()
                .eq(Artwork::getPhotographerId, id).eq(Artwork::getStatus, 1));
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        BigDecimal monthAmount = queryMapper.photoMonthAmount(id, month);
        int monthOrders = orderCountOfMonth(id, month);
        BigDecimal totalAmount = queryMapper.photoOrderAmount(id);
        long complaints = reportMapper.selectCount(Wrappers.<InfringeReport>lambdaQuery()
                .eq(InfringeReport::getReporterId, id));

        // 未定价的已登记作品（待办）
        List<Artwork> mine = artworkMapper.selectList(Wrappers.<Artwork>lambdaQuery()
                .eq(Artwork::getPhotographerId, id).eq(Artwork::getStatus, 1));
        int noPrice = 0;
        for (Artwork a : mine) {
            Long c = licenseMapper.selectCount(Wrappers.<LicenseType>lambdaQuery()
                    .eq(LicenseType::getArtworkId, a.getId()).eq(LicenseType::getStatus, 1));
            if (c == null || c == 0) {
                noPrice++;
            }
        }
        Settlement latest = settlementMapper.selectOne(Wrappers.<Settlement>lambdaQuery()
                .eq(Settlement::getPhotographerId, id).orderByDesc(Settlement::getMonth).last("LIMIT 1"));

        Map<String, Object> data = new HashMap<>();
        data.put("artworkTotal", total);
        data.put("pending", pending);
        data.put("registered", registered);
        data.put("month", month);
        data.put("monthOrders", monthOrders);
        data.put("monthIncome", monthAmount.multiply(PHOTO_RATE).setScale(2, RoundingMode.HALF_UP));
        data.put("totalIncome", totalAmount.multiply(PHOTO_RATE).setScale(2, RoundingMode.HALF_UP));
        data.put("noPrice", noPrice);
        data.put("complaints", complaints);
        data.put("latestSettlement", latest);
        data.put("monthly", monthlyOf(id));
        data.put("recent", artworkMapper.selectList(Wrappers.<Artwork>lambdaQuery()
                .eq(Artwork::getPhotographerId, id).orderByDesc(Artwork::getCreateTime).last("LIMIT 5")));
        return data;
    }

    /** 商用客户工作台 */
    public Map<String, Object> clientHome() {
        Guard.require(Guard.CLIENT);
        Long id = LoginUser.id();
        Map<String, Object> data = new HashMap<>();
        data.put("orderCount", queryMapper.buyerOrderCount(id));
        data.put("totalAmount", queryMapper.buyerAmount(id));
        data.put("unpaid", queryMapper.buyerUnpaid(id));
        long valid = orderMapper.selectCount(Wrappers.<LicenseOrder>lambdaQuery()
                .eq(LicenseOrder::getBuyerId, id).eq(LicenseOrder::getStatus, 2));
        data.put("validCerts", valid);
        data.put("artworks", queryMapper
                .artworkPage(Pages.of(1, 8), null, null, null, null, null, 1)
                .getRecords());
        return data;
    }

    private List<LicenseOrder> ordersOfMonth(Long photographerId, String month) {
        List<LicenseOrder> all = orderMapper.selectList(Wrappers.<LicenseOrder>lambdaQuery()
                .ge(LicenseOrder::getStatus, 1)
                .apply("DATE_FORMAT(create_time, '%Y-%m') = {0}", month));
        List<LicenseOrder> mine = new ArrayList<>();
        for (LicenseOrder o : all) {
            LicenseType l = licenseMapper.selectById(o.getLicenseId());
            if (l == null) {
                continue;
            }
            Artwork a = artworkMapper.selectById(l.getArtworkId());
            if (a != null && photographerId.equals(a.getPhotographerId())) {
                mine.add(o);
            }
        }
        return mine;
    }

    private int orderCountOfMonth(Long photographerId, String month) {
        return ordersOfMonth(photographerId, month).size();
    }

    private List<Map<String, Object>> monthlyOf(Long photographerId) {
        List<Map<String, Object>> out = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate d = now.minusMonths(i);
            String m = d.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            BigDecimal amt = queryMapper.photoMonthAmount(photographerId, m);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("m", m);
            row.put("amt", amt);
            out.add(row);
        }
        return out;
    }
}
