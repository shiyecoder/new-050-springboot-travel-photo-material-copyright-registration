package com.lvpai.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lvpai.common.BizException;
import com.lvpai.common.JwtUtil;
import com.lvpai.common.LoginUser;
import com.lvpai.entity.SysMenu;
import com.lvpai.entity.SysRole;
import com.lvpai.entity.SysUser;
import com.lvpai.mapper.QueryMapper;
import com.lvpai.mapper.SysRoleMapper;
import com.lvpai.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录与账号服务。
 *
 * <p>密码 BCrypt（需求 6 安全）；JWT 携带 userId / username / realName / role；
 * 菜单按角色动态下发（需求 3 / 8）。
 */
@Service
public class AuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private QueryMapper queryMapper;

    @Resource
    private JwtUtil jwtUtil;

    private final ObjectMapper json = new ObjectMapper();

    /** 登录：账号密码校验 → 签发 JWT → 返回用户信息与权限点 */
    public Map<String, Object> login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BizException(400, "请输入账号和密码");
        }
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username.trim()));
        if (user == null || !encoder.matches(password, user.getPassword())) {
            throw new BizException(400, "账号或密码不正确");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用，请联系平台运营");
        }
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        String token = jwtUtil.create(user.getId(), user.getUsername(), user.getRealName(), user.getRoleCode());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", userInfo(user));
        data.put("permissions", permissions(user.getRoleCode()));
        return data;
    }

    /** 当前登录人资料 + 角色 + 权限点 */
    public Map<String, Object> profile() {
        SysUser user = userMapper.selectById(LoginUser.id());
        if (user == null) {
            throw new BizException(401, "登录已过期，请重新登录");
        }
        Map<String, Object> data = userInfo(user);
        data.put("permissions", permissions(user.getRoleCode()));
        return data;
    }

    /** 修改资料（姓名、手机、城市、简介、头像） */
    public void updateProfile(Map<String, Object> body) {
        SysUser user = userMapper.selectById(LoginUser.id());
        if (user == null) {
            throw new BizException(401, "登录已过期");
        }
        if (body.get("realName") != null) {
            user.setRealName(String.valueOf(body.get("realName")));
        }
        if (body.get("phone") != null) {
            String phone = String.valueOf(body.get("phone"));
            Long dup = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                    .eq(SysUser::getPhone, phone).ne(SysUser::getId, user.getId()));
            if (dup != null && dup > 0) {
                throw new BizException(400, "该手机号已被其他账号使用");
            }
            user.setPhone(phone);
        }
        if (body.get("city") != null) {
            user.setCity(String.valueOf(body.get("city")));
        }
        if (body.get("intro") != null) {
            user.setIntro(String.valueOf(body.get("intro")));
        }
        if (body.get("avatar") != null) {
            user.setAvatar(String.valueOf(body.get("avatar")));
        }
        userMapper.updateById(user);
    }

    /** 修改密码：校验原密码，新密码至少 6 位 */
    public void changePassword(String oldPassword, String newPassword) {
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new BizException(400, "请输入原密码与新密码");
        }
        if (newPassword.length() < 6) {
            throw new BizException(400, "新密码至少 6 位");
        }
        SysUser user = userMapper.selectById(LoginUser.id());
        if (user == null || !encoder.matches(oldPassword, user.getPassword())) {
            throw new BizException(400, "原密码不正确");
        }
        user.setPassword(encoder.encode(newPassword));
        userMapper.updateById(user);
    }

    /** 注册：只开放摄影师与商用客户两种角色 */
    public void register(Map<String, Object> body) {
        String username = str(body.get("username"));
        String password = str(body.get("password"));
        String roleCode = str(body.get("roleCode"));
        if (!StringUtils.hasText(username) || username.length() < 3) {
            throw new BizException(400, "账号至少 3 位");
        }
        if (!StringUtils.hasText(password) || password.length() < 6) {
            throw new BizException(400, "密码至少 6 位");
        }
        if (!"PHOTOGRAPHER".equals(roleCode) && !"CLIENT".equals(roleCode)) {
            throw new BizException(400, "只支持注册摄影师或商用客户");
        }
        Long exists = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (exists != null && exists > 0) {
            throw new BizException(400, "该账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setRealName(str(body.get("realName")));
        user.setPhone(StringUtils.hasText(str(body.get("phone"))) ? str(body.get("phone")) : null);
        user.setCity(str(body.get("city")));
        user.setIntro(str(body.get("intro")));
        user.setAvatar("/uploads/seed/avatar/01.jpg");
        user.setRoleCode(roleCode);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        userMapper.insert(user);
    }

    /** 当前角色可见菜单，构造成两级树 */
    public List<SysMenu> menus() {
        List<SysMenu> flat = queryMapper.menusByRole(LoginUser.role());
        Map<Long, SysMenu> byId = new LinkedHashMap<>();
        for (SysMenu m : flat) {
            m.setChildren(new ArrayList<>());
            byId.put(m.getId(), m);
        }
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu m : flat) {
            SysMenu parent = byId.get(m.getParentId());
            if (parent != null && m.getParentId() != 0) {
                parent.getChildren().add(m);
            } else {
                tree.add(m);
            }
        }
        return tree;
    }

    private Map<String, Object> userInfo(SysUser u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("realName", u.getRealName());
        m.put("phone", u.getPhone());
        m.put("avatar", u.getAvatar());
        m.put("roleCode", u.getRoleCode());
        m.put("city", u.getCity());
        m.put("intro", u.getIntro());
        m.put("createTime", u.getCreateTime());
        return m;
    }

    private List<String> permissions(String roleCode) {
        SysRole role = roleMapper.selectOne(Wrappers.<SysRole>lambdaQuery().eq(SysRole::getCode, roleCode));
        if (role == null || !StringUtils.hasText(role.getPermissions())) {
            return new ArrayList<>();
        }
        try {
            return json.readValue(role.getPermissions(), new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String str(Object v) {
        return v == null ? null : String.valueOf(v);
    }
}
