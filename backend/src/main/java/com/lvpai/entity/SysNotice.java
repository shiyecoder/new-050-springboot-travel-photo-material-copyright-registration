package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 公告表 sys_notice：按角色定向推送 */
@Data
@TableName("sys_notice")
public class SysNotice {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String targetRole;
    private Integer publishStatus;
    private LocalDateTime publishAt;
    private Long createBy;
    private LocalDateTime createTime;
}
