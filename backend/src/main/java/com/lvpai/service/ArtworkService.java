package com.lvpai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvpai.common.BizException;
import com.lvpai.common.Guard;
import com.lvpai.common.LoginUser;
import com.lvpai.common.PageResult;
import com.lvpai.common.Pages;
import com.lvpai.entity.Artwork;
import com.lvpai.entity.LicenseType;
import com.lvpai.mapper.ArtworkMapper;
import com.lvpai.mapper.LicenseTypeMapper;
import com.lvpai.mapper.QueryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 版权登记服务。
 *
 * <p>状态机：提交登记（0 待审）→ 运营审核 → 通过（1 已登记）/ 驳回（2 驳回）。
 * 关键规则：同一原图哈希不可重复登记，防止抢注（需求 3.4-1）。
 */
@Service
public class ArtworkService {

    @Resource
    private ArtworkMapper artworkMapper;

    @Resource
    private LicenseTypeMapper licenseMapper;

    @Resource
    private QueryMapper queryMapper;

    /** 摄影师上传登记：计算哈希由前端/上传组件给出，这里做唯一性与必填校验 */
    @Transactional
    public Long create(Map<String, Object> body) {
        Guard.require(Guard.PHOTO);
        String title = str(body.get("title"));
        String city = str(body.get("city"));
        String previewUrl = str(body.get("previewUrl"));
        String hash = str(body.get("fileHash"));
        if (!StringUtils.hasText(title)) {
            throw new BizException(400, "请填写作品名称");
        }
        if (!StringUtils.hasText(city)) {
            throw new BizException(400, "请填写拍摄地");
        }
        if (!StringUtils.hasText(previewUrl)) {
            throw new BizException(400, "请上传作品预览图");
        }
        if (!StringUtils.hasText(hash) || hash.length() < 32) {
            throw new BizException(400, "原图哈希无效，请重新上传原图");
        }
        Long dup = artworkMapper.selectCount(Wrappers.<Artwork>lambdaQuery().eq(Artwork::getFileHash, hash));
        if (dup != null && dup > 0) {
            throw new BizException(400, "该原图已登记过，同一原图不可重复登记");
        }

        Artwork a = new Artwork();
        a.setTitle(title.trim());
        a.setCity(city.trim());
        a.setPhotographerId(LoginUser.id());
        a.setPreviewUrl(previewUrl);
        a.setOriginalUrl(str(body.get("originalUrl")));
        a.setFileHash(hash);
        a.setStyle(StringUtils.hasText(str(body.get("style"))) ? str(body.get("style")) : "人文");
        a.setCameraModel(str(body.get("cameraModel")));
        a.setDescription(str(body.get("description")));
        a.setShotDate(parseDate(str(body.get("shotDate"))));
        a.setStatus(0);
        a.setViewCount(0);
        a.setCreateTime(LocalDateTime.now());
        a.setUpdateTime(LocalDateTime.now());
        a.setDeleted(0);
        artworkMapper.insert(a);

        // 登记号按自增 ID 生成，便于人工核对
        Artwork patch = new Artwork();
        patch.setId(a.getId());
        patch.setArtworkNo(String.format("DR-2026-%04d", a.getId()));
        artworkMapper.updateById(patch);
        return a.getId();
    }

    /** 修改作品元信息：仅本人，已登记作品修改后仍保持已登记 */
    public void update(Long id, Map<String, Object> body) {
        Artwork a = mustGet(id);
        Guard.photographerSelf(a.getPhotographerId());
        if (StringUtils.hasText(str(body.get("title")))) {
            a.setTitle(str(body.get("title")));
        }
        if (StringUtils.hasText(str(body.get("city")))) {
            a.setCity(str(body.get("city")));
        }
        if (StringUtils.hasText(str(body.get("style")))) {
            a.setStyle(str(body.get("style")));
        }
        if (body.get("cameraModel") != null) {
            a.setCameraModel(str(body.get("cameraModel")));
        }
        if (body.get("description") != null) {
            a.setDescription(str(body.get("description")));
        }
        if (StringUtils.hasText(str(body.get("shotDate")))) {
            a.setShotDate(parseDate(str(body.get("shotDate"))));
        }
        a.setUpdateTime(LocalDateTime.now());
        artworkMapper.updateById(a);
    }

    /** 审核：平台运营通过或驳回，驳回必须写明原因 */
    @Transactional
    public void audit(Long id, boolean pass, String reason) {
        Guard.require(Guard.OPS);
        Artwork a = mustGet(id);
        if (a.getStatus() != null && a.getStatus() == 1 && pass) {
            throw new BizException(400, "该作品已是已登记状态");
        }
        a.setStatus(pass ? 1 : 2);
        a.setAuditTime(LocalDateTime.now());
        a.setRejectReason(pass ? null : (StringUtils.hasText(reason) ? reason : "提交材料不符合登记要求"));
        a.setUpdateTime(LocalDateTime.now());
        artworkMapper.updateById(a);
    }

    /** 平台下架：使用驳回状态承载，原因写明「平台下架」 */
    public void offline(Long id, String reason) {
        Guard.require(Guard.OPS);
        Artwork a = mustGet(id);
        a.setStatus(2);
        a.setRejectReason(StringUtils.hasText(reason) ? reason : "平台下架");
        a.setUpdateTime(LocalDateTime.now());
        artworkMapper.updateById(a);
    }

    /** 作品检索：客户端只查已登记；运营可查全部；摄影师可查本人 */
    public PageResult<Artwork> search(Integer page, Integer size, String keyword, String city, String style,
                                      Integer usageType, Integer status) {
        Integer effectiveStatus = status;
        if (Guard.is(Guard.CLIENT)) {
            effectiveStatus = 1;
        }
        IPage<Artwork> p = queryMapper.artworkPage(Pages.of(page, size), keyword, city, style, usageType, null, effectiveStatus);
        return PageResult.of(p);
    }

    public PageResult<Artwork> my(Integer page, Integer size, Integer status, String keyword) {
        Guard.require(Guard.PHOTO, Guard.OPS);
        Long phId = Guard.is(Guard.PHOTO) ? LoginUser.id() : null;
        IPage<Artwork> p = queryMapper.artworkPage(Pages.of(page, size), keyword, null, null, null, phId, status);
        return PageResult.of(p);
    }

    /** 作品详情：含三档授权，浏览数 +1 */
    public Map<String, Object> detail(Long id) {
        Artwork a = queryMapper.artworkDetail(id);
        if (a == null) {
            throw new BizException(404, "作品不存在或已下架");
        }
        if (!Guard.is(Guard.OPS) && a.getStatus() != null && a.getStatus() != 1
                && !a.getPhotographerId().equals(LoginUser.id())) {
            throw new BizException(403, "该作品尚未登记，暂不可见");
        }
        List<LicenseType> licenses = licenseMapper.selectList(Wrappers.<LicenseType>lambdaQuery()
                .eq(LicenseType::getArtworkId, id)
                .orderByAsc(LicenseType::getUsageType));
        Artwork patch = new Artwork();
        patch.setId(a.getId());
        patch.setViewCount((a.getViewCount() == null ? 0 : a.getViewCount()) + 1);
        artworkMapper.updateById(patch);

        Map<String, Object> data = new HashMap<>();
        data.put("artwork", a);
        data.put("licenses", licenses);
        return data;
    }

    /** 摄影师「授权定价」列表：每件作品带三档价格 */
    public List<Map<String, Object>> myLicenses() {
        Guard.require(Guard.PHOTO);
        List<Artwork> list = artworkMapper.selectList(Wrappers.<Artwork>lambdaQuery()
                .eq(Artwork::getPhotographerId, LoginUser.id())
                .orderByDesc(Artwork::getCreateTime));
        List<Map<String, Object>> out = new ArrayList<>();
        for (Artwork a : list) {
            List<LicenseType> lics = licenseMapper.selectList(Wrappers.<LicenseType>lambdaQuery()
                    .eq(LicenseType::getArtworkId, a.getId()));
            Map<String, Object> row = new HashMap<>();
            row.put("artwork", a);
            row.put("licenses", lics);
            out.add(row);
        }
        return out;
    }

    private Artwork mustGet(Long id) {
        Artwork a = artworkMapper.selectById(id);
        if (a == null) {
            throw new BizException(404, "作品不存在");
        }
        return a;
    }

    static LocalDate parseDate(String s) {
        if (!StringUtils.hasText(s)) {
            return null;
        }
        try {
            return LocalDate.parse(s.length() > 10 ? s.substring(0, 10) : s);
        } catch (Exception e) {
            return null;
        }
    }

    private String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }
}
