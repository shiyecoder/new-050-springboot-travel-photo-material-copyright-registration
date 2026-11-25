package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作品表 artwork：旅拍照片与元信息。
 * status：0 待审、1 已登记、2 驳回；file_hash 唯一，防止同一原图重复登记（需求 3.4-1）。
 */
@Data
@TableName("artwork")
public class Artwork {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String artworkNo;
    private String title;
    private Long photographerId;
    private String city;
    private LocalDate shotDate;
    private String previewUrl;
    private String originalUrl;
    private String fileHash;
    private String style;
    private String cameraModel;
    private String description;
    private Integer status;
    private String rejectReason;
    private Integer viewCount;
    private LocalDateTime auditTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    /* ---------- 以下为列表/详情展示用的非落库字段 ---------- */
    @TableField(exist = false)
    private String photographerName;
    @TableField(exist = false)
    private BigDecimal minPrice;
    @TableField(exist = false)
    private Integer licenseCount;
}
