package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 授权类型表 license_type：按用途定价。
 * usage_type：1 个人、2 商用、3 买断；买断 period_months 为空（需求 3.4-2）。
 */
@Data
@TableName("license_type")
public class LicenseType {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long artworkId;
    private Integer usageType;
    private BigDecimal price;
    private Integer periodMonths;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
