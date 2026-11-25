# -*- coding: utf-8 -*-
"""生成 design/pages/*.html 设计稿 + design/index.html。

用法：python design/gen_mocks.py
所有页面共用 assets/app.css，图片引 assets/work-*.jpg / avatar-*.jpg（由 uploads/seed 复制），
页面之间可点击跳转，实现阶段按这些稿子 1:1 复刻。
"""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent
PAGES = ROOT / "pages"
ASSETS = ROOT / "assets"
PAGES.mkdir(exist_ok=True)
ASSETS.mkdir(exist_ok=True)

SITE = "旅拍版权"
FULL = "旅拍素材版权登记与授权系统"

WORK_NAMES = [
    "洱海晨雾", "稻城亚丁星空", "京都町屋雨巷", "冰岛黑沙滩", "大理古城黄昏", "青海湖油菜花",
    "圣托里尼蓝顶", "香港霓虹夜色", "婺源晒秋", "呼伦贝尔牧羊", "清迈夜市烟火", "阿拉斯加极光",
    "鼓浪屿骑楼", "川西红石滩", "苏州园林漏窗", "霞浦滩涂晨捕",
]
CITIES = ["大理", "稻城", "京都", "维克", "大理", "青海湖", "圣托里尼", "香港", "婺源",
          "呼伦贝尔", "清迈", "费尔班克斯", "厦门", "川西", "苏州", "霞浦"]
STYLES = ["人文", "风光", "街拍", "风光", "人文", "风光", "建筑", "街拍", "人文",
          "风光", "人文", "风光", "建筑", "风光", "建筑", "人文"]
PHOTOGRAPHERS = ["沈墨白", "林知夏", "周野", "苏晚舟", "陈屿"]
SHOOTERS = [PHOTOGRAPHERS[i % 5] for i in range(16)]

OPS_MENUS = [
    ("总览", [("运营总览", "ops-dashboard.html", "dashboard")]),
    ("版权登记", [("登记审核", "ops-audits.html", "stamp"), ("作品库", "ops-artworks.html", "image")]),
    ("交易", [("授权订单", "ops-orders.html", "order"), ("分成结算", "ops-settlements.html", "coin")]),
    ("维权", [("侵权投诉", "ops-infringe.html", "shield")]),
    ("系统", [("用户管理", "ops-users.html", "users"), ("角色权限", "ops-roles.html", "role"),
              ("菜单管理", "ops-menus.html", "menu"), ("公告管理", "ops-notices.html", "bell"),
              ("操作日志", "ops-logs.html", "log")]),
]
PH_MENUS = [
    ("工作室", [("工作台", "ph-home.html", "dashboard")]),
    ("作品", [("我的作品", "ph-artworks.html", "image"), ("上传登记", "ph-upload.html", "upload"),
              ("授权定价", "ph-licenses.html", "tag")]),
    ("交易", [("授权销售", "ph-sales.html", "order"), ("收益结算", "ph-earnings.html", "coin")]),
    ("维权", [("侵权投诉", "ph-complaints.html", "shield")]),
    ("其他", [("公告", "ph-notices.html", "bell"), ("个人资料", "ph-profile.html", "user")]),
]
CL_LINKS = [("作品库", "cl-gallery.html"), ("我的授权", "cl-orders.html"), ("授权书", "cl-cert.html"),
            ("公告", "cl-notices.html")]


def icon(name):
    return f'<svg><use href="#i-{name}"/></svg>'


def ic(name):
    return f'<svg><use href="#i-{name}"/></svg>'


def tag(text, kind="gray"):
    return f'<span class="tag {kind}">{text}</span>'


def work_img(i):
    return f"../assets/work-{(i % 16) + 1}.jpg"


def avatar(i):
    return f"../assets/avatar-{(i % 8) + 1}.jpg"


def thumb(i):
    return f'<img class="thumb" src="{work_img(i)}" alt="">'


def pager(total, cur=1):
    pgs = "".join(f'<div class="pg{" on" if i == cur else ""}">{i}</div>' for i in (1, 2, 3))
    return (f'<div class="pager"><span>共 {total} 条</span><span style="margin:0 8px">·</span>'
            f'<span class="pg">‹</span>{pgs}<span class="pg">›</span>'
            f'<select class="select" style="width:100px;height:26px;min-width:0"><option>10 条/页</option></select></div>')


def table(headers, rows, ops=True, ops_text="查看 编辑"):
    th = "".join(f"<th>{h}</th>" for h in headers)
    body = ""
    for r in rows:
        tds = "".join(f"<td>{c}</td>" for c in r)
        if ops:
            btns = "".join(f'<button class="btn text">{t}</button>' for t in ops_text.split())
            tds += f'<td style="text-align:right;white-space:nowrap">{btns}</td>'
        body += f"<tr>{tds}</tr>"
    if ops:
        th += '<th style="text-align:right">操作</th>'
    return f'<table class="tb"><thead><tr>{th}</tr></thead><tbody>{body}</tbody></table>'


def name_cell(title, sub):
    return f'<div class="cell-title">{title}</div><div class="cell-sub">{sub}</div>'


def kpi(lbl, num, cls="p", foot=""):
    return f'<div class="kpi"><div class="lbl">{lbl}</div><div class="num {cls}">{num}</div><div class="foot">{foot}</div></div>'


def bars(vals, labels, second=None):
    mx = max(vals) or 1
    if second:
        mx2 = max(second) or 1
        b = "".join(
            f'<div class="bar" style="height:{int(v / mx * 100)}%"></div>'
            f'<div class="bar b2" style="height:{int(s / mx2 * 100)}%"></div>'
            for v, s in zip(vals, second))
    else:
        b = "".join(f'<div class="bar" style="height:{int(v / mx * 100)}%"></div>' for v in vals)
    l = "".join(f"<span>{x}</span>" for x in labels)
    return f'<div class="chart">{b}</div><div class="chart-x">{l}</div>'


def bullet(text, n=18):
    return f'<div class="muted" style="margin:6px 0">{text}</div>'


def notices(items):
    out = ""
    for h, b, t in items:
        out += f'<div class="notice-item"><div class="h">{h}</div><div class="b">{b}</div><div class="t">{t}</div></div>'
    return out


ICON_DEFS = """
<svg xmlns="http://www.w3.org/2000/svg" style="display:none">
<defs>
<symbol id="i-dashboard" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></symbol>
<symbol id="i-image" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="16" rx="2"/><circle cx="8.5" cy="9.5" r="1.5"/><path d="M21 16l-5-5-6 6-3-3-4 4"/></symbol>
<symbol id="i-upload" viewBox="0 0 24 24"><path d="M12 16V4"/><path d="M7 9l5-5 5 5"/><path d="M4 16v3a2 2 0 002 2h12a2 2 0 002-2v-3"/></symbol>
<symbol id="i-stamp" viewBox="0 0 24 24"><path d="M5 21h14"/><path d="M7 17h10v-3H7z"/><path d="M9 14V9a3 3 0 116 0v5"/></symbol>
<symbol id="i-order" viewBox="0 0 24 24"><path d="M6 3h12l2 4H4z"/><path d="M5 7v13a1 1 0 001 1h12a1 1 0 001-1V7"/><path d="M9 12h6"/></symbol>
<symbol id="i-coin" viewBox="0 0 24 24"><ellipse cx="12" cy="7" rx="8" ry="3"/><path d="M4 7v5c0 1.7 3.6 3 8 3s8-1.3 8-3V7"/><path d="M4 12v5c0 1.7 3.6 3 8 3s8-1.3 8-3v-5"/></symbol>
<symbol id="i-shield" viewBox="0 0 24 24"><path d="M12 3l7 3v6c0 4.5-3 7.7-7 9-4-1.3-7-4.5-7-9V6z"/><path d="M9 12l2 2 4-4"/></symbol>
<symbol id="i-users" viewBox="0 0 24 24"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.3 2.7-5.5 6-5.5s6 2.2 6 5.5"/><path d="M16 5.5a3 3 0 010 5.6"/><path d="M18 20c0-2.6-1-4.3-2.6-5.1"/></symbol>
<symbol id="i-role" viewBox="0 0 24 24"><circle cx="12" cy="8" r="3.5"/><path d="M5 20c0-3.6 3.1-6 7-6s7 2.4 7 6"/><path d="M18 4l1.6 1.6L22 3"/></symbol>
<symbol id="i-menu" viewBox="0 0 24 24"><path d="M4 6h16M4 12h16M4 18h10"/></symbol>
<symbol id="i-bell" viewBox="0 0 24 24"><path d="M18 9a6 6 0 10-12 0c0 5-2 6-2 6h16s-2-1-2-6"/><path d="M10.5 20a2 2 0 003 0"/></symbol>
<symbol id="i-log" viewBox="0 0 24 24"><rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 8h6M9 12h6M9 16h4"/></symbol>
<symbol id="i-tag" viewBox="0 0 24 24"><path d="M3 12l9-9 9 9-9 9z"/><circle cx="12" cy="8" r="1.4"/></symbol>
<symbol id="i-user" viewBox="0 0 24 24"><circle cx="12" cy="8" r="3.5"/><path d="M4.5 20c0-3.8 3.4-6.3 7.5-6.3S19.5 16.2 19.5 20"/></symbol>
<symbol id="i-camera" viewBox="0 0 24 24"><path d="M3 8h4l2-2h6l2 2h4v12H3z"/><circle cx="12" cy="13" r="3.6"/></symbol>
<symbol id="i-search" viewBox="0 0 24 24"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/></symbol>
<symbol id="i-check" viewBox="0 0 24 24"><path d="M5 13l4 4 10-11"/></symbol>
<symbol id="i-doc" viewBox="0 0 24 24"><path d="M7 3h7l4 4v14H7z"/><path d="M14 3v4h4"/><path d="M10 12h5M10 16h5"/></symbol>
</defs>
</svg>
"""


def head(title):
    return f"""<!DOCTYPE html><html lang="zh-CN"><head><meta charset="utf-8">
<title>{title} · {SITE}</title><link rel="stylesheet" href="../assets/app.css"></head><body>
{ICON_DEFS}"""


def ops_shell(active, title, body, crumb=None, top_extra=""):
    menu = ""
    for group, items in OPS_MENUS:
        menu += f'<div class="menu-group">{group}</div>'
        for name, href, icn in items:
            cls = "menu-item active" if href == active else "menu-item"
            menu += f'<a class="{cls}" href="{href}">{icon(icn)}<span>{name}</span></a>'
    crumb = crumb or f"平台运营 / {title}"
    return head(title) + f"""
<div class="shell">
  <aside class="side">
    <div class="brand"><div class="brand-logo">版</div>
      <div><div class="brand-name">{SITE}</div><div class="brand-sub">RIGHTS CONSOLE</div></div></div>
    <div class="side-role"><span class="dot"></span>平台运营工作台</div>
    <nav>{menu}</nav>
  </aside>
  <div class="main">
    <header class="top">
      <div><div class="top-title">{title}</div><div class="top-crumb">{crumb}</div></div>
      <div class="top-right">{top_extra}<span class="pill line">2026-11-02</span>
        <div class="avatar-btn"><img src="{avatar(0)}" alt="">
          <div><div class="avatar-name">顾清和</div><div class="avatar-role">平台运营</div></div></div>
      </div>
    </header>
    <main class="body">{body}</main>
  </div>
</div></body></html>"""


def studio_shell(active, title, body, crumb=None):
    menu = ""
    for group, items in PH_MENUS:
        menu += f'<div class="menu-group">{group}</div>'
        for name, href, icn in items:
            cls = "menu-item active" if href == active else "menu-item"
            menu += f'<a class="{cls}" href="{href}">{icon(icn)}<span>{name}</span></a>'
    crumb = crumb or f"摄影师工作室 / {title}"
    return head(title) + f"""
<div class="studio">
  <aside class="studio-rail">
    <div class="brand"><div class="brand-logo">影</div>
      <div><div class="brand-name">{SITE}</div><div class="brand-sub">STUDIO</div></div></div>
    <div class="side-role" style="color:#8f6616"><span class="dot" style="background:#c9922e;box-shadow:0 0 0 3px rgba(201,146,46,.18)"></span>摄影师 · 沈墨白</div>
    <nav>{menu}</nav>
    <div class="rail-note">已登记作品 12 件<br>本月授权 9 笔<br>待结算 ¥ 6,432.00</div>
  </aside>
  <div class="main" style="background:#fbfaf6">
    <header class="top" style="background:#fffdf8">
      <div><div class="top-title">{title}</div><div class="top-crumb">{crumb}</div></div>
      <div class="top-right"><span class="pill line">2026-11-02</span>
        <div class="avatar-btn"><img src="{avatar(1)}" alt="">
          <div><div class="avatar-name">沈墨白</div><div class="avatar-role">摄影师</div></div></div>
      </div>
    </header>
    <main class="body">{body}</main>
  </div>
</div></body></html>"""


def portal_shell(active, title, body):
    links = ""
    for name, href in CL_LINKS:
        cls = "on" if href == active else ""
        links += f'<a class="{cls}" href="{href}">{name}</a>'
    return head(title) + f"""
<div class="portal">
  <header class="pnav">
    <div class="brand" style="gap:10px">
      <div class="brand-logo">版</div>
      <div><div class="brand-name">{SITE}</div><div class="brand-sub">LICENSED TRAVEL PHOTO</div></div>
    </div>
    <nav class="links">{links}</nav>
    <div class="spacer"></div>
    <button class="btn line">{icon("search")} 检索作品</button>
    <div class="puser"><img src="{avatar(3)}" alt=""><span>云图广告 · 采购部</span></div>
  </header>
  <main class="pbody">{body}</main>
</div></body></html>"""


# ---------------------------------------------------------------- 页面内容
def page_login():
    body = f"""
<div class="login-wrap">
  <div class="login-art">
    <img src="../assets/work-1.jpg" alt=""><div class="mask"></div>
    <div class="art-txt">
      <h1>每一次按下快门<br>都值得被证明</h1>
      <p>原图哈希存证 · 权属审核 · 授权线上签发<br>让旅拍作品从「发出去就被盗」变成「可检索、可授权、可举证」</p>
    </div>
  </div>
  <div class="login-form">
    <div class="login-box">
      <h2>欢迎回来</h2>
      <div class="sub">登录 {FULL}</div>
      <div class="role-tabs"><div class="on">摄影师</div><div>商用客户</div><div>平台运营</div></div>
      <div class="field"><label>账号</label><input class="input" value="ph01" placeholder="用户名 / 手机号"></div>
      <div class="field"><label>密码</label><input class="input" type="password" value="123456"></div>
      <button class="btn primary">登 录</button>
      <div class="login-foot">还没有账号？<a style="color:var(--primary-2)">注册摄影师 / 商用客户</a><br>
      演示账号 admin / admin123</div>
    </div>
  </div>
</div></body></html>"""
    return head("登录") + body


def page_ops_dashboard():
    rows = [
        [thumb(0), name_cell("洱海晨雾", "沈墨白 · 大理 · 人文"), tag("待审", "wait"), "2026-11-02 08:14"],
        [thumb(1), name_cell("稻城亚丁星空", "林知夏 · 稻城 · 风光"), tag("待审", "wait"), "2026-11-01 21:36"],
        [thumb(2), name_cell("京都町屋雨巷", "周野 · 京都 · 街拍"), tag("待审", "wait"), "2026-11-01 16:02"],
    ]
    body = f"""
<div class="kpi-row">
  {kpi("在库作品", "186", "p", "本月新增 23 件")}
  {kpi("已登记版权", "164", "p", "登记率 88.2%")}
  {kpi("本月授权订单", "97", "g", "环比 +18.3%")}
  {kpi("待处理投诉", "4", "o", "1 件超 48h")}
</div>
<div class="grid-13">
  <div class="card">
    <div class="card-title">授权成交额<span class="sub">近 6 个月（元）</span></div>
    {bars([38600, 42800, 51200, 47900, 58600, 64200], ["6月", "7月", "8月", "9月", "10月", "11月"])}
  </div>
  <div class="card">
    <div class="card-title">作品题材分布<span class="sub">按风格统计</span></div>
    <div style="display:flex;align-items:center;gap:26px">
      <div class="donut" style="background:conic-gradient(#2e6b7e 0 38%,#c9922e 38% 64%,#d9714b 64% 82%,#6b7c9b 82% 100%)">
        <div class="mid"><b>186</b><span>在库作品</span></div>
      </div>
      <div class="legend">
        <div><i style="background:#2e6b7e"></i>风光 71 件</div>
        <div><i style="background:#c9922e"></i>人文 48 件</div>
        <div><i style="background:#d9714b"></i>街拍 34 件</div>
        <div><i style="background:#6b7c9b"></i>建筑 33 件</div>
      </div>
    </div>
  </div>
</div>
<div class="grid2">
  <div class="card">
    <div class="card-title">待审登记<span class="sub">按提交时间倒序</span></div>
    {table(["作品", "状态", "提交时间"], rows, ops=True, ops_text="通过 驳回")}
  </div>
  <div class="card">
    <div class="card-title">结算进度<span class="sub">2026-10 账期</span></div>
    <div class="rowline"><span>应结总额</span><b>¥ 51,360.00</b></div>
    <div class="rowline"><span>已打款</span><b style="color:var(--ok)">¥ 38,240.00</b></div>
    <div class="rowline"><span>待确认</span><b style="color:var(--warn)">¥ 13,120.00</b></div>
    <div class="rowline"><span>摄影师平台分成</span><b>80% / 20%</b></div>
    <div style="margin-top:12px">{bars([8, 12, 9, 15, 11, 14], ["5月", "6月", "7月", "8月", "9月", "10月"])}</div>
  </div>
</div>"""
    return ops_shell("ops-dashboard.html", "运营总览", body)


def page_ops_audits():
    rows = []
    for i in range(6):
        rows.append([
            thumb(i), name_cell(WORK_NAMES[i], f"{SHOOTERS[i]} · {CITIES[i]} · {STYLES[i]}"),
            f'<span class="hash">a91f…{1000 + i * 37}</span>',
            tag("待审", "wait"), f"2026-11-0{2 - i % 2} 0{8 + i}:1{i}",
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="作品名 / 摄影师">
    <select class="select"><option>全部城市</option><option>大理</option><option>京都</option></select>
    <select class="select"><option>全部状态</option><option>待审</option><option>已登记</option><option>驳回</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <button class="btn">重置</button>
    <div class="spacer"></div>
    <button class="btn line">{icon("check")} 批量通过</button>
  </div>
  {table(["作品", "原图哈希", "状态", "提交时间"], rows, ops=True, ops_text="审核 详情")}
  {pager(23)}
</div>
<div class="card">
  <div class="card-title">审核要点<span class="sub">需求 3.1 / 3.4</span></div>
  <div class="grid3">
    <div class="price-card"><div class="n">权属核对</div><div class="d">核对拍摄信息与摄影师实名资料，确认作品为本人拍摄。</div></div>
    <div class="price-card"><div class="n">哈希唯一</div><div class="d">同一原图哈希不可重复登记，系统在提交时已做唯一性拦截。</div></div>
    <div class="price-card"><div class="n">合规检查</div><div class="d">人像作品需有肖像授权；涉密、涉敏场景一律驳回。</div></div>
  </div>
</div>"""
    return ops_shell("ops-audits.html", "登记审核", body)


def page_ops_artworks():
    rows = []
    for i in range(8):
        rows.append([
            thumb(i), name_cell(WORK_NAMES[i], f"{CITIES[i]} · {STYLES[i]}"),
            SHOOTERS[i], f"¥ {680 + i * 120}.00",
            tag("已登记", "ok") if i % 4 else tag("已下架", "gray"),
            tag("3 种授权", "gold"), f"2026-0{9 - i % 3}-1{i % 9}",
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="作品名 / 摄影师 / 城市">
    <select class="select"><option>全部风格</option><option>风光</option><option>人文</option><option>街拍</option><option>建筑</option></select>
    <select class="select"><option>全部状态</option><option>已登记</option><option>待审</option><option>已下架</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <button class="btn line">{icon("image")} 导出作品清单</button>
  </div>
  {table(["作品", "拍摄地 / 风格", "摄影师", "商用价", "状态", "授权", "登记时间"], rows, ops=True, ops_text="详情 下架")}
  {pager(164)}
</div>"""
    return ops_shell("ops-artworks.html", "作品库", body)


def page_ops_orders():
    rows = []
    buyers = ["云图广告", "山海文旅", "拾光民宿", "远行旅行社", "栖岸酒店"]
    for i in range(8):
        rows.append([
            f'<span class="hash">LP2026{1102 - i}{10 + i}</span>',
            name_cell(WORK_NAMES[i], f"{CITIES[i]} · {STYLES[i]}"),
            buyers[i % 5],
            ["个人", "商用", "买断"][i % 3],
            f"¥ {380 + i * 260}.00",
            tag("已发证", "ok") if i % 3 == 0 else (tag("已付款", "info") if i % 3 == 1 else tag("待付款", "wait")),
            f"2026-10-{28 - i:02d}",
        ])
    body = f"""
<div class="kpi-row">
  {kpi("累计订单", "1,284", "p", "含历史数据")}
  {kpi("本月成交", "¥ 64,200", "g", "97 笔")}
  {kpi("客单价", "¥ 662", "p", "商用授权为主")}
  {kpi("退款率", "0.8%", "o", "低于行业均值")}
</div>
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="订单号 / 作品名 / 购买方">
    <select class="select"><option>全部用途</option><option>个人</option><option>商用</option><option>买断</option></select>
    <select class="select"><option>全部状态</option><option>待付款</option><option>已付款</option><option>已发证</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <button class="btn line">{icon("doc")} 导出对账单</button>
  </div>
  {table(["订单号", "作品", "购买方", "用途", "金额", "状态", "下单日"], rows, ops=True, ops_text="详情 授权书")}
  {pager(1284)}
</div>"""
    return ops_shell("ops-orders.html", "授权订单", body)


def page_ops_infringe():
    rows = [
        ['<span class="hash">RP20261102003</span>', name_cell("洱海晨雾", "沈墨白 · 大理"), "沈墨白",
         '<a style="color:var(--primary-2)">mp.weixin.qq.com/s/8f2…</a>', tag("哈希一致", "bad"), tag("待处理", "wait"), "11-02 09:20"],
        ['<span class="hash">RP20261101002</span>', name_cell("冰岛黑沙滩", "苏晚舟 · 维克"), "苏晚舟",
         '<a style="color:var(--primary-2)">www.toutiao.com/a/73…</a>', tag("哈希不一致", "gray"), tag("待处理", "wait"), "11-01 18:41"],
        ['<span class="hash">RP20261028001</span>', name_cell("婺源晒秋", "陈屿 · 婺源"), "陈屿",
         '<a style="color:var(--primary-2)">weibo.com/597…</a>', tag("哈希一致", "bad"), tag("已核实", "ok"), "10-28 11:05"],
    ]
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="投诉号 / 作品名 / 链接">
    <select class="select"><option>全部状态</option><option>待处理</option><option>已核实</option><option>驳回</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <span class="pill line">待处理 4 · 超 48h 1</span>
  </div>
  {table(["投诉号", "作品", "投诉人", "侵权链接", "哈希比对", "状态", "提交时间"], rows, ops=True, ops_text="核实 驳回")}
  {pager(26)}
</div>
<div class="card">
  <div class="card-title">举证说明<span class="sub">需求 3.3</span></div>
  <div class="grid2">
    <div>
      <div class="rowline"><span>登记哈希</span><span class="hash">9f2c41ab7d0e5b83c4a1…e7</span></div>
      <div class="rowline"><span>投诉方提供哈希</span><span class="hash">9f2c41ab7d0e5b83c4a1…e7</span></div>
      <div class="rowline"><span>比对结果</span><b style="color:var(--bad)">完全一致，可作为初步举证</b></div>
    </div>
    <div class="muted">投诉必须提供可访问的侵权链接，否则系统不予受理（需求 3.4-3）。哈希一致仅作初步认定，
    最终由平台运营结合发布时间、原创底片等材料判定。</div>
  </div>
</div>"""
    return ops_shell("ops-infringe.html", "侵权投诉", body)


def page_ops_settlements():
    rows = []
    for i, name in enumerate(PHOTOGRAPHERS):
        cnt = [14, 11, 9, 7, 6][i]
        amt = [12640, 9980, 8120, 6240, 5480][i]
        rows.append([
            name_cell(name, f"摄影师 ID P{1001 + i}"), "2026-10", f"{cnt} 笔",
            f"¥ {amt}.00", f"¥ {amt * 0.8:.2f}", f"¥ {amt * 0.2:.2f}",
            tag("已打款", "ok") if i < 3 else tag("待确认", "wait"),
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <select class="select" style="min-width:160px"><option>2026-10</option><option>2026-09</option><option>2026-08</option></select>
    <button class="btn primary">生成结算单</button>
    <div class="spacer"></div>
    <span class="pill line">分成比例 摄影师 80% · 平台 20%</span>
    <button class="btn line">{icon("doc")} 导出</button>
  </div>
  {table(["摄影师", "账期", "订单数", "成交额", "摄影师分成", "平台服务费", "状态"], rows, ops=True, ops_text="明细 打款")}
</div>
<div class="card">
  <div class="card-title">结算规则<span class="sub">需求 3.3</span></div>
  <div class="muted" style="line-height:2">
    1. 按月归集：以订单「已发证」时间为归属月份，退款订单不计入；<br>
    2. 分成比例：摄影师 80%，平台 20%（含支付通道费与运营成本）；<br>
    3. 打款节奏：每月 5 日生成结算单，摄影师确认后 3 个工作日内打款；<br>
    4. 争议处理：侵权投诉核实成立的作品，对应订单收益暂缓结算。
  </div>
</div>"""
    return ops_shell("ops-settlements.html", "分成结算", body)


def page_ops_users():
    rows = []
    users = [("admin", "顾清和", "平台运营"), ("ops01", "许南", "平台运营"),
             ("ph01", "沈墨白", "摄影师"), ("ph02", "林知夏", "摄影师"), ("ph03", "周野", "摄影师"),
             ("cl01", "云图广告", "商用客户"), ("cl02", "山海文旅", "商用客户"), ("cl03", "拾光民宿", "商用客户")]
    for i, (u, n, r) in enumerate(users):
        rows.append([
            f'<img class="thumb" style="border-radius:50%;width:30px;height:30px" src="{avatar(i)}">',
            name_cell(n, u), tag(r, "info" if r != "平台运营" else "gold"),
            f"1{380 + i}000{i}842", tag("正常", "ok"), f"2026-10-{28 - i:02d} 09:1{i}",
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="姓名 / 账号 / 手机号">
    <select class="select"><option>全部角色</option><option>摄影师</option><option>商用客户</option><option>平台运营</option></select>
    <select class="select"><option>全部状态</option><option>正常</option><option>禁用</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <button class="btn primary">{icon("users")} 新增用户</button>
  </div>
  {table(["头像", "用户", "角色", "手机号", "状态", "注册时间"], rows, ops=True, ops_text="编辑 重置密码")}
  {pager(64)}
</div>"""
    return ops_shell("ops-users.html", "用户管理", body)


def page_ops_roles():
    body = f"""
<div class="grid-13">
  <div class="card">
    <div class="card-title">角色列表</div>
    <div class="rowline"><div>{name_cell("平台运营", "OPERATOR")}</div>{tag("11 项权限", "gold")}</div>
    <div class="rowline"><div>{name_cell("摄影师", "PHOTOGRAPHER")}</div>{tag("8 项权限", "info")}</div>
    <div class="rowline"><div>{name_cell("商用客户", "CLIENT")}</div>{tag("5 项权限", "info")}</div>
    <button class="btn primary" style="width:100%;justify-content:center;margin-top:14px">新增角色</button>
  </div>
  <div class="card">
    <div class="card-title">为「摄影师」分配菜单<span class="sub">菜单按角色动态下发</span></div>
    <table class="tb"><thead><tr><th style="width:60px">勾选</th><th>菜单</th><th>路由</th><th>权限点</th></tr></thead><tbody>
      <tr><td><input type="checkbox" checked></td><td>我的作品</td><td>/ph/artworks</td><td><span class="hash">artwork:list</span></td></tr>
      <tr><td><input type="checkbox" checked></td><td>上传登记</td><td>/ph/upload</td><td><span class="hash">artwork:create</span></td></tr>
      <tr><td><input type="checkbox" checked></td><td>授权定价</td><td>/ph/licenses</td><td><span class="hash">license:set</span></td></tr>
      <tr><td><input type="checkbox" checked></td><td>授权销售</td><td>/ph/sales</td><td><span class="hash">order:sales</span></td></tr>
      <tr><td><input type="checkbox" checked></td><td>收益结算</td><td>/ph/earnings</td><td><span class="hash">settlement:self</span></td></tr>
      <tr><td><input type="checkbox" checked></td><td>侵权投诉</td><td>/ph/complaints</td><td><span class="hash">infringe:create</span></td></tr>
      <tr><td><input type="checkbox"></td><td>登记审核</td><td>/ops/audits</td><td><span class="hash">artwork:audit</span></td></tr>
      <tr><td><input type="checkbox"></td><td>分成结算</td><td>/ops/settlements</td><td><span class="hash">settlement:manage</span></td></tr>
    </tbody></table>
    <div style="margin-top:14px;text-align:right"><button class="btn">取消</button>
      <button class="btn primary" style="margin-left:8px">保存分配</button></div>
  </div>
</div>"""
    return ops_shell("ops-roles.html", "角色权限", body)


def page_ops_menus():
    rows = [
        ["1", "运营总览", "/ops/dashboard", "dashboard", "平台运营", tag("显示", "ok"), "10"],
        ["2", "登记审核", "/ops/audits", "stamp", "平台运营", tag("显示", "ok"), "20"],
        ["3", "作品库", "/ops/artworks", "image", "平台运营", tag("显示", "ok"), "21"],
        ["4", "授权订单", "/ops/orders", "order", "平台运营", tag("显示", "ok"), "30"],
        ["5", "分成结算", "/ops/settlements", "coin", "平台运营", tag("显示", "ok"), "31"],
        ["6", "侵权投诉", "/ops/infringe", "shield", "平台运营", tag("显示", "ok"), "40"],
        ["7", "角色权限", "/ops/roles", "role", "平台运营", tag("显示", "ok"), "90"],
        ["8", "操作日志", "/ops/logs", "log", "平台运营", tag("显示", "ok"), "92"],
    ]
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="菜单名称">
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <button class="btn primary">{icon("menu")} 新增菜单</button>
  </div>
  {table(["ID", "菜单名称", "路由", "图标", "归属角色", "状态", "排序"], rows, ops=True, ops_text="编辑 删除")}
</div>
<div class="muted">说明：菜单按角色权限动态获取（需求 3 / 8）；「菜单管理」自身不作为可分配项出现在父级选择器中（需求 12）。</div>"""
    return ops_shell("ops-menus.html", "菜单管理", body)


def page_ops_notices():
    rows = [
        [name_cell("授权价格调整通知", "全文公告 · 面向全体摄影师"), tag("已发布", "ok"), "全体", "2026-10-30 10:00"],
        [name_cell("10 月结算单已生成", "请于 11 月 8 日前确认"), tag("已发布", "ok"), "摄影师", "2026-11-01 09:30"],
        [name_cell("平台服务条款更新", "含侵权处理流程修订"), tag("草稿", "gray"), "全体", "—"],
    ]
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="公告标题">
    <select class="select"><option>全部状态</option><option>草稿</option><option>已发布</option><option>已下线</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <button class="btn primary">{icon("bell")} 发布公告</button>
  </div>
  {table(["标题", "状态", "目标角色", "发布时间"], rows, ops=True, ops_text="编辑 下线")}
  {pager(12)}
</div>"""
    return ops_shell("ops-notices.html", "公告管理", body)


def page_ops_logs():
    rows = []
    acts = [("版权登记", "审核通过作品《洱海晨雾》", "PUT", "/api/artwork/12/audit"),
            ("授权订单", "导出 10 月对账单", "GET", "/api/ops/orders/export"),
            ("侵权投诉", "核实投诉 RP20261028001", "PUT", "/api/infringe/9/handle"),
            ("分成结算", "生成 2026-10 结算单", "POST", "/api/stat/settlement"),
            ("系统管理", "为摄影师角色分配菜单", "PUT", "/api/ops/roles/2/menus")]
    for i, (m, a, met, uri) in enumerate(acts):
        rows.append([f"2026-11-0{2 - i % 2} 09:{40 - i * 3}:12", "顾清和", m, a,
                     f'<span class="hash">{met} {uri}</span>', f"{12 + i * 7} ms"])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="操作人 / 模块 / 接口">
    <select class="select"><option>全部模块</option><option>版权登记</option><option>授权订单</option><option>侵权投诉</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <span class="pill line">日志保留 30 天</span>
  </div>
  {table(["时间", "操作人", "模块", "操作", "请求", "耗时"], rows, ops=False)}
  {pager(486)}
</div>"""
    return ops_shell("ops-logs.html", "操作日志", body)


def page_ph_home():
    body = f"""
<div class="card" style="background:linear-gradient(120deg,#fffdf8,#f6efe0);border-color:#ece2cb">
  <div style="display:flex;align-items:center;gap:20px">
    <div style="flex:1">
      <div class="serif" style="font-size:22px;letter-spacing:1px">下午好，沈墨白</div>
      <div class="muted" style="margin-top:6px">你共有 2 件作品待审核，3 件作品尚未设置授权价格，本月已成交 9 笔授权。</div>
      <div style="margin-top:14px;display:flex;gap:10px">
        <button class="btn primary">{icon("upload")} 上传新作品</button>
        <button class="btn">{icon("tag")} 去定价</button>
      </div>
    </div>
    <div style="text-align:right">
      <div class="muted">本月预估收益</div>
      <div class="serif" style="font-size:30px;color:#8f6616">¥ 6,432.00</div>
      <div class="muted">摄影师分成 80% · 待结算</div>
    </div>
  </div>
</div>
<div class="kpi-row">
  {kpi("已登记作品", "12", "p", "2 件待审")}
  {kpi("本月授权", "9", "g", "环比 +2")}
  {kpi("累计收益", "¥ 41,860", "g", "已结算 35,428")}
  {kpi("被投诉", "1", "o", "已核实 0")}
</div>
<div class="grid2">
  <div class="card">
    <div class="card-title">近 6 个月授权收入<span class="sub">元</span></div>
    {bars([2180, 3120, 2860, 4410, 5260, 6432], ["6月", "7月", "8月", "9月", "10月", "11月"])}
  </div>
  <div class="card">
    <div class="card-title">待办<span class="sub">需要你处理</span></div>
    <div class="rowline"><span>《洱海晨雾》审核中</span>{tag("待审", "wait")}</div>
    <div class="rowline"><span>《霞浦滩涂晨捕》尚未定价</span>{tag("待定价", "wait")}</div>
    <div class="rowline"><span>10 月结算单待确认</span>{tag("待确认", "wait")}</div>
    <div class="rowline"><span>《婺源晒秋》被侵权投诉已受理</span>{tag("处理中", "info")}</div>
  </div>
</div>
<div class="card">
  <div class="card-title">最近作品</div>
  <div class="masonry" style="grid-template-columns:repeat(5,1fr)">
    {''.join(f'<div class="shot"><div class="ph"><img src="{work_img(i)}" alt=""></div><div class="meta"><div class="t">{WORK_NAMES[i]}</div><div class="s"><span>{CITIES[i]}</span><span>¥{680 + i * 120}</span></div></div></div>' for i in range(5))}
  </div>
</div>"""
    return studio_shell("ph-home.html", "工作台", body)


def page_ph_artworks():
    rows = []
    for i in range(8):
        status = tag("已登记", "ok") if i not in (2, 5) else (tag("待审", "wait") if i == 2 else tag("驳回", "bad"))
        rows.append([
            thumb(i), name_cell(WORK_NAMES[i], f"{CITIES[i]} · {STYLES[i]} · {2026}-0{9 - i % 3}-1{i % 9}"),
            f'<span class="hash">{["9f2c41ab", "7d1e0c95", "3ab8f274", "c05d9e11"][i % 4]}…</span>',
            status,
            tag("已定价", "gold") if i % 3 else tag("未定价", "wait"),
            f"{1240 + i * 37}",
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="作品名">
    <select class="select"><option>全部状态</option><option>待审</option><option>已登记</option><option>驳回</option></select>
    <select class="select"><option>全部风格</option><option>风光</option><option>人文</option><option>街拍</option><option>建筑</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <button class="btn primary">{icon("upload")} 上传登记</button>
  </div>
  {table(["作品", "哈希", "状态", "授权", "浏览"], rows, ops=True, ops_text="定价 详情")}
  {pager(12)}
</div>"""
    return studio_shell("ph-artworks.html", "我的作品", body)


def page_ph_upload():
    body = f"""
<div class="grid-13">
  <div class="card">
    <div class="card-title">上传作品并登记<span class="sub">原图 + 拍摄信息</span></div>
    <div class="steps" style="margin-bottom:16px">
      <span class="on"><i>1</i> 上传原图</span><span class="on"><i>2</i> 填写拍摄信息</span><span><i>3</i> 哈希存证</span><span><i>4</i> 提交审核</span>
    </div>
    <div class="form-grid">
      <div class="field full"><label>作品原图</label>
        <div class="upload-box"><div style="text-align:center"><b>点击或拖拽上传原图</b>支持 JPG / PNG，单张 ≤ 20MB，建议长边 ≥ 3000px</div></div>
      </div>
      <div class="field"><label>作品名称</label><input class="input" value="洱海晨雾"></div>
      <div class="field"><label>拍摄地</label><input class="input" value="云南 · 大理"></div>
      <div class="field"><label>拍摄日期</label><input class="input" value="2026-09-18"></div>
      <div class="field"><label>风格题材</label><select class="select"><option>人文</option><option>风光</option><option>街拍</option><option>建筑</option></select></div>
      <div class="field"><label>机身 / 镜头</label><input class="input" value="Sony A7R V · 24-70mm F2.8"></div>
      <div class="field"><label>是否含可识别人像</label><select class="select"><option>否</option><option>是（需上传肖像授权）</option></select></div>
      <div class="field full"><label>作品说明</label><input class="input" value="清晨六点的洱海，雾未散，渔船刚出港。"></div>
    </div>
    <div style="margin-top:18px;display:flex;gap:10px">
      <button class="btn primary">计算哈希并提交审核</button>
      <button class="btn">存为草稿</button>
      <div class="spacer"></div>
      <span class="muted" style="align-self:center">提交后系统自动计算 SHA-256 并做唯一性校验</span>
    </div>
  </div>
  <div>
    <div class="card">
      <div class="card-title">存证说明</div>
      <div class="muted" style="line-height:2">
        · 哈希基于原图二进制计算，预览图另存，不影响原图；<br>
        · 同一原图哈希不可重复登记（需求 3.4-1），拦截抢注；<br>
        · 登记通过后生成登记证书，含登记号与时间戳；<br>
        · 原图不对外公开，前台只展示带水印预览图。
      </div>
    </div>
    <div class="card" style="margin-top:16px">
      <div class="card-title">当前计算</div>
      <div class="rowline"><span>文件大小</span><b>18.6 MB</b></div>
      <div class="rowline"><span>SHA-256</span><span class="hash">9f2c41ab7d0e5b83…</span></div>
      <div class="rowline"><span>查重结果</span><b style="color:var(--ok)">未发现重复登记</b></div>
    </div>
  </div>
</div>"""
    return studio_shell("ph-upload.html", "上传登记", body)


def page_ph_licenses():
    rows = []
    for i in range(6):
        rows.append([
            thumb(i), name_cell(WORK_NAMES[i], f"{CITIES[i]} · {STYLES[i]}"),
            f"¥ {380 + i * 120}.00", f"¥ {1280 + i * 200}.00",
            f"¥ {4800 + i * 600}.00" if i % 3 != 2 else tag("不开放", "gray"),
            tag("在售", "ok") if i % 4 else tag("下架", "gray"),
            f"{14 + i} 笔",
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="作品名">
    <select class="select"><option>全部授权状态</option><option>在售</option><option>下架</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <span class="pill line">买断授权不设期限</span>
  </div>
  {table(["作品", "个人授权", "商用授权", "买断授权", "状态", "销量"], rows, ops=True, ops_text="调整价格 下架")}
</div>
<div class="card">
  <div class="card-title">授权类型说明<span class="sub">需求 3.2 / 3.4-2</span></div>
  <div class="grid3">
    <div class="price-card"><div class="n">个人授权</div><div class="p">¥ 380 起</div><div class="d">限个人学习与非商业分享，期限 12 个月。</div></div>
    <div class="price-card sel"><div class="n">商用授权</div><div class="p">¥ 1,280 起</div><div class="d">商用必须填写具体使用场景，期限 12/24 个月。</div></div>
    <div class="price-card"><div class="n">买断授权</div><div class="p">¥ 4,800 起</div><div class="d">不限期，可转授权，摄影师保留署名权。</div></div>
  </div>
</div>"""
    return studio_shell("ph-licenses.html", "授权定价", body)


def page_ph_sales():
    rows = []
    for i in range(7):
        rows.append([
            f'<span class="hash">LP2026{1102 - i}{10 + i}</span>',
            name_cell(WORK_NAMES[i], f"{CITIES[i]} · {STYLES[i]}"),
            ["云图广告", "山海文旅", "拾光民宿", "远行旅行社"][i % 4],
            ["个人", "商用", "买断"][i % 3], f"¥ {380 + i * 260}.00",
            f"¥ {(380 + i * 260) * 0.8:.2f}",
            tag("已发证", "ok") if i % 2 == 0 else tag("已付款", "info"),
            f"2026-10-{28 - i:02d}",
        ])
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="订单号 / 作品 / 购买方">
    <select class="select"><option>全部用途</option><option>个人</option><option>商用</option><option>买断</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <span class="pill line">累计 46 笔 · ¥ 29,860</span>
  </div>
  {table(["订单号", "作品", "购买方", "用途", "成交额", "我的分成", "状态", "日期"], rows, ops=False)}
  {pager(46)}
</div>"""
    return studio_shell("ph-sales.html", "授权销售", body)


def page_ph_earnings():
    rows = [
        ["2026-10", "14", "¥ 12,640.00", "¥ 10,112.00", tag("待确认", "wait"), "11-01"],
        ["2026-09", "11", "¥ 9,980.00", "¥ 7,984.00", tag("已打款", "ok"), "10-03"],
        ["2026-08", "9", "¥ 8,120.00", "¥ 6,496.00", tag("已打款", "ok"), "09-04"],
        ["2026-07", "7", "¥ 6,240.00", "¥ 4,992.00", tag("已打款", "ok"), "08-05"],
    ]
    body = f"""
<div class="kpi-row">
  {kpi("可提现", "¥ 10,112.00", "g", "2026-10 账期")}
  {kpi("累计已结算", "¥ 35,428.00", "p", "12 个月")}
  {kpi("平台服务费", "20%", "o", "含支付通道费")}
  {kpi("在售作品", "12", "p", "覆盖 4 类题材")}
</div>
<div class="card">
  <div class="card-title">结算明细<span class="sub">按月归集，已发证订单计入</span></div>
  {table(["账期", "订单数", "成交额", "摄影师分成 80%", "状态", "生成日期"], rows, ops=True, ops_text="明细")}
</div>
<div class="card">
  <div class="card-title">收益构成<span class="sub">近 6 个月</span></div>
  {bars([2180, 3120, 2860, 4410, 5260, 6432], ["6月", "7月", "8月", "9月", "10月", "11月"])}
</div>"""
    return studio_shell("ph-earnings.html", "收益结算", body)


def page_ph_complaints():
    rows = [
        ['<span class="hash">RP20261102003</span>', name_cell("洱海晨雾", "登记号 DR-2026-0113"),
         '<a style="color:var(--primary-2)">mp.weixin.qq.com/s/8f2…</a>', tag("哈希一致", "bad"),
         tag("待处理", "wait"), "2026-11-02 09:20"],
        ['<span class="hash">RP20261021007</span>', name_cell("婺源晒秋", "登记号 DR-2026-0088"),
         '<a style="color:var(--primary-2)">weibo.com/597…</a>', tag("哈希一致", "bad"),
         tag("已核实", "ok"), "2026-10-21 15:32"],
    ]
    body = f"""
<div class="card">
  <div class="toolbar">
    <button class="btn primary">{icon("shield")} 提交侵权投诉</button>
    <div class="spacer"></div>
    <span class="pill line">需提供可访问的侵权链接</span>
  </div>
  {table(["投诉号", "作品", "侵权链接", "哈希比对", "状态", "提交时间"], rows, ops=True, ops_text="详情")}
</div>
<div class="grid2">
  <div class="card">
    <div class="card-title">提交投诉</div>
    <div class="form-grid" style="grid-template-columns:1fr">
      <div class="field"><label>被侵权作品</label><select class="select"><option>洱海晨雾</option><option>稻城亚丁星空</option></select></div>
      <div class="field"><label>侵权链接</label><input class="input" placeholder="https://"></div>
      <div class="field"><label>疑似文件哈希（可选）</label><input class="input" placeholder="粘贴对方文件 SHA-256，用于辅助比对"></div>
      <div class="field"><label>证据说明</label><input class="input" placeholder="发布时间、使用场景等"></div>
    </div>
    <button class="btn primary" style="margin-top:12px">提交投诉</button>
  </div>
  <div class="card">
    <div class="card-title">举证链路</div>
    <div class="timeline">
      <div class="tl-item"><div class="tl-dot"></div><div class="tl-body"><div>提交投诉，附侵权链接</div><div class="t">2026-11-02 09:20</div></div></div>
      <div class="tl-item"><div class="tl-dot"></div><div class="tl-body"><div>系统比对哈希：与登记哈希完全一致</div><div class="t">2026-11-02 09:20 自动</div></div></div>
      <div class="tl-item"><div class="tl-dot"></div><div class="tl-body"><div>平台运营受理，通知侵权方下架</div><div class="t">2026-11-02 10:05</div></div></div>
      <div class="tl-item"><div class="tl-dot" style="border-color:#c9922e"></div><div class="tl-body"><div>核实成立，出具处理结论</div><div class="t">待处理</div></div></div>
    </div>
  </div>
</div>"""
    return studio_shell("ph-complaints.html", "侵权投诉", body)


def page_ph_notices():
    body = f"""
<div class="grid-13">
  <div class="card">
    <div class="card-title">平台公告</div>
    {notices([("授权价格调整通知", "自 11 月 1 日起，商用授权平台服务费维持 20%，个人授权不做调整。", "2026-10-30 10:00"),
              ("10 月结算单已生成", "请于 11 月 8 日前在「收益结算」页确认，逾期顺延至下月打款。", "2026-11-01 09:30"),
              ("侵权处理流程修订", "投诉受理后 48 小时内完成初核，核实成立的作品将暂停授权销售。", "2026-10-18 14:20")])}
  </div>
  <div class="card">
    <div class="card-title">公告详情</div>
    <div class="serif" style="font-size:18px;margin-bottom:6px">10 月结算单已生成</div>
    <div class="muted">2026-11-01 09:30 · 平台运营</div>
    <div style="margin-top:14px;line-height:2;font-size:12px;color:var(--ink-2)">
      2026 年 10 月账期结算单已生成，统计口径为 10 月 1 日至 10 月 31 日期间「已发证」的授权订单。<br>
      摄影师分成比例 80%，平台服务费 20%。请各位摄影师在 11 月 8 日前完成确认，确认后 3 个工作日内打款。<br>
      如对订单金额有异议，可在「授权销售」页导出明细核对，或通过工单联系运营。
    </div>
  </div>
</div>"""
    return studio_shell("ph-notices.html", "公告", body)


def page_ph_profile():
    body = f"""
<div class="grid-13">
  <div class="card" style="text-align:center">
    <img src="{avatar(1)}" style="width:86px;height:86px;border-radius:50%;object-fit:cover;margin:6px auto 12px">
    <div class="serif" style="font-size:18px">沈墨白</div>
    <div class="muted">摄影师 · 大理</div>
    <div style="margin-top:12px"><button class="btn">更换头像</button></div>
    <div class="rowline" style="margin-top:16px"><span>实名状态</span>{tag("已认证", "ok")}</div>
    <div class="rowline"><span>入驻时间</span><b>2025-03-11</b></div>
    <div class="rowline"><span>登记作品</span><b>12 件</b></div>
  </div>
  <div class="card">
    <div class="card-title">个人资料</div>
    <div class="form-grid">
      <div class="field"><label>真实姓名</label><input class="input" value="沈墨白"></div>
      <div class="field"><label>手机号</label><input class="input" value="13800008421"></div>
      <div class="field"><label>常用拍摄地</label><input class="input" value="云南 · 大理"></div>
      <div class="field"><label>擅长题材</label><input class="input" value="人文 / 风光"></div>
      <div class="field full"><label>工作室简介</label><input class="input" value="十年旅拍，专注西南山地与高原湖泊。"></div>
    </div>
    <div style="margin-top:16px"><button class="btn primary">保存资料</button></div>
  </div>
  <div class="card" style="margin-top:16px">
    <div class="card-title">修改密码</div>
    <div class="form-grid" style="grid-template-columns:1fr 1fr 1fr">
      <div class="field"><label>原密码</label><input class="input" type="password" value="******"></div>
      <div class="field"><label>新密码</label><input class="input" type="password" placeholder="至少 6 位"></div>
      <div class="field"><label>确认新密码</label><input class="input" type="password"></div>
    </div>
    <button class="btn primary" style="margin-top:14px">更新密码</button>
  </div>
</div>"""
    return studio_shell("ph-profile.html", "个人资料", body)


def page_cl_home():
    cards = "".join(
        f'<div class="shot"><div class="ph"><img src="{work_img(i)}" alt="">'
        f'<span class="lic">{"商用可授" if i % 2 == 0 else "买断"}</span>'
        f'<span class="price">¥{1280 + i * 200}</span></div>'
        f'<div class="meta"><div class="t">{WORK_NAMES[i]}</div>'
        f'<div class="s"><span>{CITIES[i]} · {STYLES[i]}</span><span>{SHOOTERS[i]}</span></div></div></div>'
        for i in range(8))
    body = f"""
<div class="hero">
  <img src="../assets/work-2.jpg" alt=""><div class="mask"></div>
  <div class="txt">
    <div style="font-size:11px;letter-spacing:3px;color:#e2c98d">LICENSED TRAVEL PHOTOGRAPHY</div>
    <h1>为你的品牌，找到一张<br>有版权底气的旅拍</h1>
    <p>每一张作品都经过权属审核与哈希存证，授权范围、期限、场景写进电子授权书，商用可追溯、可举证。</p>
    <button class="btn gold">浏览作品库 →</button>
  </div>
</div>
<div class="card">
  <div class="toolbar">
    <input class="input" style="min-width:240px" placeholder="搜索作品名、摄影师、城市">
    <select class="select"><option>全部城市</option><option>大理</option><option>京都</option><option>冰岛</option></select>
    <select class="select"><option>全部风格</option><option>风光</option><option>人文</option><option>街拍</option><option>建筑</option></select>
    <select class="select"><option>全部用途</option><option>个人</option><option>商用</option><option>买断</option></select>
    <button class="btn primary">{icon("search")} 检索</button>
    <div class="spacer"></div>
    <span class="muted">共 164 件已登记作品</span>
  </div>
  <div class="masonry">{cards}</div>
  {pager(164)}
</div>
<div class="grid3">
  <div class="card"><div class="card-title">权属已核</div><div class="muted">平台逐件核对拍摄信息与摄影师实名资料，通过后才进入作品库。</div></div>
  <div class="card"><div class="card-title">授权清晰</div><div class="muted">个人 / 商用 / 买断三类授权，价格公开，商用必须写明使用场景。</div></div>
  <div class="card"><div class="card-title">可举证</div><div class="muted">原图哈希存证 + 登记证书，发现盗用可提交投诉并凭哈希比对举证。</div></div>
</div>"""
    return portal_shell("cl-gallery.html", "作品库", body)


def page_cl_gallery():
    cards = "".join(
        f'<div class="shot"><div class="ph"><img src="{work_img(i)}" alt="">'
        f'<span class="lic">{"商用可授" if i % 2 == 0 else "买断"}</span>'
        f'<span class="price">¥{1280 + i * 200}</span></div>'
        f'<div class="meta"><div class="t">{WORK_NAMES[i]}</div>'
        f'<div class="s"><span>{CITIES[i]} · {STYLES[i]}</span><span>{SHOOTERS[i]}</span></div></div></div>'
        for i in range(12))
    body = f"""
<div class="card">
  <div class="toolbar">
    <input class="input" style="min-width:260px" placeholder="搜索作品名、摄影师、城市">
    <select class="select"><option>全部城市</option><option>大理</option><option>京都</option></select>
    <select class="select"><option>全部风格</option><option>风光</option><option>人文</option><option>街拍</option></select>
    <select class="select"><option>价格从低到高</option><option>最新登记</option></select>
    <button class="btn primary">{icon("search")} 检索</button>
    <div class="spacer"></div>
    <span class="pill line">164 件作品</span>
  </div>
  <div class="masonry">{cards}</div>
  {pager(164)}
</div>"""
    return portal_shell("cl-gallery.html", "作品库", body)


def page_cl_detail():
    body = f"""
<div class="detail-grid">
  <div>
    <div class="detail-img"><img src="../assets/work-5.jpg" alt=""></div>
    <div class="card" style="margin-top:16px">
      <div class="card-title">作品信息</div>
      <div class="meta-list">
        <div class="row"><span>拍摄地</span><b>云南 · 大理</b></div>
        <div class="row"><span>拍摄日期</span><b>2026-09-18</b></div>
        <div class="row"><span>风格题材</span><b>人文</b></div>
        <div class="row"><span>摄影师</span><b>沈墨白</b></div>
        <div class="row"><span>登记号</span><b>DR-2026-0113</b></div>
        <div class="row"><span>原图哈希</span><span class="hash">9f2c41ab7d0e5b83c4a1e77f2d90b6a3…</span></div>
        <div class="row" style="border:none"><span>登记时间</span><b>2026-10-12 14:26</b></div>
      </div>
    </div>
  </div>
  <div>
    <div class="card">
      <div class="serif" style="font-size:22px;letter-spacing:.5px">洱海晨雾</div>
      <div class="muted" style="margin:4px 0 14px">大理 · 人文 · 沈墨白</div>
      <div style="display:flex;flex-direction:column;gap:9px">
        <div class="price-card"><div class="n">个人授权</div><div class="p">¥ 380</div><div class="d">期限 12 个月 · 非商业用途</div></div>
        <div class="price-card sel"><div class="n">商用授权</div><div class="p">¥ 1,280</div><div class="d">期限 12 个月 · 需填写使用场景</div></div>
        <div class="price-card"><div class="n">买断授权</div><div class="p">¥ 4,800</div><div class="d">不限期 · 可转授权</div></div>
      </div>
      <div class="field" style="margin-top:14px"><label>具体使用场景（商用必填）</label>
        <input class="input" placeholder="例：2026 冬季民宿推广海报，线上投放"></div>
      <button class="btn primary" style="width:100%;justify-content:center;margin-top:14px">立即购买授权</button>
      <div class="muted" style="text-align:center;margin-top:8px">支付成功后自动生成电子授权书</div>
    </div>
    <div class="card" style="margin-top:16px">
      <div class="card-title">授权范围</div>
      <div class="rowline"><span>使用地域</span><b>中国大陆</b></div>
      <div class="rowline"><span>可修改</span><b>可裁切，不可合成篡改</b></div>
      <div class="rowline"><span>署名</span><b>需标注摄影师</b></div>
      <div class="rowline"><span>转授权</span><b>仅买断可转授</b></div>
    </div>
  </div>
</div>"""
    return portal_shell("cl-gallery.html", "作品详情", body)


def page_cl_orders():
    rows = []
    for i in range(6):
        rows.append([
            f'<span class="hash">LP2026{1102 - i}{10 + i}</span>',
            name_cell(WORK_NAMES[i], f"{CITIES[i]} · {STYLES[i]}"),
            ["商用", "个人", "买断"][i % 3], f"¥ {380 + i * 460}.00",
            tag("已发证", "ok") if i % 3 == 0 else (tag("已付款", "info") if i % 3 == 1 else tag("待付款", "wait")),
            f"2026-10-{26 - i:02d}",
        ])
    body = f"""
<div class="kpi-row">
  {kpi("累计授权", "18", "p", "覆盖 6 个品牌项目")}
  {kpi("本年支出", "¥ 21,460", "g", "商用为主")}
  {kpi("可用授权", "15", "p", "3 件临近到期")}
  {kpi("待付款", "1", "o", "¥ 4,800.00")}
</div>
<div class="card">
  <div class="toolbar">
    <input class="input" placeholder="订单号 / 作品名">
    <select class="select"><option>全部状态</option><option>待付款</option><option>已付款</option><option>已发证</option></select>
    <button class="btn primary">{icon("search")} 查询</button>
    <div class="spacer"></div>
    <span class="pill line">授权书可随时下载</span>
  </div>
  {table(["订单号", "作品", "用途", "金额", "状态", "下单日"], rows, ops=True, ops_text="授权书 详情")}
  {pager(18)}
</div>"""
    return portal_shell("cl-orders.html", "我的授权", body)


def page_cl_cert():
    body = f"""
<div class="grid-13" style="grid-template-columns:1.5fr .5fr">
  <div class="cert">
    <h2>作 品 授 权 书</h2>
    <div class="no">授权书编号：LP20261102013　|　订单号：LP20261102013</div>
    <div class="rows">
      <div class="r"><span>授权方</span><span>沈墨白（摄影师，平台实名认证）</span></div>
      <div class="r"><span>被授权方</span><span>云图广告有限公司</span></div>
      <div class="r"><span>作品名称</span><span>洱海晨雾（登记号 DR-2026-0113）</span></div>
      <div class="r"><span>授权用途</span><span>商用 · 2026 冬季民宿推广海报，线上投放</span></div>
      <div class="r"><span>授权期限</span><span>2026-11-02 至 2027-11-01（12 个月）</span></div>
      <div class="r"><span>授权地域</span><span>中国大陆</span></div>
      <div class="r"><span>授权金额</span><span>人民币 ¥ 1,280.00</span></div>
      <div class="r" style="border:none"><span>作品哈希</span><span class="hash">9f2c41ab7d0e5b83c4a1e77f2d90b6a3…</span></div>
    </div>
    <div class="seal"><b>旅拍素材版权登记与授权平台</b><br><span style="font-size:11px">2026-11-02　电子签章</span></div>
  </div>
  <div>
    <div class="card">
      <div class="card-title">授权书</div>
      <div class="rowline"><span>状态</span>{tag("已发证", "ok")}</div>
      <div class="rowline"><span>签发时间</span><b>2026-11-02 10:12</b></div>
      <div class="rowline"><span>有效期至</span><b>2027-11-01</b></div>
      <button class="btn primary" style="width:100%;justify-content:center;margin-top:12px">下载 / 打印</button>
      <div class="muted" style="margin-top:10px">授权书含作品缩略图与授权范围（需求 3.2），可核验编号与哈希。</div>
    </div>
    <div class="card" style="margin-top:16px">
      <div class="card-title">作品缩略图</div>
      <img src="../assets/work-1.jpg" style="border-radius:10px;width:100%;aspect-ratio:4/3;object-fit:cover">
    </div>
  </div>
</div>"""
    return portal_shell("cl-cert.html", "授权书", body)


def page_cl_notices():
    body = f"""
<div class="grid-13">
  <div class="card">
    <div class="card-title">平台公告</div>
    {notices([("商用授权场景填写规范", "下单时必须写明投放渠道、载体与时间范围，否则运营将退回补充。", "2026-10-26 11:00"),
              ("新增「买断授权」作品 12 件", "西南山地系列已开放买断，支持转授权。", "2026-10-20 09:15"),
              ("关于侵权投诉的受理说明", "投诉需提供可访问链接，平台 48 小时内初核。", "2026-10-11 16:40")])}
  </div>
  <div class="card">
    <div class="card-title">商用授权场景填写规范</div>
    <div class="muted">2026-10-26 11:00 · 平台运营</div>
    <div style="margin-top:14px;line-height:2;font-size:12px;color:var(--ink-2)">
      为避免授权范围争议，商用授权下单时请在「具体使用场景」中写明：<br>
      1. 投放渠道（线上 / 线下 / 印刷 / 户外）；<br>
      2. 载体（海报、详情页、短视频、包装等）；<br>
      3. 时间范围与地域范围；<br>
      4. 是否涉及二次修改（裁切允许，合成篡改不允许）。<br>
      场景描述不清的订单，运营会退回补充后重新提交。
    </div>
  </div>
</div>"""
    return portal_shell("cl-notices.html", "公告", body)


def page_cl_profile():
    body = f"""
<div class="grid-13">
  <div class="card" style="text-align:center">
    <img src="{avatar(3)}" style="width:86px;height:86px;border-radius:50%;object-fit:cover;margin:6px auto 12px">
    <div class="serif" style="font-size:18px">云图广告</div>
    <div class="muted">商用客户 · 上海</div>
    <div style="margin-top:12px"><button class="btn">更换头像</button></div>
    <div class="rowline" style="margin-top:16px"><span>企业认证</span>{tag("已认证", "ok")}</div>
    <div class="rowline"><span>累计授权</span><b>18 件</b></div>
    <div class="rowline"><span>合作摄影师</span><b>7 位</b></div>
  </div>
  <div class="card">
    <div class="card-title">企业资料</div>
    <div class="form-grid">
      <div class="field"><label>企业名称</label><input class="input" value="云图广告有限公司"></div>
      <div class="field"><label>联系人</label><input class="input" value="许一诺"></div>
      <div class="field"><label>手机号</label><input class="input" value="13900002731"></div>
      <div class="field"><label>所在城市</label><input class="input" value="上海"></div>
      <div class="field full"><label>常用投放场景</label><input class="input" value="品牌海报、线上详情页、短视频封面"></div>
    </div>
    <div style="margin-top:16px"><button class="btn primary">保存资料</button></div>
  </div>
</div>
<div class="card" style="margin-top:16px">
  <div class="card-title">修改密码</div>
  <div class="form-grid" style="grid-template-columns:1fr 1fr 1fr">
    <div class="field"><label>原密码</label><input class="input" type="password" value="******"></div>
    <div class="field"><label>新密码</label><input class="input" type="password" placeholder="至少 6 位"></div>
    <div class="field"><label>确认新密码</label><input class="input" type="password"></div>
  </div>
  <button class="btn primary" style="margin-top:14px">更新密码</button>
</div>"""
    return portal_shell("cl-profile.html", "个人资料", body)


def page_index():
    rows = ""
    for group, pages in [
        ("平台运营", [("运营总览", "ops-dashboard.html"), ("登记审核", "ops-audits.html"), ("作品库", "ops-artworks.html"),
                  ("授权订单", "ops-orders.html"), ("分成结算", "ops-settlements.html"), ("侵权投诉", "ops-infringe.html"),
                  ("用户管理", "ops-users.html"), ("角色权限", "ops-roles.html"), ("菜单管理", "ops-menus.html"),
                  ("公告管理", "ops-notices.html"), ("操作日志", "ops-logs.html")]),
        ("摄影师", [("工作台", "ph-home.html"), ("我的作品", "ph-artworks.html"), ("上传登记", "ph-upload.html"),
                 ("授权定价", "ph-licenses.html"), ("授权销售", "ph-sales.html"), ("收益结算", "ph-earnings.html"),
                 ("侵权投诉", "ph-complaints.html"), ("公告", "ph-notices.html"), ("个人资料", "ph-profile.html")]),
        ("商用客户", [("作品库首页", "cl-home.html"), ("作品广场", "cl-gallery.html"), ("作品详情", "cl-detail.html"),
                  ("我的授权", "cl-orders.html"), ("授权书", "cl-cert.html"), ("公告", "cl-notices.html"),
                  ("个人资料", "cl-profile.html")]),
        ("公共", [("登录 / 注册", "login.html")]),
    ]:
        cells = "".join(f'<a class="btn" href="pages/{h}" style="margin:4px 6px 4px 0">{n}</a>' for n, h in pages)
        rows += f'<div class="card" style="margin-bottom:14px"><div class="card-title">{group}<span class="sub">{len(pages)} 页</span></div><div>{cells}</div></div>'
    return head("设计稿索引") + f"""
<div style="padding:34px 40px;max-width:1060px;margin:0 auto">
  <div class="serif" style="font-size:28px;letter-spacing:1px">{FULL}</div>
  <div class="muted" style="margin:6px 0 22px">设计稿索引 · 三角色共 28 页 · 点击进入各页面原型（内置假数据，可跳转）</div>
  {rows}
</div></body></html>"""


PAGE_FUNCS = [
    ("login.html", page_login),
    ("ops-dashboard.html", page_ops_dashboard),
    ("ops-audits.html", page_ops_audits),
    ("ops-artworks.html", page_ops_artworks),
    ("ops-orders.html", page_ops_orders),
    ("ops-infringe.html", page_ops_infringe),
    ("ops-settlements.html", page_ops_settlements),
    ("ops-users.html", page_ops_users),
    ("ops-roles.html", page_ops_roles),
    ("ops-menus.html", page_ops_menus),
    ("ops-notices.html", page_ops_notices),
    ("ops-logs.html", page_ops_logs),
    ("ph-home.html", page_ph_home),
    ("ph-artworks.html", page_ph_artworks),
    ("ph-upload.html", page_ph_upload),
    ("ph-licenses.html", page_ph_licenses),
    ("ph-sales.html", page_ph_sales),
    ("ph-earnings.html", page_ph_earnings),
    ("ph-complaints.html", page_ph_complaints),
    ("ph-notices.html", page_ph_notices),
    ("ph-profile.html", page_ph_profile),
    ("cl-home.html", page_cl_home),
    ("cl-gallery.html", page_cl_gallery),
    ("cl-detail.html", page_cl_detail),
    ("cl-orders.html", page_cl_orders),
    ("cl-cert.html", page_cl_cert),
    ("cl-notices.html", page_cl_notices),
    ("cl-profile.html", page_cl_profile),
]


if __name__ == "__main__":
    for name, fn in PAGE_FUNCS:
        (PAGES / name).write_text(fn(), encoding="utf-8")
    (ROOT / "index.html").write_text(page_index(), encoding="utf-8")
    print("pages =", len(PAGE_FUNCS) + 1)
