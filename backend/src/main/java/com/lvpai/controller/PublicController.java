package com.lvpai.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvpai.common.BizException;
import com.lvpai.common.PageResult;
import com.lvpai.common.Pages;
import com.lvpai.common.Result;
import com.lvpai.entity.Artwork;
import com.lvpai.entity.SysNotice;
import com.lvpai.mapper.ArtworkMapper;
import com.lvpai.mapper.SysNoticeMapper;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 公共接口：字典、公告（需求 5.2）。
 * 这两个接口不要求登录（登录页与门户首屏可用），但只返回公开数据。
 */
@RestController
@RequestMapping("/api")
public class PublicController {

    @Resource
    private SysNoticeMapper noticeMapper;

    @Resource
    private ArtworkMapper artworkMapper;

    /** 字典项：前端下拉框统一从这里取，避免各处硬编码中文 */
    @GetMapping("/dict/{type}")
    public Result<List<Map<String, Object>>> dict(@PathVariable String type) {
        List<Map<String, Object>> list = new ArrayList<>();
        switch (type) {
            case "usage":
                list.add(item(1, "个人授权"));
                list.add(item(2, "商用授权"));
                list.add(item(3, "买断授权"));
                break;
            case "style":
                for (String s : Arrays.asList("风光", "人文", "街拍", "建筑")) {
                    list.add(item(s, s));
                }
                break;
            case "city":
                for (String s : Arrays.asList("云南 · 大理", "四川 · 稻城", "日本 · 京都", "冰岛 · 维克",
                        "青海 · 青海湖", "希腊 · 圣托里尼", "中国香港", "江西 · 婺源", "内蒙古 · 呼伦贝尔",
                        "泰国 · 清迈", "美国 · 费尔班克斯", "福建 · 厦门", "四川 · 川西", "江苏 · 苏州",
                        "福建 · 霞浦", "甘肃 · 敦煌")) {
                    list.add(item(s, s));
                }
                break;
            case "artworkStatus":
                list.add(item(0, "待审"));
                list.add(item(1, "已登记"));
                list.add(item(2, "驳回"));
                break;
            case "orderStatus":
                list.add(item(0, "待付款"));
                list.add(item(1, "已付款"));
                list.add(item(2, "已发证"));
                break;
            case "reportStatus":
                list.add(item(0, "待处理"));
                list.add(item(1, "已核实"));
                list.add(item(2, "驳回"));
                break;
            case "role":
                list.add(item("OPERATOR", "平台运营"));
                list.add(item("PHOTOGRAPHER", "摄影师"));
                list.add(item("CLIENT", "商用客户"));
                break;
            default:
                break;
        }
        return Result.ok(list);
    }

    /** 公告列表：只返回已发布，可按目标角色过滤 */
    @GetMapping("/notice/list")
    public Result<PageResult<SysNotice>> notices(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size,
                                                 @RequestParam(required = false) String role) {
        IPage<SysNotice> p = noticeMapper.selectPage(Pages.of(page == null ? 1 : page, size == null ? 10 : size),
                Wrappers.<SysNotice>lambdaQuery()
                        .eq(SysNotice::getPublishStatus, 1)
                        .and(StringUtils.hasText(role), w -> w.isNull(SysNotice::getTargetRole)
                                .or().eq(SysNotice::getTargetRole, role))
                        .orderByDesc(SysNotice::getPublishAt));
        return Result.ok(PageResult.of(p));
    }

    @GetMapping("/notice/{id}")
    public Result<SysNotice> notice(@PathVariable Long id) {
        SysNotice n = noticeMapper.selectById(id);
        if (n == null || n.getPublishStatus() == null || n.getPublishStatus() != 1) {
            throw new BizException(404, "公告不存在或已下线");
        }
        return Result.ok(n);
    }

    /** 门户首屏用的公开作品（已登记，取 8 件） */
    @GetMapping("/portal/artworks")
    public Result<List<Artwork>> portalArtworks() {
        return Result.ok(artworkMapper.selectList(Wrappers.<Artwork>lambdaQuery()
                .eq(Artwork::getStatus, 1)
                .orderByDesc(Artwork::getCreateTime)
                .last("LIMIT 8")));
    }

    private Map<String, Object> item(Object value, String label) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("value", value);
        m.put("label", label);
        return m;
    }
}
