package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 文件表 sys_file：统一上传记录，业务表只存 URL */
@Data
@TableName("sys_file")
public class SysFile {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String bizType;
    private String originName;
    private String storagePath;
    private Long fileSize;
    private String mimeType;
    private Long uploaderId;
    private LocalDateTime createTime;
}
