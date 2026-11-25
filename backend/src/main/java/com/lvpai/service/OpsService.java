package com.lvpai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvpai.common.BizException;
import com.lvpai.common.Guard;
import com.lvpai.common.PageResult;
import com.lvpai.common.Pages;
import com.lvpai.entity.SysMenu;
import com.lvpai.entity.SysNotice;
import com.lvpai.entity.SysOperationLog;
import com.lvpai.entity.SysRole;
import com.lvpai.entity.SysRoleMenu;
import com.lvpai.entity.SysUser;
import com.lvpai.mapper.QueryMapper;
import com.lvpai.mapper.SysMenuMapper;
import com.lvpai.mapper.SysNoticeMapper;
import com.lvpai.mapper.SysRoleMapper;
import com.lvpai.mapper.SysRoleMenuMapper;
import com.lvpai.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 平台运营后台服务：用户、角色、菜单、公告、日志。
 * 需求 3 / 8：必须有菜单管理、角色管理、为角色分配菜单，菜单按角色权限动态获取。
 */
@Service
public class OpsService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysMenuMapper menuMapper;

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Resource
    private SysNoticeMapper noticeMapper;

    @Resource
    private QueryMapper queryMapper;

    /* --------------------------- 用户 --------------------------- */

    public PageResult<SysUser> users(Integer page, Integer size, String keyword, String roleCode, Integer status) {
        Guard.require(Guard.OPS);
        IPage<SysUser> p = queryMapper.userPage(Pages.of(page, size), keyword, roleCode, status);
        p.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(p);
    }

    @Transactional
    public Long saveUser(Map<String, Object> body) {
        Guard.require(Guard.OPS);
        Long id = toLong(body.get("id"));
        String username = str(body.get("username"));
        String roleCode = str(body.get("roleCode"));
        SysUser u;
        if (id == null) {
            if (!StringUtils.hasText(username) || username.length() < 3) {
                throw new BizException(400, "账号至少 3 位");
            }
            if (!StringUtils.hasText(roleCode)) {
                throw new BizException(400, "请选择角色");
            }
            Long dup = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
            if (dup != null && dup > 0) {
                throw new BizException(400, "该账号已存在");
            }
            u = new SysUser();
            u.setUsername(username);
            u.setPassword(encoder.encode("123456"));
            u.setRoleCode(roleCode);
            u.setStatus(1);
            u.setAvatar("/uploads/seed/avatar/01.jpg");
            u.setCreateTime(LocalDateTime.now());
            u.setDeleted(0);
        } else {
            u = userMapper.selectById(id);
            if (u == null) {
                throw new BizException(404, "用户不存在");
            }
            if (StringUtils.hasText(roleCode)) {
                u.setRoleCode(roleCode);
            }
        }
        if (body.get("realName") != null) {
            u.setRealName(str(body.get("realName")));
        }
        if (body.get("phone") != null) {
            u.setPhone(str(body.get("phone")));
        }
        if (body.get("city") != null) {
            u.setCity(str(body.get("city")));
        }
        if (body.get("avatar") != null) {
            u.setAvatar(str(body.get("avatar")));
        }
        if (body.get("intro") != null) {
            u.setIntro(str(body.get("intro")));
        }
        u.setUpdateTime(LocalDateTime.now());
        if (id == null) {
            userMapper.insert(u);
            return u.getId();
        }
        userMapper.updateById(u);
        return id;
    }

    public void userStatus(Long id, Integer status) {
        Guard.require(Guard.OPS);
        SysUser u = userMapper.selectById(id);
        if (u == null) {
            throw new BizException(404, "用户不存在");
        }
        if (u.getId() == 1L) {
            throw new BizException(400, "初始管理员账号不可禁用");
        }
        u.setStatus(status != null && status == 0 ? 0 : 1);
        u.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(u);
    }

    public void resetPassword(Long id) {
        Guard.require(Guard.OPS);
        SysUser u = userMapper.selectById(id);
        if (u == null) {
            throw new BizException(404, "用户不存在");
        }
        u.setPassword(encoder.encode("123456"));
        u.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(u);
    }

    /* --------------------------- 角色与菜单 --------------------------- */

    public List<SysRole> roles() {
        Guard.require(Guard.OPS);
        return roleMapper.selectList(Wrappers.<SysRole>lambdaQuery().orderByAsc(SysRole::getId));
    }

    public void saveRole(Map<String, Object> body) {
        Guard.require(Guard.OPS);
        Long id = toLong(body.get("id"));
        SysRole r = id == null ? new SysRole() : roleMapper.selectById(id);
        if (r == null) {
            throw new BizException(404, "角色不存在");
        }
        if (StringUtils.hasText(str(body.get("name")))) {
            r.setName(str(body.get("name")));
        }
        if (body.get("permissions") != null) {
            r.setPermissions(str(body.get("permissions")));
        }
        if (body.get("remark") != null) {
            r.setRemark(str(body.get("remark")));
        }
        if (id == null) {
            if (!StringUtils.hasText(str(body.get("code")))) {
                throw new BizException(400, "请填写角色编码");
            }
            r.setCode(str(body.get("code")));
            r.setCreateTime(LocalDateTime.now());
            roleMapper.insert(r);
        } else {
            roleMapper.updateById(r);
        }
    }

    public Map<String, Object> roleMenus(Long roleId) {
        Guard.require(Guard.OPS);
        Map<String, Object> data = new HashMap<>();
        data.put("checked", queryMapper.menuIdsOfRole(roleId));
        data.put("all", menuMapper.selectList(Wrappers.<SysMenu>lambdaQuery()
                .orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId)));
        return data;
    }

    @Transactional
    public void saveRoleMenus(Long roleId, List<Long> menuIds) {
        Guard.require(Guard.OPS);
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(404, "角色不存在");
        }
        if ("OPERATOR".equals(role.getCode())) {
            throw new BizException(400, "平台运营角色的菜单不可裁剪，避免把自己锁在外面");
        }
        roleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null) {
            return;
        }
        for (Long mid : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(mid);
            roleMenuMapper.insert(rm);
        }
    }

    public List<SysMenu> menus() {
        Guard.require(Guard.OPS);
        return menuMapper.selectList(Wrappers.<SysMenu>lambdaQuery()
                .orderByAsc(SysMenu::getSort).orderByAsc(SysMenu::getId));
    }

    public void saveMenu(Map<String, Object> body) {
        Guard.require(Guard.OPS);
        Long id = toLong(body.get("id"));
        SysMenu m = id == null ? new SysMenu() : menuMapper.selectById(id);
        if (m == null) {
            throw new BizException(404, "菜单不存在");
        }
        if (StringUtils.hasText(str(body.get("name")))) {
            m.setName(str(body.get("name")));
        }
        if (body.get("path") != null) {
            m.setPath(str(body.get("path")));
        }
        if (body.get("icon") != null) {
            m.setIcon(str(body.get("icon")));
        }
        if (body.get("parentId") != null) {
            Long pid = toLong(body.get("parentId"));
            if (pid != null && pid.equals(id)) {
                throw new BizException(400, "父级不能选择自己");
            }
            m.setParentId(pid == null ? 0L : pid);
        }
        if (body.get("sort") != null) {
            m.setSort(toInt(body.get("sort")));
        }
        if (body.get("visible") != null) {
            m.setVisible(toInt(body.get("visible")));
        }
        if (id == null) {
            if (m.getParentId() == null) {
                m.setParentId(0L);
            }
            if (m.getSort() == null) {
                m.setSort(10);
            }
            if (m.getVisible() == null) {
                m.setVisible(1);
            }
            m.setCreateTime(LocalDateTime.now());
            menuMapper.insert(m);
        } else {
            menuMapper.updateById(m);
        }
    }

    /* --------------------------- 公告 --------------------------- */

    public PageResult<SysNotice> notices(Integer page, Integer size, Integer status, String keyword) {
        IPage<SysNotice> p = noticeMapper.selectPage(Pages.of(page, size), Wrappers.<SysNotice>lambdaQuery()
                .eq(status != null, SysNotice::getPublishStatus, status)
                .like(StringUtils.hasText(keyword), SysNotice::getTitle, keyword)
                .orderByDesc(SysNotice::getCreateTime));
        return PageResult.of(p);
    }

    public void saveNotice(Map<String, Object> body) {
        Guard.require(Guard.OPS);
        Long id = toLong(body.get("id"));
        SysNotice n = id == null ? new SysNotice() : noticeMapper.selectById(id);
        if (n == null) {
            throw new BizException(404, "公告不存在");
        }
        if (StringUtils.hasText(str(body.get("title")))) {
            n.setTitle(str(body.get("title")));
        }
        if (body.get("content") != null) {
            n.setContent(str(body.get("content")));
        }
        if (body.get("targetRole") != null) {
            String tr = str(body.get("targetRole"));
            n.setTargetRole(StringUtils.hasText(tr) ? tr : null);
        }
        if (body.get("publishStatus") != null) {
            int st = toInt(body.get("publishStatus"));
            n.setPublishStatus(st);
            if (st == 1) {
                n.setPublishAt(LocalDateTime.now());
            }
        }
        if (id == null) {
            n.setCreateBy(1L);
            n.setCreateTime(LocalDateTime.now());
            if (n.getPublishStatus() == null) {
                n.setPublishStatus(0);
            }
            noticeMapper.insert(n);
        } else {
            noticeMapper.updateById(n);
        }
    }

    public void deleteNotice(Long id) {
        Guard.require(Guard.OPS);
        noticeMapper.deleteById(id);
    }

    /* --------------------------- 日志 --------------------------- */

    public PageResult<SysOperationLog> logs(Integer page, Integer size, String keyword) {
        Guard.require(Guard.OPS);
        IPage<SysOperationLog> p = queryMapper.logPage(Pages.of(page, size), keyword);
        return PageResult.of(p);
    }

    /* --------------------------- 工具 --------------------------- */

    private String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private Long toLong(Object v) {
        try {
            return v == null || "".equals(v) ? null : Long.valueOf(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer toInt(Object v) {
        try {
            return v == null || "".equals(v) ? null : Integer.valueOf(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }
}
