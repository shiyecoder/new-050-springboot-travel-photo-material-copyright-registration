package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 授权订单表 license_order。
 * status：0 待付款、1 已付款、2 已发证；商用必须填 usage_desc（需求 3.4-2）。
 */
@Data
@TableName("license_order")
public class LicenseOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long licenseId;
    private Long buyerId;
    private String usageDesc;
    private BigDecimal amount;
    private String certUrl;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDate startDate;
    private LocalDate expireDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    /* ---------- 列表展示 ---------- */
    @TableField(exist = false)
    private String artworkTitle;
    @TableField(exist = false)
    private String artworkNo;
    @TableField(exist = false)
    private String previewUrl;
    @TableField(exist = false)
    private String buyerName;
    @TableField(exist = false)
    private String photographerName;
    @TableField(exist = false)
    private Integer usageType;
    @TableField(exist = false)
    private Integer periodMonths;
    @TableField(exist = false)
    private String city;
}
