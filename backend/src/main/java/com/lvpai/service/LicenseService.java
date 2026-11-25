package com.lvpai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvpai.common.BizException;
import com.lvpai.common.Guard;
import com.lvpai.common.LoginUser;
import com.lvpai.common.PageResult;
import com.lvpai.common.Pages;
import com.lvpai.entity.Artwork;
import com.lvpai.entity.LicenseOrder;
import com.lvpai.entity.LicenseType;
import com.lvpai.entity.SysUser;
import com.lvpai.mapper.ArtworkMapper;
import com.lvpai.mapper.LicenseOrderMapper;
import com.lvpai.mapper.LicenseTypeMapper;
import com.lvpai.mapper.QueryMapper;
import com.lvpai.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 授权交易服务：定价 → 下单 → 支付 → 签发电子授权书。
 *
 * <p>业务规则（需求 3.4-2）：
 * <ul>
 *   <li>商用授权必须填写具体使用场景 usage_desc；</li>
 *   <li>买断授权不限期（period_months 为空，expire_date 为空）。</li>
 * </ul>
 */
@Service
public class LicenseService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private LicenseTypeMapper licenseMapper;

    @Resource
    private LicenseOrderMapper orderMapper;

    @Resource
    private ArtworkMapper artworkMapper;

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private QueryMapper queryMapper;

    /** 设置 / 调整授权价格：只允许作品本人，且作品已登记 */
    public Long setPricing(Map<String, Object> body) {
        Guard.require(Guard.PHOTO);
        Long artworkId = toLong(body.get("artworkId"));
        Integer usageType = toInt(body.get("usageType"));
        BigDecimal price = toDecimal(body.get("price"));
        Integer months = toInt(body.get("periodMonths"));
        if (artworkId == null || usageType == null) {
            throw new BizException(400, "缺少作品或授权类型");
        }
        if (usageType < 1 || usageType > 3) {
            throw new BizException(400, "授权类型只能是个人 / 商用 / 买断");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(400, "请填写有效的授权价格");
        }
        Artwork a = artworkMapper.selectById(artworkId);
        if (a == null) {
            throw new BizException(404, "作品不存在");
        }
        Guard.photographerSelf(a.getPhotographerId());
        if (a.getStatus() == null || a.getStatus() != 1) {
            throw new BizException(400, "作品尚未通过登记审核，暂不能定价");
        }
        if (usageType == 3) {
            months = null; // 买断不限期
        } else if (months == null || months <= 0) {
            months = 12;
        }

        LicenseType exist = licenseMapper.selectOne(Wrappers.<LicenseType>lambdaQuery()
                .eq(LicenseType::getArtworkId, artworkId)
                .eq(LicenseType::getUsageType, usageType));
        if (exist == null) {
            LicenseType l = new LicenseType();
            l.setArtworkId(artworkId);
            l.setUsageType(usageType);
            l.setPrice(price);
            l.setPeriodMonths(months);
            l.setStatus(1);
            l.setCreateTime(LocalDateTime.now());
            l.setUpdateTime(LocalDateTime.now());
            l.setDeleted(0);
            licenseMapper.insert(l);
            return l.getId();
        }
        exist.setPrice(price);
        exist.setPeriodMonths(months);
        exist.setStatus(1);
        exist.setUpdateTime(LocalDateTime.now());
        licenseMapper.updateById(exist);
        return exist.getId();
    }

    /** 上架 / 下架某档授权 */
    public void updateStatus(Long id, Integer status) {
        LicenseType l = licenseMapper.selectById(id);
        if (l == null) {
            throw new BizException(404, "授权不存在");
        }
        Artwork a = artworkMapper.selectById(l.getArtworkId());
        Guard.photographerSelf(a == null ? null : a.getPhotographerId());
        l.setStatus(status != null && status == 0 ? 0 : 1);
        l.setUpdateTime(LocalDateTime.now());
        licenseMapper.updateById(l);
    }

    public List<LicenseType> byArtwork(Long artworkId) {
        return licenseMapper.selectList(Wrappers.<LicenseType>lambdaQuery()
                .eq(LicenseType::getArtworkId, artworkId)
                .orderByAsc(LicenseType::getUsageType));
    }

    /** 下单：只有商用客户可以购买，商用必须填使用场景 */
    @Transactional
    public Map<String, Object> order(Map<String, Object> body) {
        Guard.require(Guard.CLIENT);
        Long licenseId = toLong(body.get("licenseId"));
        String usageDesc = str(body.get("usageDesc"));
        if (licenseId == null) {
            throw new BizException(400, "请选择授权类型");
        }
        LicenseType l = licenseMapper.selectById(licenseId);
        if (l == null || l.getStatus() == null || l.getStatus() == 0) {
            throw new BizException(400, "该授权已下架，请选择其他授权类型");
        }
        Artwork a = artworkMapper.selectById(l.getArtworkId());
        if (a == null || a.getStatus() == null || a.getStatus() != 1) {
            throw new BizException(400, "作品未登记，暂不可授权");
        }
        if (!StringUtils.hasText(usageDesc) || usageDesc.trim().length() < 6) {
            throw new BizException(400, "请填写具体使用场景（不少于 6 个字）");
        }
        if (l.getUsageType() == 2 && usageDesc.trim().length() < 10) {
            throw new BizException(400, "商用授权必须写明投放渠道与载体，请补充使用场景");
        }

        LocalDate today = LocalDate.now();
        String day = today.format(DAY);
        Long todayCount = orderMapper.selectCount(Wrappers.<LicenseOrder>lambdaQuery()
                .likeRight(LicenseOrder::getOrderNo, "LP" + day));
        String orderNo = "LP" + day + String.format("%04d", (todayCount == null ? 0 : todayCount) + 1);

        LicenseOrder o = new LicenseOrder();
        o.setOrderNo(orderNo);
        o.setLicenseId(licenseId);
        o.setBuyerId(LoginUser.id());
        o.setUsageDesc(usageDesc.trim());
        o.setAmount(l.getPrice());
        o.setStatus(0);
        o.setCreateTime(LocalDateTime.now());
        o.setUpdateTime(LocalDateTime.now());
        o.setDeleted(0);
        orderMapper.insert(o);

        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", orderNo);
        data.put("amount", l.getPrice());
        data.put("status", 0);
        return data;
    }

    /** 支付（演示环境直接置为已付款并生成授权起止日） */
    @Transactional
    public Map<String, Object> pay(String orderNo) {
        LicenseOrder o = mustOrder(orderNo);
        if (!o.getBuyerId().equals(LoginUser.id()) && !Guard.is(Guard.OPS)) {
            throw new BizException(403, "只能支付本人的订单");
        }
        if (o.getStatus() != null && o.getStatus() >= 1) {
            throw new BizException(400, "订单已支付，请勿重复操作");
        }
        LicenseType l = licenseMapper.selectById(o.getLicenseId());
        LocalDate start = LocalDate.now();
        LocalDate expire = (l != null && l.getPeriodMonths() != null)
                ? start.plusDays(l.getPeriodMonths() * 30L) : null;
        o.setStatus(1);
        o.setPayTime(LocalDateTime.now());
        o.setStartDate(start);
        o.setExpireDate(expire);
        o.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(o);

        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", orderNo);
        data.put("status", 1);
        data.put("startDate", start);
        data.put("expireDate", expire);
        return data;
    }

    /** 我的授权（商用客户） */
    public PageResult<LicenseOrder> myOrders(Integer page, Integer size, Integer status, String keyword) {
        Guard.require(Guard.CLIENT, Guard.OPS);
        Long buyerId = Guard.is(Guard.CLIENT) ? LoginUser.id() : null;
        IPage<LicenseOrder> p = queryMapper.orderPage(Pages.of(page, size), buyerId, null, null, status, keyword);
        return PageResult.of(p);
    }

    /** 授权销售（摄影师） */
    public PageResult<LicenseOrder> sales(Integer page, Integer size, Integer status, String keyword) {
        Guard.require(Guard.PHOTO, Guard.OPS);
        Long phId = Guard.is(Guard.PHOTO) ? LoginUser.id() : null;
        IPage<LicenseOrder> p = queryMapper.orderPage(Pages.of(page, size), null, phId, null, status, keyword);
        return PageResult.of(p);
    }

    /** 全部订单（平台运营） */
    public PageResult<LicenseOrder> allOrders(Integer page, Integer size, Integer status, Integer usageType, String keyword) {
        Guard.require(Guard.OPS);
        IPage<LicenseOrder> p = queryMapper.orderPage(Pages.of(page, size), null, null, usageType, status, keyword);
        return PageResult.of(p);
    }

    public LicenseOrder detail(String orderNo) {
        LicenseOrder o = queryMapper.orderByNo(orderNo);
        if (o == null) {
            throw new BizException(404, "订单不存在");
        }
        boolean owner = o.getBuyerId().equals(LoginUser.id());
        boolean seller = Guard.is(Guard.PHOTO) && LoginUser.id().equals(photographerOf(o));
        if (!owner && !seller && !Guard.is(Guard.OPS)) {
            throw new BizException(403, "无权查看该订单");
        }
        return o;
    }

    /** 签发并返回电子授权书（HTML，可直接打印为 PDF） */
    @Transactional
    public Map<String, Object> issueCert(String orderNo) {
        LicenseOrder o = queryMapper.orderByNo(orderNo);
        if (o == null) {
            throw new BizException(404, "订单不存在");
        }
        if (!o.getBuyerId().equals(LoginUser.id()) && !Guard.is(Guard.OPS)) {
            throw new BizException(403, "只能查看本人的授权书");
        }
        if (o.getStatus() == null || o.getStatus() == 0) {
            throw new BizException(400, "订单尚未支付，无法生成授权书");
        }
        if (o.getStatus() == 1) {
            o.setStatus(2);
            o.setCertUrl("/api/license/cert/" + orderNo);
            o.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(o);
        }
        Artwork a = artworkMapper.selectById(artworkOf(o));
        SysUser photographer = a == null ? null : userMapper.selectById(a.getPhotographerId());
        SysUser buyer = userMapper.selectById(o.getBuyerId());
        Map<String, Object> data = new HashMap<>();
        data.put("order", o);
        data.put("artwork", a);
        data.put("photographer", photographer == null ? null : photographer.getRealName());
        data.put("buyer", buyer == null ? null : buyer.getRealName());
        data.put("html", certHtml(o, a, photographer, buyer));
        return data;
    }

    /** 授权书正文：含作品缩略图与授权范围（需求 3.2） */
    private String certHtml(LicenseOrder o, Artwork a, SysUser ph, SysUser buyer) {
        String usage = usageText(o);
        String period = o.getExpireDate() == null
                ? "不限期（买断授权）"
                : (o.getStartDate() + " 至 " + o.getExpireDate());
        return "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">"
                + "<title>作品授权书 " + o.getOrderNo() + "</title><style>"
                + "body{font-family:'Songti SC',serif;background:#f7f4ee;margin:0;padding:40px;color:#1a2428}"
                + ".cert{max-width:760px;margin:0 auto;background:#fffdf7;border:1px solid #e6d9b8;padding:48px 56px}"
                + "h1{text-align:center;font-size:26px;letter-spacing:8px;font-weight:400;margin:0 0 6px}"
                + ".no{text-align:center;font-size:12px;color:#8a979c;margin-bottom:28px}"
                + ".row{display:flex;gap:16px;border-bottom:1px dotted #e2d6b6;padding:10px 0;font-size:14px}"
                + ".row span:first-child{width:96px;color:#8a979c;flex:0 0 96px}"
                + "img{width:100%;max-height:260px;object-fit:cover;margin:22px 0;border:1px solid #e6d9b8}"
                + ".seal{text-align:right;margin-top:36px;color:#9b7b32;font-size:14px;line-height:1.9}"
                + "</style></head><body><div class=\"cert\"><h1>作 品 授 权 书</h1>"
                + "<div class=\"no\">授权书编号：" + o.getOrderNo() + "　|　订单号：" + o.getOrderNo() + "</div>"
                + row("授权方", (ph == null ? "摄影师" : ph.getRealName()) + "（摄影师，平台实名认证）")
                + row("被授权方", buyer == null ? "商用客户" : buyer.getRealName())
                + row("作品名称", (a == null ? "" : a.getTitle()) + "（登记号 " + (a == null ? "" : a.getArtworkNo()) + "）")
                + row("授权用途", usage + " · " + o.getUsageDesc())
                + row("授权期限", period)
                + row("授权地域", "中国大陆")
                + row("授权金额", "人民币 ¥ " + o.getAmount())
                + row("作品哈希", a == null ? "" : a.getFileHash())
                + (a == null ? "" : "<img src=\"" + a.getPreviewUrl() + "\" alt=\"作品预览\">")
                + "<div class=\"seal\">旅拍素材版权登记与授权平台<br>"
                + LocalDateTime.now().format(TS) + "　电子签章</div></div></body></html>";
    }

    private String row(String k, String v) {
        return "<div class=\"row\"><span>" + k + "</span><span>" + (v == null ? "" : v) + "</span></div>";
    }

    private String usageText(LicenseOrder o) {
        if (o.getUsageType() == null) {
            return "授权";
        }
        switch (o.getUsageType()) {
            case 1:
                return "个人授权";
            case 2:
                return "商用授权";
            default:
                return "买断授权";
        }
    }

    private Long artworkOf(LicenseOrder o) {
        LicenseType l = licenseMapper.selectById(o.getLicenseId());
        return l == null ? null : l.getArtworkId();
    }

    private Long photographerOf(LicenseOrder o) {
        Artwork a = artworkMapper.selectById(artworkOf(o));
        return a == null ? null : a.getPhotographerId();
    }

    private LicenseOrder mustOrder(String orderNo) {
        LicenseOrder o = orderMapper.selectOne(Wrappers.<LicenseOrder>lambdaQuery().eq(LicenseOrder::getOrderNo, orderNo));
        if (o == null) {
            throw new BizException(404, "订单不存在");
        }
        return o;
    }

    private String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private Long toLong(Object v) {
        try {
            return v == null || "".equals(v) ? null : Long.valueOf(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer toInt(Object v) {
        try {
            return v == null || "".equals(v) ? null : Integer.valueOf(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal toDecimal(Object v) {
        try {
            return v == null || "".equals(v) ? null : new BigDecimal(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }
}
