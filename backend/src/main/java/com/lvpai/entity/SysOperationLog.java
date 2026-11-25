package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 操作日志表 sys_operation_log：AOP 记录后台写操作 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long operatorId;
    private String module;
    private String action;
    private String requestUri;
    private String requestMethod;
    private String params;
    private String ip;
    private Integer costMs;
    private LocalDateTime createTime;

    /** 列表展示用操作人姓名 */
    @TableField(exist = false)
    private String operatorName;
}
