-- ============================================================
-- 旅拍素材版权登记与授权系统 · 数据库初始化脚本
-- 项目编号 NEW-050　数据库 new_050　MySQL 8.0 / utf8mb4
-- 表结构对应需求文档第四章；测试数据覆盖三个角色与各业务状态
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DROP DATABASE IF EXISTS `new_050`;
CREATE DATABASE `new_050` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `new_050`;

-- 1. 用户表：统一账号，role_code 区分角色，密码 BCrypt
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(100) NOT NULL COMMENT 'BCrypt 密文',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名 / 企业名称',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像地址',
  `role_code` varchar(30) NOT NULL COMMENT '角色标识 OPERATOR/PHOTOGRAPHER/CLIENT',
  `city` varchar(50) DEFAULT NULL COMMENT '所在城市',
  `intro` varchar(255) DEFAULT NULL COMMENT '简介 / 常用投放场景',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 正常 0 禁用',
  `last_login_at` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_role` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 角色表：权限点 JSON 数组，前端按权限点控制菜单与按钮
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code` varchar(30) NOT NULL COMMENT '角色编码',
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `permissions` text COMMENT '权限点 JSON 数组',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 菜单表：按角色动态下发
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父级 ID，0 为顶级',
  `name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(120) DEFAULT NULL COMMENT '前端路由',
  `icon` varchar(40) DEFAULT NULL COMMENT '图标标识',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `visible` tinyint NOT NULL DEFAULT 1 COMMENT '1 显示 0 隐藏',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 4. 角色菜单关联表
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` bigint NOT NULL COMMENT '角色',
  `menu_id` bigint NOT NULL COMMENT '菜单',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 5. 文件表：统一上传记录，业务表只存 URL
CREATE TABLE `sys_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `biz_type` varchar(30) NOT NULL COMMENT '业务类型',
  `origin_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `storage_path` varchar(500) NOT NULL COMMENT '存储路径',
  `file_size` bigint NOT NULL COMMENT '字节数',
  `mime_type` varchar(100) DEFAULT NULL COMMENT 'MIME 类型',
  `uploader_id` bigint DEFAULT NULL COMMENT '上传人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_biz` (`biz_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 6. 公告表：支持按角色定向推送
CREATE TABLE `sys_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '正文',
  `target_role` varchar(30) DEFAULT NULL COMMENT '目标角色，空表示全体',
  `publish_status` tinyint NOT NULL DEFAULT 0 COMMENT '0 草稿 1 已发布 2 已下线',
  `publish_at` datetime DEFAULT NULL COMMENT '发布时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`publish_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 7. 操作日志表：AOP 统一记录后台写操作
CREATE TABLE `sys_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人',
  `module` varchar(50) NOT NULL COMMENT '模块名',
  `action` varchar(100) NOT NULL COMMENT '操作描述',
  `request_uri` varchar(255) NOT NULL COMMENT '请求地址',
  `request_method` varchar(10) NOT NULL COMMENT '请求方法',
  `params` text COMMENT '入参快照',
  `ip` varchar(64) DEFAULT NULL COMMENT '客户端 IP',
  `cost_ms` int DEFAULT NULL COMMENT '耗时毫秒',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  PRIMARY KEY (`id`),
  KEY `idx_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 8. 作品表：旅拍照片与元信息
CREATE TABLE `artwork` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `artwork_no` varchar(24) NOT NULL COMMENT '登记号 DR-YYYY-NNNN',
  `title` varchar(100) NOT NULL COMMENT '作品名',
  `photographer_id` bigint NOT NULL COMMENT '摄影师',
  `city` varchar(50) NOT NULL COMMENT '拍摄地',
  `shot_date` date DEFAULT NULL COMMENT '拍摄日期',
  `preview_url` varchar(255) NOT NULL COMMENT '预览图（带水印）',
  `original_url` varchar(255) DEFAULT NULL COMMENT '原图（不对外公开）',
  `file_hash` varchar(64) NOT NULL COMMENT '原图 SHA-256',
  `style` varchar(30) DEFAULT NULL COMMENT '风格题材',
  `camera_model` varchar(80) DEFAULT NULL COMMENT '机身镜头',
  `description` varchar(500) DEFAULT NULL COMMENT '作品说明',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 待审 1 已登记 2 驳回',
  `reject_reason` varchar(200) DEFAULT NULL COMMENT '驳回原因',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览数',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_no` (`artwork_no`),
  UNIQUE KEY `uk_hash` (`file_hash`),
  KEY `idx_photographer` (`photographer_id`),
  KEY `idx_status` (`status`),
  KEY `idx_city` (`city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- 9. 授权类型表：按用途定价
CREATE TABLE `license_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `artwork_id` bigint NOT NULL COMMENT '作品',
  `usage_type` tinyint NOT NULL COMMENT '1 个人 2 商用 3 买断',
  `price` decimal(10,2) NOT NULL COMMENT '价格',
  `period_months` int DEFAULT NULL COMMENT '授权期限，买断为空',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 在售 0 下架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_art_usage` (`artwork_id`, `usage_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='授权类型表';

-- 10. 授权订单表：购买记录与授权书
CREATE TABLE `license_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `license_id` bigint NOT NULL COMMENT '授权类型',
  `buyer_id` bigint NOT NULL COMMENT '购买方',
  `usage_desc` varchar(255) NOT NULL COMMENT '具体用途',
  `amount` decimal(10,2) NOT NULL COMMENT '金额',
  `cert_url` varchar(255) DEFAULT NULL COMMENT '授权书地址',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 待付 1 已付 2 已发证',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `start_date` date DEFAULT NULL COMMENT '授权起始日',
  `expire_date` date DEFAULT NULL COMMENT '授权到期日，买断为空',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_buyer` (`buyer_id`),
  KEY `idx_license` (`license_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='授权订单表';

-- 11. 侵权投诉表：凭哈希举证
CREATE TABLE `infringe_report` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `report_no` varchar(32) NOT NULL COMMENT '投诉号',
  `artwork_id` bigint NOT NULL COMMENT '作品',
  `reporter_id` bigint NOT NULL COMMENT '投诉人',
  `url` varchar(500) NOT NULL COMMENT '侵权链接',
  `evidence` text COMMENT '证据说明',
  `suspect_hash` varchar(64) DEFAULT NULL COMMENT '对方文件哈希',
  `hash_match` tinyint NOT NULL DEFAULT 0 COMMENT '1 与登记哈希一致',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 待处理 1 已核实 2 驳回',
  `handle_note` varchar(255) DEFAULT NULL COMMENT '处理结论',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_report_no` (`report_no`),
  KEY `idx_artwork` (`artwork_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='侵权投诉表';

-- 12. 分成结算表：按月给摄影师结算
CREATE TABLE `settlement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `photographer_id` bigint NOT NULL COMMENT '摄影师',
  `month` varchar(7) NOT NULL COMMENT '月份 YYYY-MM',
  `order_count` int NOT NULL COMMENT '订单数',
  `amount` decimal(10,2) NOT NULL COMMENT '成交额',
  `photographer_fee` decimal(10,2) NOT NULL COMMENT '摄影师分成 80%',
  `platform_fee` decimal(10,2) NOT NULL COMMENT '平台服务费 20%',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 待确认 1 已打款',
  `pay_time` datetime DEFAULT NULL COMMENT '打款时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ph_month` (`photographer_id`, `month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分成结算表';

-- ---------------- 初始数据：用户 / 角色 / 菜单 ----------------
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (1, 'admin', '$2a$10$Kb9R4UORCdTXwL.goukkYut1SCq0hC.I1VSMPF8Bw0AQObTBF3YuS', '顾清和', '13700000001', '/uploads/seed/avatar/06.jpg', 'OPERATOR', '上海', '平台运营负责人', 1, '2026-11-02 06:50:00', '2025-02-10 09:00:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (2, 'ops01', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '许南', '13700000002', '/uploads/seed/avatar/05.jpg', 'OPERATOR', '杭州', '版权审核与投诉处理', 1, '2026-11-01 19:22:00', '2025-03-18 10:30:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (10, 'ph01', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '沈墨白', '13800001001', '/uploads/seed/avatar/01.jpg', 'PHOTOGRAPHER', '云南 · 大理', '人文 / 风光｜十年旅拍，专注西南山地与高原湖泊。', 1, '2026-11-01 07:00:00', '2025-03-11 10:20:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (11, 'ph02', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '林知夏', '13800001002', '/uploads/seed/avatar/02.jpg', 'PHOTOGRAPHER', '四川 · 成都', '风光 / 星空｜高原星空与雪山长曝，常驻川西。', 1, '2026-10-29 05:53:00', '2025-04-02 14:36:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (12, 'ph03', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '周野', '13800001003', '/uploads/seed/avatar/03.jpg', 'PHOTOGRAPHER', '福建 · 厦门', '街拍 / 建筑｜城市街巷与骑楼建筑，偏爱雨天。', 1, '2026-10-26 04:46:00', '2025-05-19 09:08:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (13, 'ph04', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '苏晚舟', '13800001004', '/uploads/seed/avatar/04.jpg', 'PHOTOGRAPHER', '浙江 · 杭州', '风光 / 极地｜极地风光与海岛，一年有半年在路上。', 1, '2026-10-23 03:39:00', '2025-06-25 16:44:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (14, 'ph05', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '陈屿', '13800001005', '/uploads/seed/avatar/05.jpg', 'PHOTOGRAPHER', '江西 · 婺源', '人文 / 纪实｜徽派村落与农事纪实，用自然光。', 1, '2026-10-20 02:32:00', '2025-08-07 11:12:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (15, 'ph06', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '顾南舟', '13800001006', '/uploads/seed/avatar/06.jpg', 'PHOTOGRAPHER', '广东 · 广州', '建筑 / 人文｜园林、寺院与古城建筑细节。', 1, '2026-10-17 01:25:00', '2025-09-30 08:55:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (20, 'cl01', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '云图广告', '13900002001', '/uploads/seed/avatar/04.jpg', 'CLIENT', '上海', '品牌海报、线上详情页、短视频封面', 1, '2026-10-31 07:00:00', '2025-04-12 15:40:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (21, 'cl02', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '山海文旅', '13900002002', '/uploads/seed/avatar/05.jpg', 'CLIENT', '成都', '目的地宣传册、景区导览物料', 1, '2026-10-29 04:49:00', '2025-05-12 15:40:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (22, 'cl03', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '拾光民宿', '13900002003', '/uploads/seed/avatar/03.jpg', 'CLIENT', '大理', '民宿详情页、小红书图文', 1, '2026-10-27 02:38:00', '2025-06-12 15:40:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (23, 'cl04', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '远行旅行社', '13900002004', '/uploads/seed/avatar/02.jpg', 'CLIENT', '广州', '线路海报、门店灯箱', 1, '2026-10-25 06:27:00', '2025-07-12 15:40:00');
INSERT INTO sys_user (id, username, password, real_name, phone, avatar, role_code, city, intro, status, last_login_at, create_time) VALUES (24, 'cl05', '$2a$10$ty/OiyylgF82rb0BWuUq4.aZ6BfXcNXl4N/pPUmCGKGYqo5nzWsf2', '栖岸酒店', '13900002005', '/uploads/seed/avatar/06.jpg', 'CLIENT', '杭州', '酒店官网 banner、携程详情页', 1, '2026-10-23 04:16:00', '2025-08-12 15:40:00');
INSERT INTO sys_role (id, code, name, permissions, remark, create_time) VALUES
(1, 'OPERATOR', '平台运营', '["artwork:audit","artwork:list","order:list","settlement:manage","infringe:handle","user:manage","role:manage","menu:manage","notice:manage","log:list"]', '审核登记、处理投诉、结算与系统管理', '2025-02-10 09:00:00'),
(2, 'PHOTOGRAPHER', '摄影师', '["artwork:create","artwork:list","artwork:self","license:set","order:sales","settlement:self","infringe:create","notice:list"]', '上传登记、授权定价、维权与收益', '2025-02-10 09:00:00'),
(3, 'CLIENT', '商用客户', '["artwork:browse","order:create","order:self","cert:download","notice:list"]', '检索作品、购买授权、下载授权书', '2025-02-10 09:00:00');
INSERT INTO sys_menu (id, parent_id, name, path, icon, sort, visible, create_time) VALUES
(1, 0, '运营总览', '/ops/dashboard', 'dashboard', 10, 1, '2025-02-10 09:00:00'),
(2, 0, '版权登记', NULL, NULL, 20, 1, '2025-02-10 09:00:00'),
(21, 2, '登记审核', '/ops/audits', 'stamp', 21, 1, '2025-02-10 09:00:00'),
(22, 2, '作品库', '/ops/artworks', 'image', 22, 1, '2025-02-10 09:00:00'),
(3, 0, '授权交易', NULL, NULL, 30, 1, '2025-02-10 09:00:00'),
(31, 3, '授权订单', '/ops/orders', 'order', 31, 1, '2025-02-10 09:00:00'),
(32, 3, '分成结算', '/ops/settlements', 'coin', 32, 1, '2025-02-10 09:00:00'),
(4, 0, '维权', NULL, NULL, 40, 1, '2025-02-10 09:00:00'),
(41, 4, '侵权投诉', '/ops/infringe', 'shield', 41, 1, '2025-02-10 09:00:00'),
(5, 0, '系统管理', NULL, NULL, 90, 1, '2025-02-10 09:00:00'),
(51, 5, '用户管理', '/ops/users', 'users', 91, 1, '2025-02-10 09:00:00'),
(52, 5, '角色权限', '/ops/roles', 'role', 92, 1, '2025-02-10 09:00:00'),
(53, 5, '菜单管理', '/ops/menus', 'menu', 93, 1, '2025-02-10 09:00:00'),
(54, 5, '公告管理', '/ops/notices', 'bell', 94, 1, '2025-02-10 09:00:00'),
(55, 5, '操作日志', '/ops/logs', 'log', 95, 1, '2025-02-10 09:00:00'),
(6, 0, '工作台', '/ph/home', 'dashboard', 10, 1, '2025-02-10 09:00:00'),
(61, 6, '我的作品', '/ph/artworks', 'image', 11, 1, '2025-02-10 09:00:00'),
(62, 6, '上传登记', '/ph/upload', 'upload', 12, 1, '2025-02-10 09:00:00'),
(63, 6, '授权定价', '/ph/licenses', 'tag', 13, 1, '2025-02-10 09:00:00'),
(64, 6, '授权销售', '/ph/sales', 'order', 14, 1, '2025-02-10 09:00:00'),
(65, 6, '收益结算', '/ph/earnings', 'coin', 15, 1, '2025-02-10 09:00:00'),
(66, 6, '侵权投诉', '/ph/complaints', 'shield', 16, 1, '2025-02-10 09:00:00'),
(67, 6, '公告', '/ph/notices', 'bell', 17, 1, '2025-02-10 09:00:00'),
(7, 0, '作品库', '/cl/gallery', 'image', 10, 1, '2025-02-10 09:00:00'),
(71, 7, '我的授权', '/cl/orders', 'order', 11, 1, '2025-02-10 09:00:00'),
(72, 7, '授权书', '/cl/certs', 'doc', 12, 1, '2025-02-10 09:00:00'),
(73, 7, '公告', '/cl/notices', 'bell', 13, 1, '2025-02-10 09:00:00');
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1),
(1, 2),
(1, 21),
(1, 22),
(1, 3),
(1, 31),
(1, 32),
(1, 4),
(1, 41),
(1, 5),
(1, 51),
(1, 52),
(1, 53),
(1, 54),
(1, 55),
(2, 6),
(2, 61),
(2, 62),
(2, 63),
(2, 64),
(2, 65),
(2, 66),
(2, 67),
(3, 7),
(3, 71),
(3, 72),
(3, 73);

-- ---------------- 作品：18 件，覆盖待审 / 已登记 / 驳回 ----------------
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (101, 'DR-2026-0081', '洱海晨雾', 10, '云南 · 大理', '2026-09-18', '/uploads/seed/work/01.jpg', '/uploads/origin/101.jpg', '9f2c41ab7d0e5b83c4a1e77f2d90b6a3b8c5d1e04f7a92c6de38b50a71c4f2e9', '人文', 'Sony A7R V · 24-70mm F2.8', '清晨六点的洱海，雾未散，渔船刚出港。', 1, NULL, 320, '2026-09-22 11:00:00', '2026-09-21 08:00:00', '2026-09-21 08:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (102, 'DR-2026-0082', '稻城亚丁星空', 11, '四川 · 稻城', '2026-08-22', '/uploads/seed/work/08.jpg', '/uploads/origin/102.jpg', '7d1e0c95a3b8f274c05d9e11b64a8f3c2d70e95b18c4a6f2d39b5e0071c8a4d6', '风光', 'Nikon Z8 · 14-24mm F2.8', '海拔 4600 米的银河，帐燈是唯一光源。', 1, NULL, 367, '2026-08-27 12:00:00', '2026-08-26 09:00:00', '2026-08-26 09:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (103, 'DR-2026-0083', '京都町屋雨巷', 12, '日本 · 京都', '2026-04-06', '/uploads/seed/work/15.jpg', '/uploads/origin/103.jpg', '3ab8f274c05d9e117d1e0c95b8c4a6f24f7a92c6de38b50a71c4f2e99f2c41ab', '街拍', 'Fujifilm X-T5 · 33mm F1.4', '雨后石板路反光，町屋纸灯刚点亮。', 1, NULL, 414, '2026-04-12 13:00:00', '2026-04-11 10:00:00', '2026-04-11 10:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (104, 'DR-2026-0084', '冰岛黑沙滩', 13, '冰岛 · 维克', '2026-03-14', '/uploads/seed/work/06.jpg', '/uploads/origin/104.jpg', 'c05d9e11b64a8f3c3ab8f2747d1e0c952d90b6a3b8c5d1e04f7a92c6de38b50a', '风光', 'Canon R5 · 16-35mm F2.8', '玄武岩柱与浪雾，长曝 4 秒。', 1, NULL, 461, '2026-03-21 14:00:00', '2026-03-20 11:00:00', '2026-03-20 11:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (105, 'DR-2026-0085', '大理古城黄昏', 10, '云南 · 大理', '2026-07-09', '/uploads/seed/work/13.jpg', '/uploads/origin/105.jpg', '4f7a92c6de38b50a9f2c41ab7d0e5b83b6a3b8c5d1e0c95a3b8f274c05d9e11', '人文', 'Sony A7R V · 70-200mm F2.8', '苍山落日压在青瓦屋脊上。', 1, NULL, 508, '2026-07-17 15:00:00', '2026-07-16 12:00:00', '2026-07-16 12:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (106, 'DR-2026-0086', '青海湖油菜花', 11, '青海 · 青海湖', '2026-07-21', '/uploads/seed/work/04.jpg', '/uploads/origin/106.jpg', 'b8c5d1e04f7a92c67d0e5b839f2c41abc4a1e77f2d90b6a3de38b50a71c4f2e9', '风光', 'Nikon Z8 · 24-70mm F2.8', '七月花期，湖蓝与花黄对撞。', 1, NULL, 555, '2026-07-30 16:00:00', '2026-07-29 13:00:00', '2026-07-29 13:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (107, 'DR-2026-0087', '圣托里尼蓝顶', 12, '希腊 · 圣托里尼', '2026-05-30', '/uploads/seed/work/11.jpg', '/uploads/origin/107.jpg', '2d90b6a3b8c5d1e04f7a92c6de38b50a9f2c41ab7d0e5b83c4a1e77f71c8a4d6', '建筑', 'Fujifilm X-T5 · 16mm F1.4', '正午强光下的白墙蓝顶与爱琴海。', 1, NULL, 602, '2026-06-03 17:00:00', '2026-06-02 14:00:00', '2026-06-02 14:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (108, 'DR-2026-0088', '维港夜色', 13, '中国香港', '2026-02-18', '/uploads/seed/work/02.jpg', '/uploads/origin/108.jpg', 'de38b50a71c4f2e92d90b6a3b8c5d1e07d0e5b83c4a1e77f3ab8f274c05d9e11', '街拍', 'Canon R5 · 24-105mm F4', '蓝调时刻的海湾天际线，长曝 8 秒。', 1, NULL, 649, '2026-02-23 18:00:00', '2026-02-22 15:00:00', '2026-02-22 15:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (109, 'DR-2026-0089', '婺源晒秋', 14, '江西 · 婺源', '2026-10-12', '/uploads/seed/work/09.jpg', '/uploads/origin/109.jpg', '71c4f2e99f2c41abde38b50a2d90b6a3c05d9e11b64a8f3c4f7a92c6b8c5d1e0', '人文', 'Sony A7M4 · 35mm F1.8', '屋顶竹匾晒红辣椒与黄菊，俯拍。', 1, NULL, 696, '2026-10-18 11:00:00', '2026-10-17 08:00:00', '2026-10-17 08:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (110, 'DR-2026-0090', '呼伦贝尔牧歌', 11, '内蒙古 · 呼伦贝尔', '2026-08-03', '/uploads/seed/work/16.jpg', '/uploads/origin/110.jpg', 'e92d90b6a3b8c5d171c4f2e99f2c41ab7d0e5b83c4a1e77f2d90b6a3de38b50a', '风光', 'Nikon Z8 · 70-200mm F2.8', '莫日格勒河曲与远处羊群。', 1, NULL, 743, '2026-08-10 12:00:00', '2026-08-09 09:00:00', '2026-08-09 09:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (111, 'DR-2026-0091', '清迈天灯', 15, '泰国 · 清迈', '2026-11-01', '/uploads/seed/work/07.jpg', '/uploads/origin/111.jpg', 'a3b8f274c05d9e11e92d90b6a3b8c5d19f2c41ab7d0e5b8371c4f2e94f7a92c6', '人文', 'Sony A7M4 · 24mm F1.4', '天灯节，灯群升空的十分钟。', 1, NULL, 790, '2026-11-02 06:30:00', '2026-11-02 01:00:00', '2026-11-02 01:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (112, 'DR-2026-0092', '阿拉斯加极光', 13, '美国 · 费尔班克斯', '2026-01-27', '/uploads/seed/work/14.jpg', '/uploads/origin/112.jpg', 'c4a1e77f2d90b6a3a3b8f274c05d9e11de38b50a71c4f2e92d90b6a39f2c41ab', '风光', 'Canon R5 · 15-35mm F2.8', '零下 28 度，极光爆发持续四十分钟。', 1, NULL, 837, '2026-02-05 14:00:00', '2026-02-04 11:00:00', '2026-02-04 11:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (113, 'DR-2026-0093', '鼓浪屿骑楼', 12, '福建 · 厦门', '2026-06-11', '/uploads/seed/work/05.jpg', '/uploads/origin/113.jpg', 'b64a8f3c2d70e95b18c4a6f2d39b5e00103ab8f274c05d9e117d1e0c95a3b8f2', '建筑', 'Fujifilm X-T5 · 23mm F2', '南洋骑楼连廊与热带绿植。', 0, NULL, 884, NULL, '2026-06-14 12:00:00', '2026-06-14 12:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (114, 'DR-2026-0094', '川西红石滩', 11, '四川 · 川西', '2026-09-02', '/uploads/seed/work/12.jpg', '/uploads/origin/114.jpg', '18c4a6f2d39b5e0071c8a4d6b64a8f3ce92d90b6a3b8c5d171c4f2e99f2c41ab', '风光', 'Nikon Z8 · 14-24mm F2.8', '溪流与红石，阴天柔光更显层次。', 0, NULL, 931, NULL, '2026-09-06 13:00:00', '2026-09-06 13:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (115, 'DR-2026-0095', '苏州园林漏窗', 15, '江苏 · 苏州', '2026-10-04', '/uploads/seed/work/03.jpg', '/uploads/origin/115.jpg', 'd39b5e0071c8a4d6b64a8f3c18c4a6f2113ab8f274c05d9e11c05d9e117d1e0c', '建筑', 'Sony A7M4 · 50mm F1.8', '白墙花窗与竹影，极简构图。', 0, NULL, 978, NULL, '2026-10-09 14:00:00', '2026-10-09 14:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (116, 'DR-2026-0096', '霞浦滩涂晨捕', 14, '福建 · 霞浦', '2026-10-28', '/uploads/seed/work/10.jpg', '/uploads/origin/116.jpg', '6a3b8c5d1e0c95a3b8f274c05d9e11e0c05d9e11b64a8f3c7d1e0c95a3b8f27', '人文', 'Sony A7M4 · 70-200mm F4', '日出前滩涂竹竿阵与倒影。', 0, NULL, 1025, NULL, '2026-11-02 02:00:00', '2026-11-02 02:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (117, 'DR-2026-0097', '京都古寺枫庭', 16, '日本 · 京都', '2026-11-01', '/uploads/seed/work/01.jpg', '/uploads/origin/117.jpg', '0117d1e0c95a3b8f26a3b8c5d1e0c95a3118c4a6f2d39b5e00b64a8f3c2d70e9', '建筑', 'Sony A7R V · 35mm F1.4', '枫叶映木廊，等待复核。', 2, '拍摄信息不完整，无法核对权属', 1072, '2026-11-02 06:24:00', '2026-11-02 01:00:00', '2026-11-02 01:00:00');
INSERT INTO artwork (id, artwork_no, title, photographer_id, city, shot_date, preview_url, original_url, file_hash, style, camera_model, description, status, reject_reason, view_count, audit_time, create_time, update_time) VALUES (118, 'DR-2026-0098', '鸣沙驼影', 16, '甘肃 · 敦煌', '2026-10-30', '/uploads/seed/work/08.jpg', '/uploads/origin/118.jpg', '00b64a8f3c2d70e95b18c4a6f2d39b5e0118c4a6f2d39b5e0071c8a4d6b64a8f', '风光', 'Sony A7R V · 70-200mm F2.8', '沙丘曲线与驼队剪影，日落。', 2, '人像作品缺少肖像授权，请补充后重新提交', 1119, '2026-11-02 06:23:00', '2026-11-02 00:00:00', '2026-11-02 00:00:00');
-- ---------------- 授权类型：每件作品 2-3 档 ----------------
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (1, 101, 1, 380, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (2, 101, 2, 1280, 24, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (3, 101, 3, 5360, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (4, 102, 1, 440, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (5, 102, 2, 1460, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (6, 102, 3, 6080, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (7, 103, 1, 500, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (8, 103, 2, 1640, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (9, 103, 3, 6800, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (10, 104, 1, 560, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (11, 104, 2, 1820, 24, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (12, 104, 3, 7520, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (13, 105, 1, 620, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (14, 105, 2, 2000, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (15, 105, 3, 8240, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (16, 106, 1, 380, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (17, 106, 2, 1280, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (18, 106, 3, 5360, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (19, 107, 1, 440, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (20, 107, 2, 1460, 24, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (21, 107, 3, 6080, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (22, 108, 1, 500, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (23, 108, 2, 1640, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (24, 108, 3, 6800, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (25, 109, 1, 560, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (26, 109, 2, 1820, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (27, 109, 3, 7520, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (28, 110, 1, 620, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (29, 110, 2, 2000, 24, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (30, 110, 3, 8240, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (31, 111, 1, 380, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (32, 111, 2, 1280, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (33, 111, 3, 5360, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (34, 112, 1, 440, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (35, 112, 2, 1460, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (36, 112, 3, 6080, NULL, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (37, 117, 1, 440, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (38, 117, 2, 1460, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (39, 117, 3, 6080, NULL, 0);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (40, 118, 1, 500, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (41, 118, 2, 1640, 12, 1);
INSERT INTO license_type (id, artwork_id, usage_type, price, period_months, status) VALUES (42, 118, 3, 6800, NULL, 0);
-- ---------------- 授权订单：2026-05 ~ 2026-11，覆盖三种状态 ----------------
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (1, 'LP202605020001', 1, 20, '2026 冬季民宿推广海报，线上投放', 380, '/api/license/cert/LP202605020001', 2, '2026-05-02 09:12:00', '2026-05-02', '2027-04-27', '2026-05-02 09:00:00', '2026-05-02 09:00:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (2, 'LP202606050001', 23, 21, '目的地宣传册内页，印刷 5000 份', 1640, '/api/license/cert/LP202606050001', 2, '2026-06-05 10:26:00', '2026-06-05', '2027-05-31', '2026-06-05 10:13:00', '2026-06-05 10:13:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (3, 'LP202607080001', 8, 22, '品牌官网 banner，投放 6 个月', 1640, '/api/license/cert/LP202607080001', 2, '2026-07-08 11:40:00', '2026-07-08', '2027-07-03', '2026-07-08 11:26:00', '2026-07-08 11:26:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (4, 'LP202608110001', 29, 23, '小红书图文与短视频封面', 2000, '/api/license/cert/LP202608110001', 2, '2026-08-11 12:54:00', '2026-08-11', '2028-07-31', '2026-08-11 12:39:00', '2026-08-11 12:39:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (5, 'LP202609140001', 14, 24, '景区导览牌与门店灯箱', 2000, '/api/license/cert/LP202609140001', 2, '2026-09-14 14:08:00', '2026-09-14', '2027-09-09', '2026-09-14 13:52:00', '2026-09-14 13:52:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (6, 'LP202610170001', 35, 20, '酒店详情页头图，线上渠道', 1460, '/api/license/cert/LP202610170001', 2, '2026-10-17 14:22:00', '2026-10-17', '2027-10-12', '2026-10-17 14:05:00', '2026-10-17 14:05:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (7, 'LP202611010001', 20, 21, '旅行社线路海报，门店展示', 1460, NULL, 0, NULL, NULL, NULL, '2026-11-01 14:18:00', '2026-11-01 14:18:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (8, 'LP202605230001', 4, 22, '品牌年度报告插图', 440, '/api/license/cert/LP202605230001', 2, '2026-05-23 16:50:00', '2026-05-23', '2027-05-18', '2026-05-23 16:31:00', '2026-05-23 16:31:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (9, 'LP202606260001', 26, 23, '2026 冬季民宿推广海报，线上投放', 1820, '/api/license/cert/LP202606260001', 2, '2026-06-26 18:04:00', '2026-06-26', '2027-06-21', '2026-06-26 17:44:00', '2026-06-26 17:44:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (10, 'LP202607040001', 11, 24, '目的地宣传册内页，印刷 5000 份', 1820, '/api/license/cert/LP202607040001', 2, '2026-07-04 19:18:00', '2026-07-04', '2028-06-23', '2026-07-04 18:57:00', '2026-07-04 18:57:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (11, 'LP202608070001', 32, 20, '品牌官网 banner，投放 6 个月', 1280, '/api/license/cert/LP202608070001', 2, '2026-08-07 19:32:00', '2026-08-07', '2027-08-02', '2026-08-07 19:10:00', '2026-08-07 19:10:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (12, 'LP202609100001', 18, 21, '小红书图文与短视频封面', 5360, '/api/license/cert/LP202609100001', 2, '2026-09-10 09:46:00', '2026-09-10', NULL, '2026-09-10 09:23:00', '2026-09-10 09:23:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (13, 'LP202610130001', 2, 22, '景区导览牌与门店灯箱', 1280, NULL, 0, NULL, NULL, NULL, '2026-10-13 10:36:00', '2026-10-13 10:36:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (14, 'LP202611010002', 23, 23, '酒店详情页头图，线上渠道', 1640, NULL, 1, '2026-11-01 12:14:00', '2026-11-01', '2027-10-27', '2026-11-01 11:49:00', '2026-11-01 11:49:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (15, 'LP202605190001', 7, 24, '旅行社线路海报，门店展示', 500, '/api/license/cert/LP202605190001', 2, '2026-05-19 12:28:00', '2026-05-19', '2027-05-14', '2026-05-19 12:02:00', '2026-05-19 12:02:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (16, 'LP202606220001', 29, 20, '品牌年度报告插图', 2000, '/api/license/cert/LP202606220001', 2, '2026-06-22 13:42:00', '2026-06-22', '2028-06-11', '2026-06-22 13:15:00', '2026-06-22 13:15:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (17, 'LP202607250001', 14, 21, '2026 冬季民宿推广海报，线上投放', 2000, '/api/license/cert/LP202607250001', 2, '2026-07-25 14:56:00', '2026-07-25', '2027-07-20', '2026-07-25 14:28:00', '2026-07-25 14:28:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (18, 'LP202608030001', 35, 22, '目的地宣传册内页，印刷 5000 份', 1460, '/api/license/cert/LP202608030001', 2, '2026-08-03 16:10:00', '2026-08-03', '2027-07-29', '2026-08-03 15:41:00', '2026-08-03 15:41:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (19, 'LP202609060001', 20, 23, '品牌官网 banner，投放 6 个月', 1460, '/api/license/cert/LP202609060001', 2, '2026-09-06 17:24:00', '2026-09-06', '2028-08-26', '2026-09-06 16:54:00', '2026-09-06 16:54:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (20, 'LP202610090001', 5, 24, '小红书图文与短视频封面', 1460, NULL, 1, '2026-10-09 17:38:00', '2026-10-09', '2027-10-04', '2026-10-09 17:07:00', '2026-10-09 17:07:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (21, 'LP202611010003', 26, 20, '景区导览牌与门店灯箱', 1820, '/api/license/cert/LP202611010003', 2, '2026-11-01 08:52:00', '2026-11-01', '2027-10-27', '2026-11-01 08:20:00', '2026-11-01 08:20:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (22, 'LP202605150001', 10, 21, '酒店详情页头图，线上渠道', 560, '/api/license/cert/LP202605150001', 2, '2026-05-15 20:06:00', '2026-05-15', '2027-05-10', '2026-05-15 19:33:00', '2026-05-15 19:33:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (23, 'LP202606180001', 33, 22, '旅行社线路海报，门店展示', 5360, '/api/license/cert/LP202606180001', 2, '2026-06-18 10:20:00', '2026-06-18', NULL, '2026-06-18 09:46:00', '2026-06-18 09:46:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (24, 'LP202607210001', 17, 23, '品牌年度报告插图', 1280, '/api/license/cert/LP202607210001', 2, '2026-07-21 11:34:00', '2026-07-21', '2027-07-16', '2026-07-21 10:59:00', '2026-07-21 10:59:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (25, 'LP202608240001', 2, 24, '2026 冬季民宿推广海报，线上投放', 1280, '/api/license/cert/LP202608240001', 2, '2026-08-24 11:48:00', '2026-08-24', '2028-08-13', '2026-08-24 11:12:00', '2026-08-24 11:12:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (26, 'LP202609020001', 23, 20, '目的地宣传册内页，印刷 5000 份', 1640, '/api/license/cert/LP202609020001', 2, '2026-09-02 13:02:00', '2026-09-02', '2027-08-28', '2026-09-02 12:25:00', '2026-09-02 12:25:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (27, 'LP202610050001', 8, 21, '品牌官网 banner，投放 6 个月', 1640, '/api/license/cert/LP202610050001', 2, '2026-10-05 14:16:00', '2026-10-05', '2027-09-30', '2026-10-05 13:38:00', '2026-10-05 13:38:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (28, 'LP202611010004', 29, 22, '小红书图文与短视频封面', 2000, NULL, 0, NULL, NULL, NULL, '2026-11-01 15:51:00', '2026-11-01 15:51:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (29, 'LP202605110001', 13, 23, '景区导览牌与门店灯箱', 620, '/api/license/cert/LP202605110001', 2, '2026-05-11 15:44:00', '2026-05-11', '2027-05-06', '2026-05-11 15:04:00', '2026-05-11 15:04:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (30, 'LP202606140001', 35, 24, '酒店详情页头图，线上渠道', 1460, '/api/license/cert/LP202606140001', 2, '2026-06-14 16:58:00', '2026-06-14', '2027-06-09', '2026-06-14 16:17:00', '2026-06-14 16:17:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (31, 'LP202607170001', 20, 20, '旅行社线路海报，门店展示', 1460, '/api/license/cert/LP202607170001', 2, '2026-07-17 18:12:00', '2026-07-17', '2028-07-06', '2026-07-17 17:30:00', '2026-07-17 17:30:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (32, 'LP202608200001', 5, 21, '品牌年度报告插图', 1460, '/api/license/cert/LP202608200001', 2, '2026-08-20 19:26:00', '2026-08-20', '2027-08-15', '2026-08-20 18:43:00', '2026-08-20 18:43:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (33, 'LP202609230001', 26, 22, '2026 冬季民宿推广海报，线上投放', 1820, '/api/license/cert/LP202609230001', 2, '2026-09-23 20:40:00', '2026-09-23', '2027-09-18', '2026-09-23 19:56:00', '2026-09-23 19:56:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (34, 'LP202610260001', 12, 23, '目的地宣传册内页，印刷 5000 份', 7520, NULL, 0, NULL, NULL, NULL, '2026-10-26 09:09:00', '2026-10-26 09:09:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (35, 'LP202611010005', 32, 24, '品牌官网 banner，投放 6 个月', 1280, NULL, 1, '2026-11-01 13:08:00', '2026-11-01', '2027-10-27', '2026-11-01 12:22:00', '2026-11-01 12:22:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (36, 'LP202605070001', 16, 20, '小红书图文与短视频封面', 380, '/api/license/cert/LP202605070001', 2, '2026-05-07 12:22:00', '2026-05-07', '2027-05-02', '2026-05-07 11:35:00', '2026-05-07 11:35:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (37, 'LP202606100001', 2, 21, '景区导览牌与门店灯箱', 1280, '/api/license/cert/LP202606100001', 2, '2026-06-10 13:36:00', '2026-06-10', '2028-05-30', '2026-06-10 12:48:00', '2026-06-10 12:48:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (38, 'LP202607130001', 23, 22, '酒店详情页头图，线上渠道', 1640, '/api/license/cert/LP202607130001', 2, '2026-07-13 13:50:00', '2026-07-13', '2027-07-08', '2026-07-13 13:01:00', '2026-07-13 13:01:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (39, 'LP202608160001', 8, 23, '旅行社线路海报，门店展示', 1640, '/api/license/cert/LP202608160001', 2, '2026-08-16 15:04:00', '2026-08-16', '2027-08-11', '2026-08-16 14:14:00', '2026-08-16 14:14:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (40, 'LP202609190001', 29, 24, '品牌年度报告插图', 2000, '/api/license/cert/LP202609190001', 2, '2026-09-19 16:18:00', '2026-09-19', '2028-09-08', '2026-09-19 15:27:00', '2026-09-19 15:27:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (41, 'LP202610220001', 14, 20, '2026 冬季民宿推广海报，线上投放', 2000, NULL, 1, '2026-10-22 16:52:00', '2026-10-22', '2027-10-17', '2026-10-22 16:40:00', '2026-10-22 16:40:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (42, 'LP202611010006', 35, 21, '目的地宣传册内页，印刷 5000 份', 1460, '/api/license/cert/LP202611010006', 2, '2026-11-01 10:06:00', '2026-11-01', '2027-10-27', '2026-11-01 09:53:00', '2026-11-01 09:53:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (43, 'LP202605030001', 19, 22, '品牌官网 banner，投放 6 个月', 440, '/api/license/cert/LP202605030001', 2, '2026-05-03 18:20:00', '2026-05-03', '2027-04-28', '2026-05-03 18:06:00', '2026-05-03 18:06:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (44, 'LP202606060001', 5, 23, '小红书图文与短视频封面', 1460, '/api/license/cert/LP202606060001', 2, '2026-06-06 19:34:00', '2026-06-06', '2027-06-01', '2026-06-06 19:19:00', '2026-06-06 19:19:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (45, 'LP202607090001', 27, 24, '景区导览牌与门店灯箱', 7520, '/api/license/cert/LP202607090001', 2, '2026-07-09 09:48:00', '2026-07-09', NULL, '2026-07-09 09:32:00', '2026-07-09 09:32:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (46, 'LP202608120001', 11, 20, '酒店详情页头图，线上渠道', 1820, '/api/license/cert/LP202608120001', 2, '2026-08-12 11:02:00', '2026-08-12', '2028-08-01', '2026-08-12 10:45:00', '2026-08-12 10:45:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (47, 'LP202609150001', 32, 21, '旅行社线路海报，门店展示', 1280, '/api/license/cert/LP202609150001', 2, '2026-09-15 12:16:00', '2026-09-15', '2027-09-10', '2026-09-15 11:58:00', '2026-09-15 11:58:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (48, 'LP202610180001', 17, 22, '品牌年度报告插图', 1280, '/api/license/cert/LP202610180001', 2, '2026-10-18 12:30:00', '2026-10-18', '2027-10-13', '2026-10-18 12:11:00', '2026-10-18 12:11:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (49, 'LP202611010007', 2, 23, '2026 冬季民宿推广海报，线上投放', 1280, NULL, 0, NULL, NULL, NULL, '2026-11-01 16:24:00', '2026-11-01 16:24:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (50, 'LP202605240001', 22, 24, '目的地宣传册内页，印刷 5000 份', 500, '/api/license/cert/LP202605240001', 2, '2026-05-24 14:58:00', '2026-05-24', '2027-05-19', '2026-05-24 14:37:00', '2026-05-24 14:37:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (51, 'LP202606020001', 8, 20, '品牌官网 banner，投放 6 个月', 1640, '/api/license/cert/LP202606020001', 2, '2026-06-02 16:12:00', '2026-06-02', '2027-05-28', '2026-06-02 15:50:00', '2026-06-02 15:50:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (52, 'LP202607050001', 29, 21, '小红书图文与短视频封面', 2000, '/api/license/cert/LP202607050001', 2, '2026-07-05 16:26:00', '2026-07-05', '2028-06-24', '2026-07-05 16:03:00', '2026-07-05 16:03:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (53, 'LP202608080001', 14, 22, '景区导览牌与门店灯箱', 2000, '/api/license/cert/LP202608080001', 2, '2026-08-08 17:40:00', '2026-08-08', '2027-08-03', '2026-08-08 17:16:00', '2026-08-08 17:16:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (54, 'LP202609110001', 35, 23, '酒店详情页头图，线上渠道', 1460, '/api/license/cert/LP202609110001', 2, '2026-09-11 18:54:00', '2026-09-11', '2027-09-06', '2026-09-11 18:29:00', '2026-09-11 18:29:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (55, 'LP202610140001', 20, 24, '旅行社线路海报，门店展示', 1460, NULL, 0, NULL, NULL, NULL, '2026-10-14 19:42:00', '2026-10-14 19:42:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (56, 'LP202611010008', 6, 20, '品牌年度报告插图', 6080, NULL, 1, '2026-11-01 14:22:00', '2026-11-01', NULL, '2026-11-01 13:55:00', '2026-11-01 13:55:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (57, 'LP202605200001', 25, 21, '2026 冬季民宿推广海报，线上投放', 560, '/api/license/cert/LP202605200001', 2, '2026-05-20 10:36:00', '2026-05-20', '2027-05-15', '2026-05-20 10:08:00', '2026-05-20 10:08:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (58, 'LP202606230001', 11, 22, '目的地宣传册内页，印刷 5000 份', 1820, '/api/license/cert/LP202606230001', 2, '2026-06-23 11:50:00', '2026-06-23', '2028-06-12', '2026-06-23 11:21:00', '2026-06-23 11:21:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (59, 'LP202607260001', 32, 23, '品牌官网 banner，投放 6 个月', 1280, '/api/license/cert/LP202607260001', 2, '2026-07-26 13:04:00', '2026-07-26', '2027-07-21', '2026-07-26 12:34:00', '2026-07-26 12:34:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (60, 'LP202608040001', 17, 24, '小红书图文与短视频封面', 1280, '/api/license/cert/LP202608040001', 2, '2026-08-04 14:18:00', '2026-08-04', '2027-07-30', '2026-08-04 13:47:00', '2026-08-04 13:47:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (61, 'LP202609070001', 2, 20, '景区导览牌与门店灯箱', 1280, '/api/license/cert/LP202609070001', 2, '2026-09-07 14:32:00', '2026-09-07', '2028-08-27', '2026-09-07 14:00:00', '2026-09-07 14:00:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (62, 'LP202610100001', 23, 21, '酒店详情页头图，线上渠道', 1640, NULL, 1, '2026-10-10 15:46:00', '2026-10-10', '2027-10-05', '2026-10-10 15:13:00', '2026-10-10 15:13:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (63, 'LP202611010009', 8, 22, '旅行社线路海报，门店展示', 1640, '/api/license/cert/LP202611010009', 2, '2026-11-01 11:00:00', '2026-11-01', '2027-10-27', '2026-11-01 10:26:00', '2026-11-01 10:26:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (64, 'LP202605160001', 28, 23, '品牌年度报告插图', 620, '/api/license/cert/LP202605160001', 2, '2026-05-16 18:14:00', '2026-05-16', '2027-05-11', '2026-05-16 17:39:00', '2026-05-16 17:39:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (65, 'LP202606190001', 14, 24, '2026 冬季民宿推广海报，线上投放', 2000, '/api/license/cert/LP202606190001', 2, '2026-06-19 19:28:00', '2026-06-19', '2027-06-14', '2026-06-19 18:52:00', '2026-06-19 18:52:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (66, 'LP202607220001', 35, 20, '目的地宣传册内页，印刷 5000 份', 1460, '/api/license/cert/LP202607220001', 2, '2026-07-22 19:42:00', '2026-07-22', '2027-07-17', '2026-07-22 19:05:00', '2026-07-22 19:05:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (67, 'LP202608250001', 21, 21, '品牌官网 banner，投放 6 个月', 6080, '/api/license/cert/LP202608250001', 2, '2026-08-25 09:56:00', '2026-08-25', NULL, '2026-08-25 09:18:00', '2026-08-25 09:18:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (68, 'LP202609030001', 5, 22, '小红书图文与短视频封面', 1460, '/api/license/cert/LP202609030001', 2, '2026-09-03 11:10:00', '2026-09-03', '2027-08-29', '2026-09-03 10:31:00', '2026-09-03 10:31:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (69, 'LP202610060001', 26, 23, '景区导览牌与门店灯箱', 1820, '/api/license/cert/LP202610060001', 2, '2026-10-06 12:24:00', '2026-10-06', '2027-10-01', '2026-10-06 11:44:00', '2026-10-06 11:44:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (70, 'LP202611010010', 11, 24, '酒店详情页头图，线上渠道', 1820, NULL, 0, NULL, NULL, NULL, '2026-11-01 17:57:00', '2026-11-01 17:57:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (71, 'LP202605120001', 31, 20, '旅行社线路海报，门店展示', 380, '/api/license/cert/LP202605120001', 2, '2026-05-12 13:52:00', '2026-05-12', '2027-05-07', '2026-05-12 13:10:00', '2026-05-12 13:10:00');
INSERT INTO license_order (id, order_no, license_id, buyer_id, usage_desc, amount, cert_url, status, pay_time, start_date, expire_date, create_time, update_time) VALUES (72, 'LP202606150001', 17, 21, '品牌年度报告插图', 1280, '/api/license/cert/LP202606150001', 2, '2026-06-15 15:06:00', '2026-06-15', '2027-06-10', '2026-06-15 14:23:00', '2026-06-15 14:23:00');
-- ---------------- 侵权投诉：待处理 / 已核实 / 驳回 ----------------
INSERT INTO infringe_report (id, report_no, artwork_id, reporter_id, url, evidence, suspect_hash, hash_match, status, handle_note, handle_time, create_time) VALUES (1, 'RP20261102001', 101, 10, 'https://mp.weixin.qq.com/s/8f2c41ab7d0e5b83', '对方公众号推文使用原图，未署名未授权', '9f2c41ab7d0e5b83c4a1e77f2d90b6a3b8c5d1e04f7a92c6de38b50a71c4f2e9', 1, 0, NULL, NULL, '2026-11-02 06:40:00');
INSERT INTO infringe_report (id, report_no, artwork_id, reporter_id, url, evidence, suspect_hash, hash_match, status, handle_note, handle_time, create_time) VALUES (2, 'RP20261101002', 104, 13, 'https://www.toutiao.com/a/7318294056', '头条号文章配图，裁掉了水印', '5b18c4a6f2d39b5e0071c8a4d6b64a8f3ce92d90b6a3b8c5d171c4f2e99f2c41', 0, 0, NULL, NULL, '2026-11-01 18:41:00');
INSERT INTO infringe_report (id, report_no, artwork_id, reporter_id, url, evidence, suspect_hash, hash_match, status, handle_note, handle_time, create_time) VALUES (3, 'RP20261028003', 109, 14, 'https://weibo.com/5972846102/OC9x2', '微博博主用作商业推广，已截图存证', '71c4f2e99f2c41abde38b50a2d90b6a3c05d9e11b64a8f3c4f7a92c6b8c5d1e0', 1, 1, '已核实，侵权方于 10-30 下架并致歉，平台记录在案', '2026-10-30 11:20:00', '2026-10-28 11:05:00');
INSERT INTO infringe_report (id, report_no, artwork_id, reporter_id, url, evidence, suspect_hash, hash_match, status, handle_note, handle_time, create_time) VALUES (4, 'RP20261022004', 108, 13, 'https://www.xiaohongshu.com/explore/6721ab', '笔记封面图，与登记作品高度相似', 'de38b50a71c4f2e92d90b6a3b8c5d1e07d0e5b83c4a1e77f3ab8f274c05d9e11', 1, 1, '已核实，笔记已删除，授权销售恢复', '2026-10-24 15:02:00', '2026-10-22 20:12:00');
INSERT INTO infringe_report (id, report_no, artwork_id, reporter_id, url, evidence, suspect_hash, hash_match, status, handle_note, handle_time, create_time) VALUES (5, 'RP20261015005', 103, 12, 'https://www.douban.com/note/849201', '豆瓣日记配图，疑似二次上传', 'd1e0c95a3b8f274c05d9e11b64a8f3c2d70e95b18c4a6f2d39b5e0071c8a4d6', 0, 2, '哈希不一致，无法认定为同一原图，驳回', '2026-10-17 09:40:00', '2026-10-15 13:26:00');
INSERT INTO infringe_report (id, report_no, artwork_id, reporter_id, url, evidence, suspect_hash, hash_match, status, handle_note, handle_time, create_time) VALUES (6, 'RP20261009006', 112, 13, 'https://www.zhihu.com/question/620183', '回答中使用了极光原图', 'c4a1e77f2d90b6a3a3b8f274c05d9e11de38b50a71c4f2e92d90b6a39f2c41ab', 1, 1, '已核实，答主已替换配图', '2026-10-11 10:15:00', '2026-10-09 22:38:00');
-- ---------------- 分成结算：按月归集，摄影师 80% ----------------
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (1, 10, '2026-05', 2, 1000.0, 800.0, 200.0, 1, '2026-06-05 10:30:00', '2026-06-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (2, 11, '2026-05', 3, 1440.0, 1152.0, 288.0, 1, '2026-06-05 10:30:00', '2026-06-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (3, 12, '2026-05', 2, 940.0, 752.0, 188.0, 1, '2026-06-05 10:30:00', '2026-06-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (4, 13, '2026-05', 2, 1060.0, 848.0, 212.0, 1, '2026-06-05 10:30:00', '2026-06-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (5, 14, '2026-05', 1, 560.0, 448.0, 112.0, 1, '2026-06-05 10:30:00', '2026-06-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (6, 15, '2026-05', 1, 380.0, 304.0, 76.0, 1, '2026-06-05 10:30:00', '2026-06-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (7, 10, '2026-06', 2, 3280.0, 2624.0, 656.0, 1, '2026-07-05 10:30:00', '2026-07-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (8, 11, '2026-06', 3, 4740.0, 3792.0, 948.0, 1, '2026-07-05 10:30:00', '2026-07-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (9, 12, '2026-06', 1, 1640.0, 1312.0, 328.0, 1, '2026-07-05 10:30:00', '2026-07-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (10, 13, '2026-06', 3, 4920.0, 3936.0, 984.0, 1, '2026-07-05 10:30:00', '2026-07-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (11, 14, '2026-06', 1, 1820.0, 1456.0, 364.0, 1, '2026-07-05 10:30:00', '2026-07-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (12, 15, '2026-06', 1, 5360.0, 4288.0, 1072.0, 1, '2026-07-05 10:30:00', '2026-07-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (13, 10, '2026-07', 1, 2000.0, 1600.0, 400.0, 1, '2026-08-05 10:30:00', '2026-08-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (14, 11, '2026-07', 2, 3280.0, 2624.0, 656.0, 1, '2026-08-05 10:30:00', '2026-08-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (15, 12, '2026-07', 2, 3100.0, 2480.0, 620.0, 1, '2026-08-05 10:30:00', '2026-08-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (16, 13, '2026-07', 3, 4920.0, 3936.0, 984.0, 1, '2026-08-05 10:30:00', '2026-08-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (17, 14, '2026-07', 1, 7520.0, 6016.0, 1504.0, 1, '2026-08-05 10:30:00', '2026-08-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (18, 15, '2026-07', 1, 1280.0, 1024.0, 256.0, 1, '2026-08-05 10:30:00', '2026-08-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (19, 10, '2026-08', 2, 3280.0, 2624.0, 656.0, 1, '2026-09-05 10:30:00', '2026-09-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (20, 11, '2026-08', 3, 4740.0, 3792.0, 948.0, 1, '2026-09-05 10:30:00', '2026-09-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (21, 12, '2026-08', 2, 7720.0, 6176.0, 1544.0, 1, '2026-09-05 10:30:00', '2026-09-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (22, 13, '2026-08', 2, 3280.0, 2624.0, 656.0, 1, '2026-09-05 10:30:00', '2026-09-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (23, 15, '2026-08', 1, 1280.0, 1024.0, 256.0, 1, '2026-09-05 10:30:00', '2026-09-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (24, 10, '2026-09', 2, 3280.0, 2624.0, 656.0, 1, '2026-10-05 10:30:00', '2026-10-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (25, 11, '2026-09', 3, 8820.0, 7056.0, 1764.0, 1, '2026-10-05 10:30:00', '2026-10-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (26, 12, '2026-09', 1, 1460.0, 1168.0, 292.0, 1, '2026-10-05 10:30:00', '2026-10-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (27, 13, '2026-09', 2, 3100.0, 2480.0, 620.0, 1, '2026-10-05 10:30:00', '2026-10-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (28, 14, '2026-09', 1, 1820.0, 1456.0, 364.0, 1, '2026-10-05 10:30:00', '2026-10-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (29, 15, '2026-09', 1, 1280.0, 1024.0, 256.0, 1, '2026-10-05 10:30:00', '2026-10-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (30, 10, '2026-10', 1, 2000.0, 1600.0, 400.0, 0, NULL, '2026-11-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (31, 11, '2026-10', 2, 2740.0, 2192.0, 548.0, 0, NULL, '2026-11-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (32, 12, '2026-10', 1, 1640.0, 1312.0, 328.0, 0, NULL, '2026-11-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (33, 13, '2026-10', 2, 3100.0, 2480.0, 620.0, 0, NULL, '2026-11-01 09:00:00');
INSERT INTO settlement (id, photographer_id, month, order_count, amount, photographer_fee, platform_fee, status, pay_time, create_time) VALUES (34, 14, '2026-10', 1, 1820.0, 1456.0, 364.0, 0, NULL, '2026-11-01 09:00:00');
-- ---------------- 公告 ----------------
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (1, '授权价格调整通知', '自 11 月 1 日起，商用授权平台服务费维持 20%，个人授权不做调整；买断授权新增可转授权条款。', NULL, 1, '2026-10-30 10:00:00', 1, '2026-10-29 16:20:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (2, '10 月结算单已生成', '2026 年 10 月账期结算单已生成，统计口径为 10 月 1 日至 10 月 31 日「已发证」的授权订单。请于 11 月 8 日前在收益结算页确认。', 'PHOTOGRAPHER', 1, '2026-11-01 09:30:00', 1, '2026-11-01 09:10:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (3, '商用授权场景填写规范', '为避免授权范围争议，商用授权下单时须写明投放渠道、载体、时间与地域范围；场景描述不清的订单将被退回补充。', 'CLIENT', 1, '2026-10-26 11:00:00', 1, '2026-10-25 15:40:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (4, '侵权处理流程修订', '投诉受理后 48 小时内完成初核；核实成立的作品将暂停授权销售，对应订单收益暂缓结算。', NULL, 1, '2026-10-18 14:20:00', 1, '2026-10-17 10:05:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (5, '新增「买断授权」作品 12 件', '西南山地系列已开放买断授权，支持转授权，价格区间 4800–9800 元。', 'CLIENT', 1, '2026-10-20 09:15:00', 2, '2026-10-19 17:30:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (6, '平台服务条款更新', '含侵权处理流程、结算周期与授权书样式的修订，生效日期 2026-11-10。', NULL, 0, NULL, 1, '2026-10-31 11:20:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (7, '关于上传原图尺寸的建议', '建议长边不低于 3000px，以便授权方按需裁切；小于 2000px 的作品审核时会提示补充。', 'PHOTOGRAPHER', 2, '2026-09-12 10:00:00', 1, '2026-09-11 09:30:00');
INSERT INTO sys_notice (id, title, content, target_role, publish_status, publish_at, create_by, create_time) VALUES (8, '国庆假期审核安排', '10 月 1 日至 3 日审核暂停，10 月 4 日起恢复，积压作品按提交时间排序处理。', NULL, 2, '2026-09-28 18:00:00', 1, '2026-09-28 16:10:00');
-- ---------------- 文件记录 ----------------
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (1, 'artwork', '01.jpg', '/uploads/seed/work/01.jpg', 120000, 'image/jpeg', 10, '2026-05-03 10:10:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (2, 'artwork', '02.jpg', '/uploads/seed/work/02.jpg', 123700, 'image/jpeg', 11, '2026-06-04 10:11:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (3, 'artwork', '03.jpg', '/uploads/seed/work/03.jpg', 127400, 'image/jpeg', 12, '2026-07-05 10:12:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (4, 'artwork', '04.jpg', '/uploads/seed/work/04.jpg', 131100, 'image/jpeg', 13, '2026-08-06 10:13:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (5, 'artwork', '05.jpg', '/uploads/seed/work/05.jpg', 134800, 'image/jpeg', 14, '2026-09-07 10:14:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (6, 'artwork', '06.jpg', '/uploads/seed/work/06.jpg', 138500, 'image/jpeg', 15, '2026-10-08 10:15:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (7, 'artwork', '07.jpg', '/uploads/seed/work/07.jpg', 142200, 'image/jpeg', 10, '2026-05-09 10:16:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (8, 'artwork', '08.jpg', '/uploads/seed/work/08.jpg', 145900, 'image/jpeg', 11, '2026-06-10 10:17:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (9, 'artwork', '09.jpg', '/uploads/seed/work/09.jpg', 149600, 'image/jpeg', 12, '2026-07-11 10:18:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (10, 'artwork', '10.jpg', '/uploads/seed/work/10.jpg', 153300, 'image/jpeg', 13, '2026-08-12 10:19:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (11, 'artwork', '11.jpg', '/uploads/seed/work/11.jpg', 157000, 'image/jpeg', 14, '2026-09-13 10:20:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (12, 'artwork', '12.jpg', '/uploads/seed/work/12.jpg', 160700, 'image/jpeg', 15, '2026-10-14 10:21:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (13, 'artwork', '13.jpg', '/uploads/seed/work/13.jpg', 164400, 'image/jpeg', 10, '2026-05-15 10:22:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (14, 'artwork', '14.jpg', '/uploads/seed/work/14.jpg', 168100, 'image/jpeg', 11, '2026-06-16 10:23:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (15, 'artwork', '15.jpg', '/uploads/seed/work/15.jpg', 171800, 'image/jpeg', 12, '2026-07-17 10:24:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (16, 'artwork', '16.jpg', '/uploads/seed/work/16.jpg', 175500, 'image/jpeg', 13, '2026-08-18 10:25:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (17, 'avatar', 'avatar-01.jpg', '/uploads/seed/avatar/01.jpg', 110000, 'image/jpeg', 10, '2026-06-06 09:00:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (18, 'avatar', 'avatar-02.jpg', '/uploads/seed/avatar/02.jpg', 112100, 'image/jpeg', 11, '2026-06-07 09:00:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (19, 'avatar', 'avatar-03.jpg', '/uploads/seed/avatar/03.jpg', 114200, 'image/jpeg', 12, '2026-06-08 09:00:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (20, 'avatar', 'avatar-04.jpg', '/uploads/seed/avatar/04.jpg', 116300, 'image/jpeg', 13, '2026-06-09 09:00:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (21, 'avatar', 'avatar-05.jpg', '/uploads/seed/avatar/05.jpg', 118400, 'image/jpeg', 14, '2026-06-10 09:00:00');
INSERT INTO sys_file (id, biz_type, origin_name, storage_path, file_size, mime_type, uploader_id, create_time) VALUES (22, 'avatar', 'avatar-06.jpg', '/uploads/seed/avatar/06.jpg', 120500, 'image/jpeg', 15, '2026-06-11 09:00:00');
-- ---------------- 操作日志 ----------------
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (1, 1, '版权登记', '审核通过作品《洱海晨雾》', '/api/artwork/101/audit', 'PUT', '["审核通过作品《洱海晨雾》"]', '127.0.0.1', 46, '2026-11-02 06:47:00');
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (2, 2, '版权登记', '驳回作品《京都古寺枫庭》', '/api/artwork/117/audit', 'PUT', '["驳回作品《京都古寺枫庭》"]', '127.0.0.1', 38, '2026-11-01 04:40:00');
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (3, 1, '侵权投诉', '核实投诉 RP20261028003', '/api/infringe/3/handle', 'PUT', '["核实投诉 RP20261028003"]', '127.0.0.1', 52, '2026-10-31 02:33:00');
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (4, 1, '分成结算', '生成 2026-10 结算单', '/api/stat/settlement/generate', 'POST', '["生成 2026-10 结算单"]', '127.0.0.1', 186, '2026-11-02 05:26:00');
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (5, 2, '系统管理', '为摄影师角色分配菜单', '/api/ops/roles/2/menus', 'PUT', '["为摄影师角色分配菜单"]', '127.0.0.1', 61, '2026-11-01 03:19:00');
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (6, 1, '用户管理', '新增摄影师账号 ph06', '/api/ops/users', 'POST', '["新增摄影师账号 ph06"]', '127.0.0.1', 74, '2026-10-31 06:12:00');
INSERT INTO sys_operation_log (id, operator_id, module, action, request_uri, request_method, params, ip, cost_ms, create_time) VALUES (7, 2, '公告管理', '发布公告《10 月结算单已生成》', '/api/ops/notices', 'POST', '["发布公告《10 月结算单已生成》"]', '127.0.0.1', 33, '2026-11-02 04:05:00');
SET FOREIGN_KEY_CHECKS = 1;

-- 数据量：用户 13 / 作品 18 / 授权类型 42 / 订单 72 / 投诉 6 / 结算 34 / 公告 8 / 日志 7
