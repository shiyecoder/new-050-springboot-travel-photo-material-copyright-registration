package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 侵权投诉表 infringe_report。
 * status：0 待处理、1 已核实、2 驳回；hash_match=1 表示投诉方哈希与登记哈希一致（需求 3.3）。
 */
@Data
@TableName("infringe_report")
public class InfringeReport {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String reportNo;
    private Long artworkId;
    private Long reporterId;
    private String url;
    private String evidence;
    private String suspectHash;
    private Integer hashMatch;
    private Integer status;
    private String handleNote;
    private LocalDateTime handleTime;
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
    private String reporterName;
    @TableField(exist = false)
    private String registeredHash;
}
