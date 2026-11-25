package com.lvpai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 菜单表 sys_menu：parent_id=0 为顶级，前端按角色动态获取 */
@Data
@TableName("sys_menu")
public class SysMenu {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String icon;
    private Integer sort;
    private Integer visible;
    private LocalDateTime createTime;

    /** 树形下发用，不落库 */
    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();
}
