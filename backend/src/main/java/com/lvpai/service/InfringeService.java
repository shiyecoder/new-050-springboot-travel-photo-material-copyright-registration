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
import com.lvpai.entity.LicenseType;
import com.lvpai.mapper.ArtworkMapper;
import com.lvpai.mapper.InfringeReportMapper;
import com.lvpai.mapper.LicenseTypeMapper;
import com.lvpai.mapper.QueryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 侵权投诉与举证服务（需求 3.3）。
 *
 * <p>规则（需求 3.4-3）：投诉必须提供可访问的侵权链接，否则不予受理。
 * 举证方式：投诉方提供疑似文件哈希，系统与登记哈希比对，结果作为初步认定依据。
 * 核实成立后暂停该作品的在售授权，形成「投诉 → 核实 → 下架 → 结算暂缓」闭环。
 */
@Service
public class InfringeService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Resource
    private InfringeReportMapper reportMapper;

    @Resource
    private ArtworkMapper artworkMapper;

    @Resource
    private LicenseTypeMapper licenseMapper;

    @Resource
    private QueryMapper queryMapper;

    /** 提交投诉：校验链接可访问性（协议 + 域名形式）并做哈希比对 */
    @Transactional
    public Map<String, Object> submit(Map<String, Object> body) {
        Guard.require(Guard.PHOTO, Guard.OPS);
        Long artworkId = toLong(body.get("artworkId"));
        String url = str(body.get("url"));
        String suspectHash = str(body.get("suspectHash"));
        if (artworkId == null) {
            throw new BizException(400, "请选择被侵权作品");
        }
        if (!StringUtils.hasText(url) || !(url.startsWith("http://") || url.startsWith("https://"))) {
            throw new BizException(400, "请提供可访问的侵权链接（以 http:// 或 https:// 开头），否则不予受理");
        }
        if (url.length() < 16) {
            throw new BizException(400, "侵权链接不完整，请粘贴完整地址");
        }
        Artwork a = artworkMapper.selectById(artworkId);
        if (a == null) {
            throw new BizException(404, "作品不存在");
        }
        if (!Guard.is(Guard.OPS)) {
            Guard.photographerSelf(a.getPhotographerId());
        }
        int match = 0;
        if (StringUtils.hasText(suspectHash) && suspectHash.trim().equalsIgnoreCase(a.getFileHash())) {
            match = 1;
        }

        String day = LocalDateTime.now().format(DAY);
        Long todayCount = reportMapper.selectCount(Wrappers.<InfringeReport>lambdaQuery()
                .likeRight(InfringeReport::getReportNo, "RP" + day));
        InfringeReport r = new InfringeReport();
        r.setReportNo("RP" + day + String.format("%03d", (todayCount == null ? 0 : todayCount) + 1));
        r.setArtworkId(artworkId);
        r.setReporterId(LoginUser.id());
        r.setUrl(url.trim());
        r.setEvidence(str(body.get("evidence")));
        r.setSuspectHash(StringUtils.hasText(suspectHash) ? suspectHash.trim() : null);
        r.setHashMatch(match);
        r.setStatus(0);
        r.setCreateTime(LocalDateTime.now());
        r.setUpdateTime(LocalDateTime.now());
        r.setDeleted(0);
        reportMapper.insert(r);

        Map<String, Object> data = new HashMap<>();
        data.put("reportNo", r.getReportNo());
        data.put("hashMatch", match);
        return data;
    }

    /** 摄影师本人的投诉记录 */
    public PageResult<InfringeReport> my(Integer page, Integer size, Integer status, String keyword) {
        Guard.require(Guard.PHOTO, Guard.OPS);
        Long reporterId = Guard.is(Guard.PHOTO) ? LoginUser.id() : null;
        IPage<InfringeReport> p = queryMapper.infringePage(Pages.of(page, size), reporterId, status, keyword);
        return PageResult.of(p);
    }

    /** 平台运营的投诉列表 */
    public PageResult<InfringeReport> list(Integer page, Integer size, Integer status, String keyword) {
        Guard.require(Guard.OPS);
        IPage<InfringeReport> p = queryMapper.infringePage(Pages.of(page, size), null, status, keyword);
        return PageResult.of(p);
    }

    /**
     * 处理投诉：status=1 核实成立（暂停该作品在售授权），status=2 驳回。
     */
    @Transactional
    public void handle(Long id, Integer status, String note) {
        Guard.require(Guard.OPS);
        InfringeReport r = reportMapper.selectById(id);
        if (r == null) {
            throw new BizException(404, "投诉不存在");
        }
        if (r.getStatus() != null && r.getStatus() != 0) {
            throw new BizException(400, "该投诉已处理");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new BizException(400, "请选择核实成立或驳回");
        }
        if (status == 2 && !StringUtils.hasText(note)) {
            throw new BizException(400, "驳回必须填写理由");
        }
        r.setStatus(status);
        r.setHandleNote(StringUtils.hasText(note) ? note
                : (status == 1 ? "已核实，侵权方已下架" : "证据不足，驳回"));
        r.setHandleTime(LocalDateTime.now());
        r.setUpdateTime(LocalDateTime.now());
        reportMapper.updateById(r);

        if (status == 1) {
            // 核实成立：暂停该作品全部在售授权
            List<LicenseType> licenses = licenseMapper.selectList(Wrappers.<LicenseType>lambdaQuery()
                    .eq(LicenseType::getArtworkId, r.getArtworkId()));
            for (LicenseType l : licenses) {
                l.setStatus(0);
                l.setUpdateTime(LocalDateTime.now());
                licenseMapper.updateById(l);
            }
        }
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
}
