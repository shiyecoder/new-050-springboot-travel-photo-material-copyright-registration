# 基于SpringBoot+Vue的旅拍素材版权登记与授权系统

**项目编号** `NEW-050`  
**技术栈** Spring Boot / Vue / MySQL

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 NEW-050，基于SpringBoot+Vue的旅拍素材版权登记与授权系统」。具体材料以回复为准。

## 项目简介

摄影师上传作品并登记版权（哈希存证），平台生成可检索的作品库，商用方按用途购买授权，授权书线上生成，侵权可举证。

旅拍摄影师的样片被同行盗用很常见，发了水印也挡不住。商用客户想买授权却找不到人，价格靠私聊，没有标准。

#### 适用角色

- **摄影师**　上传作品、登记版权、设置授权价格。
- **商用客户**　检索作品、购买授权、下载授权书。
- **平台运营**　审核登记、处理侵权投诉、结算。

#### 核心功能

**版权登记**

- **上传存证**　原图哈希 + 拍摄信息。
- **证书**　生成带时间戳的登记证书。

**授权交易**

- **授权下单**　选用途与期限，填写具体使用场景。
- **电子授权书**　含作品缩略图与授权范围。

#### 业务流程与规则

**核心业务流程**

摄影师上传原图与拍摄信息，系统计算文件哈希存证。平台审核作品权属，通过后进入作品库。摄影师设置授权类型（个人/商用/买断）与价格。商用客户检索并按用途下单。支付后生成电子授权书（含作品、用途、期限）。发现盗用可提交投诉，凭登记信息举证。

**关键业务规则**

同一原图哈希不可重复登记，防止抢注。商用授权必须填写具体使用场景，买断授权不限期。侵权投诉需提供可访问的侵权链接，否则不予受理。

#### 系统设计

- **分层约定**　Controller 只做参数校验与协议转换，业务规则全部落在 Service，Mapper 只负责数据访问。跨表事务在 Service 层用 @Transactional 声明，禁止在 Controller 中开启事务。

#### 业务数据

- **作品**　相关记录包括作品名、摄影师、拍摄地、拍摄日期、预览图、原图哈希、待审、已登记、驳回。
- **授权类型**　相关记录包括作品、个人、商用、买断、价格、授权期限、在售、下架。
- **授权订单**　相关记录包括订单号、授权类型、购买方、具体用途、金额、授权书、待付、已付、已发证。
- **侵权投诉**　相关记录包括作品、投诉人、侵权链接、证据截图、待处理、已核实、驳回。
- **分成结算**　相关记录包括摄影师、月份、订单数、结算金额、待确认、已打款。

#### 技术栈与数据关联

案例采用 Spring Boot、MyBatis-Plus、Vue 3、Element Plus 和 MySQL。前端按角色提供操作页面、详情和查询入口，后端集中处理数据校验和业务状态，数据库保存流程各阶段产生的记录。阅读项目时可以先用作品、授权类型、授权订单定位核心数据，再对照页面操作前后的记录变化。查看业务页面时，可以把当前状态、提交人和处理结果放在一起核对。同一条记录从办理页面进入汇总查询之后，可以继续按对应业务条件回查详情，便于解释统计结果来自哪些操作。

## 界面截图

[![项目界面 1](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/01.jpg)
[![项目界面 2](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-050/10.jpg)

### 功能要点

- 版权登记

- 授权交易

- 维权与结算

### 演示视频

原项目包含演示视频。联系时发送「领取项目 NEW-050」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
