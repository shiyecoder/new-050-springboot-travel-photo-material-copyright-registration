package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分成结算表 settlement：按月给摄影师结算。
 * 分成比例：摄影师 80%、平台 20%（需求 3.3）；status：0 待确认、1 已打款。
 */
@Data
@TableName("settlement")
public class Settlement {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long photographerId;
    private String month;
    private Integer orderCount;
    private BigDecimal amount;
    private BigDecimal photographerFee;
    private BigDecimal platformFee;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String photographerName;
}
