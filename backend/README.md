<div align="center">
  <img src="../brand/breeze-logo.png" width="220" alt="Breeze Logo" />
  <h1>Spring Breeze Mall · 后端服务（JDK 25 / Spring Boot 4）</h1>

  <p>
    <a href="https://github.com/lilishop/lilishop"><img src="https://img.shields.io/github/stars/lilishop/lilishop.svg?style=social&logo=github" alt="GitHub Stars" /></a>
    <a href="https://gitee.com/beijing_hongye_huicheng/lilishop"><img src="https://gitee.com/beijing_hongye_huicheng/lilishop/badge/star.svg?theme=dark" alt="Gitee Stars" /></a>
    <a href="./LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-blue.svg" alt="License" /></a>
    <a href="https://openjdk.org/projects/jdk/25/"><img src="https://img.shields.io/badge/Java-25-orange.svg" alt="Java 25" /></a>
    <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen.svg" alt="Spring Boot 4.2.1" /></a>
  </p>

  <p>
    <a href="https://pickmall.cn">🏠 官方网站</a> ·
    <a href="https://bdwx2tfwwt.feishu.cn/wiki/space/7675179368632617952?ccm_open_type=lark_wiki_spaceLink&open_tab_from=wiki_home">📖 产品文档</a> ·
    <a href="#2-在线演示">💻 在线演示</a> ·
    <a href="#7-社区与支持">💬 微信交流群</a>
  </p>

  <p>
    <b>简体中文</b> | <a href="./README.en.md">English</a>
  </p>
</div>

> ⭐ **如果觉得项目不错，请点击右上角 `Star` 收藏支持！您的 Star 是我们持续开源迭代的最大动力！**

**BREEZE** 是基于 Spring Boot / Vue 3 / uni-app 开发的开源商城系统，支持 B2B2C 多商户商城、微信小程序商城、H5 商城、APP 商城、直播电商、分销返佣、秒杀活动。

### ✨ 为什么选择 Breeze
- 🟢 **真 Apache-2.0 协议**：支持免费商用与私有化闭源二开，无版权后顾之忧。
- 🚀 **JDK 25 + Spring Boot 4 全新栈**：本 monorepo 后端采用 `Spring Boot 4.2.1 + JDK 25 + MyBatis-Plus 3.5.18.1`，前端为 `Vue 3.5 + uni-app`。完整说明见仓库根 [`README.md`](../README.md)。
- 🧩 **全端生产级完整闭环**：覆盖 **平台端、商家端、PC 端、H5、微信小程序、APP、IM 客服端**，内置商品、订单、售后、多商家结算、秒杀拼团、二级分销、直播、多维统计报表等完整电商业务。

---

## 1. 项目简介

**Breeze** 是一款功能完善的 B2B2C 多商户商城系统，采用前后端分离架构，全端代码开源。  
后端基于 **Spring Boot 4.2.1**（JDK 25）构建，具备高内聚、低耦合的特性，按角色职责拆分为独立的 API 服务模块，支持独立部署与弹性扩展；前端覆盖 PC、管理后台、H5、小程序和 APP，基于 **Vue 3** 和 **uni-app** 开发。

本仓库（`spring-breeze-mall`）为 **Java 后端服务源码主仓库**。

- **官方网站**: <https://pickmall.cn>
- **官方文档**: [产品文档](https://bdwx2tfwwt.feishu.cn/wiki/space/7675179368632617952?ccm_open_type=lark_wiki_spaceLink&open_tab_from=wiki_home)
- **Gitee 仓库**: <https://gitee.com/beijing_hongye_huicheng>
- **GitHub 主仓库**: <https://github.com/lilishop/lilishop>

---

## 2. 在线演示

> **注意**: 演示站手机验证码统一为 `111111`。演示环境部署于 `master` 分支。

| 演示站点 | 访问地址 | 演示账号 |
| :--- | :--- | :--- |
| 2026-11-14 | 每日免费抽奖 | 支持每日免费抽奖，可抽取积分或优惠券并查看抽奖记录。 |
| **平台运营管理端 (`manager`)** | <https://admin-b2b2c.pickmall.cn> | 账号：`admin` / 密码：`123456` |
| **商家店铺管理端 (`seller`)** | <https://store-b2b2c.pickmall.cn> | 账号：`13011111111` / 密码：`111111` |
| **商城 PC 买家端 (`buyer`)** | <https://pc-b2b2c.pickmall.cn> | 可使用手机号验证码 `111111` 登录 |
| **移动端 H5 (`uni-app`)** | <https://m-b2b2c.pickmall.cn> | 可使用手机号验证码 `111111` 登录 |

| 微信小程序 | 移动端 H5（[点击直接访问](https://m-b2b2c.pickmall.cn)） |
| :---: | :---: |
| <img src="https://static.pickmall.cn/images/h5-qrcode.png" width="180" alt="微信小程序体验码" /> | <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/h5-qrcode.png" width="180" alt="移动端 H5 体验二维码" /> |
| 微信扫码体验小程序 | 手机扫码或访问 <https://m-b2b2c.pickmall.cn> |

### 移动端界面预览

| 商城首页 | 商品列表 | 商品详情 | 填写订单 | 个人中心 |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/image.png" width="160" alt="商城首页" /> | <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/image3.png" width="160" alt="商品列表" /> | <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/image4.png" width="160" alt="商品详情" /> | <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/image5.png" width="160" alt="填写订单" /> | <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/image2.png" width="160" alt="个人中心" /> |

---

## 3. 核心特性与技术栈

### 核心特性
- **全端覆盖**: 一套后端服务支撑 PC、H5、微信小程序、Android / iOS APP、商家端与平台运营端。
- **多商家入驻 (B2B2C)**: 支持自营与多商户入驻并存，涵盖店铺审核、商品审核、拆单发货、促销活动与店铺结算。
- **API 服务解耦**: 按业务端拆分为 `buyer-api`、`manager-api`、`im-api`，共用 `framework` 领域层，既可轻量单体式部署，也可按模块独立横向扩展。
- **丰富营销与交易形态**: 支持限时秒杀、多人拼团、优惠券、满减、积分商城、砍价、二级分销、购物卡、卡密商品、预约服务商品及微信小程序直播。
- **多云适配与开箱即用**: 内置阿里云 OSS、腾讯云 COS、华为云 OBS、MinIO 多云对象存储切换，集成微信支付 V3、支付宝、快递 100 等全链路三方能力。

### 后端技术栈
| 类别 | 技术选型 | 说明 |
| :--- | :--- | :--- |
| 基础运行环境 | `JDK 25` | 已验证 Temurin 25 |
| 核心框架 | `Spring Boot 4.2.1` | 核心 Web、AOP、事务与自动装配底座 |
| 安全与认证 | `Spring Security` + `JWT (jjwt 0.13)` | 多角色（买家/商家/管理员）无状态认证与权限控制 |
| ORM 与数据库 | `MyBatis-Plus 3.5.18.1` + `Druid` + `MySQL 9.7` | 数据持久化、分页、连接池监控 |
| 缓存与分布式协调 | `Redis` + `Redisson 3.52` | 分布式缓存、分布式锁、限流与延时任务队列 |
| 任务调度 | `Quartz` | 商品定时上下架、促销状态流转、统计汇总等定时任务 |
| 即时通讯与推送 | `WebSocket` + `Eclipse Paho MQTT` | 在线客服消息与实时通知推送 |
| 接口文档 | `SpringDoc OpenAPI 3 (3.0.3)` | 自动化 RESTful API 接口文档 |
| 对象存储 | `Aliyun OSS` / `Tencent COS` / `Huawei OBS` / `MinIO` | 可插拔多云文件与图片存储方案 |
| 支付与三方集成 | `WeChatPay V3` / `Alipay SDK` / `快递100` / `阿里云短信` | 支付收银、退款、物流轨迹查询與短信通知 |

### 后端工具链与依赖治理现状（2027-01）

- **JSON**：业务统一 `JsonUtil`（Jackson 3），业务模块禁止直接依赖 Gson / fastjson / fastjson2。支付宝 SDK 所需的 Fastjson2 兼容层仅在 `alipay-sdk-bridge` 内以 optional + shade 提供，业务模块依赖树不展开。
- **HTTP**：出站统一 `HttpClientUtils`（Apache HttpClient），支持 JSON、form、multipart、原始字节和 Content-Type 响应；非 2xx、IO、超时显式失败，异常信息不携带完整查询串。业务禁止 `HttpURLConnection` 和直接依赖 Apache HttpClient；支付 `AbstractHttpDelegate` 使用 JDK HttpClient，是保留的例外。
- **工具与加密**：Hutool、commons-lang3、Guava、commons-codec、xk-time、UserAgentUtils、org.json、Jodd 的业务引用已清零。字符串/集合/日期/摘要/AES/Excel/二维码分别使用 `Strings`、`CollUtils`、`DateUtil`、`Digests`、`Cryptos`、`cn.breeze.common.excel`、`QrCodeKit`。BouncyCastle jar 仅为 SDK 运行时保留，业务代码不 import；`dom4j` 2.1.3 为支付宝 SDK 服务窗 Schema 兼容保留。
- **架构守门**：`architecture-tests` 使用 ArchUnit 硬规则约束依赖边界；fastjson 隔离由 `scripts/check-json-deps.mjs` 校验。细则见 [`CODE-STYLE.md`](CODE-STYLE.md) 与 [`UPGRADE-NOTES.md`](UPGRADE-NOTES.md)。

---

## 4. 目录结构

```text
breeze
├── framework/                # 【公共核心与领域模块】业务实体、Mapper、Service、基础设施封装
│   └── src/main/java/cn/breeze/
│       ├── cache/            # Redis / Redisson 缓存与分布式锁封装
│       ├── common/           # 通用异常、统一响应、安全认证、加密与工具类
│       ├── config/           # 全局配置类（线程池、WebMVC、序列化等）
│       ├── mybatis/          # MyBatis-Plus 审计填充、分页与基础基类
│       ├── trigger/          # 延时任务与事件触发器
│       └── modules/          # 核心电商业务领域模块
│           ├── goods/        # 商品、分类、品牌、规格、参数、评价、商品分组
│           ├── order/        # 购物车、交易收银、订单履约、拆单发货、售后维权、发票
│           ├── member/       # 会员体系、等级、积分、收货地址、足迹与收藏
│           ├── store/        # 商家入驻、店铺设置、运费模板、结算单
│           ├── promotion/    # 秒杀、拼团、优惠券、满减、积分商品、砍价、直播
│           ├── distribution/ # 二级分销员、分销商品与佣金结算
│           ├── appointment/  # 预约服务商品模块
│           ├── payment/      # 微信支付 V3、支付宝、预存款钱包收银台封装
│           ├── wallet/       # 会员预存款钱包、购物卡、提现与流水
│           ├── finance/      # 财务对账与发票管理
│           ├── statistics/   # 营业、商品、会员、营销、分销统计与经营报表
│           ├── page/         # PC 与移动端可视化楼层装修、专题页与导航设置
│           ├── im/           # 在线客服会话与消息领域模型
│           ├── permission/   # 平台管理员、部门、角色与菜单权限
│           └── system/       # 系统设置、地区、敏词、定时任务、OSS/短信/物流插件
├── alipay-sdk-bridge/        # 支付宝 SDK 隔离桥接与 Fastjson2 兼容层
├── architecture-tests/       # ArchUnit 架构与依赖守门
├── buyer-api/                # 【买家端 API 服务】面向 PC / H5 / 小程序 / APP 的接口层
├── manager-api/              # 【平台管理端 & 商家店铺端 API 服务】面向运营后台与商家后台的接口层
├── im-api/                   # 【在线客服 API 服务】面向 IM Web 与移动端的即时通讯服务
├── config/                   # 外部配置目录（本地默认 127.0.0.1）
├── scripts/                  # 依赖、安全、迁移与质量门禁脚本
└── DB/                       # 数据库初始化 SQL、Flyway 说明与历史对账文档
```

---

## 5. 配套源码仓库

本仓库为 **Java 后端服务源码**（`spring-breeze-mall`）。完整系统由以下四个核心仓库组成：

| 仓库名称 | 职责说明 | 仓库地址 |
| :--- | :--- | :--- |
| **`lilishop`** | 后端服务源码（Spring Boot 4 / Java 21） | [Gitee](https://gitee.com/beijing_hongye_huicheng/lilishop) · [GitHub](https://github.com/lilishop/lilishop) |
| **`lilishop-ui`** | PC 商城 / 商家端 / 运营管理端 / IM Web 前端 | [Gitee](https://gitee.com/beijing_hongye_huicheng/lilishop-ui) |
| **`lilishop-uniapp`** | 买家端 H5 / 微信小程序 / Android & iOS APP | [Gitee](https://gitee.com/beijing_hongye_huicheng/lilishop-uniapp) |
| **`docker`** | 容器化部署编排、镜像与数据库脚本 | [Gitee](https://gitee.com/beijing_hongye_huicheng/docker) · [MySQL 脚本](https://gitee.com/beijing_hongye_huicheng/docker/tree/master/init/mysql) |

---

## 6. 开源与授权

本项目遵循 [Apache-2.0](./LICENSE) 开源协议，版权归 **北京宏业汇成科技有限公司** 所有。允许个人及企业免费用于学习、研究、修改和商业用途（需保留原始版权和许可声明）。

---

## 7. 社区与支持

我们欢迎任何形式的交流与贡献。在提问前，请先查阅 [产品文档](https://bdwx2tfwwt.feishu.cn/wiki/space/7675179368632617952?ccm_open_type=lark_wiki_spaceLink&open_tab_from=wiki_home)，并参考 [《提问的智慧》](https://github.com/ryanhanwu/How-To-Ask-Questions-The-Smart-Way/blob/master/README-zh_CN.md) 以便高效沟通。

- **[在线客服](https://work.weixin.qq.com/kfid/kfc4d8dc24a73c15f44)**
- **微信交流群**:  
  <img src="https://lilishop-wechat.oss-cn-beijing.aliyuncs.com/wechat.jpg" width="200" alt="微信群" />

---

## 8. 升级计划

### ✅ 已完成功能


| 时间 | 功能模块            | 完成内容                                          |
| :--- |:----------------|:----------------------------------------------|
| 2026-11-12 | 优惠券礼包 | 支持券礼包活动创建、多券组合打包、宣传总面额展示、一键领取，以及管理端 H5 推广二维码生成。 |
| 2026-11-12 | 出库单 / 库存流水 | 支持商家端出库单管理和商品库存流水台账。                          |
| 2026-11-06 | 提货卡 | 支持提货卡活动与候选商品配置、制卡发卡、兑换核销及使用记录管理。              |
| 2026-11-05 | 付费会员          | 单一付费会员、开通与续费、有效期、关联权益、商家与商品折扣、平台补贴及付费记录。      |
| 2026-11-04 | 客户等级体系 / 客户权益 | 等级配置、权益介绍、经验值任务与明细、权益发放及重试，提供默认等级与权益数据。       |
| 2026-11-04 | 小程序订单管理       | 增加小程序订单查询入口及微信订单自动上报开关。                       |
| 2026-11-04 | 立减优惠券         | 新增立减券，完善优惠券校验、领取与订单优惠计算。                      |
| 2026-11-04 | 商品定时上下架       | 完善定时上下架计划管理、独立列表及执行校验。                        |
| 2026-11-04 | 微信小程序原生能力 | 接入微信地址导入、头像选择和昵称填写。                           |
| 2026-11-02 | 消息模板 | 支持多渠道模板矩阵维护，统一站内信、短信、微信公众号及小程序订阅消息的场景配置和异步发送。 |
| 2026-10-30 | PC 页面装修 | 重构楼层组件，支持自适应高度、可视化热区绘制及配置交互优化。                |
| 2026-10-29 | 定时任务管理        | 重构为数据库配置驱动，支持运营后台维护任务。                        |
| 2026-10-29 | 敏感词管理 | 支持按业务场景配置过滤开关，并优化词库加载。                        |
| 2026-10-29 | PC 店铺搜索 | 新增店铺列表，支持商品与店铺双模式搜索。                          |
| 2026-10-22 | 分类设置 | 支持四种分类页模板选择、商品列表展示字段开关及模板图片预览。                |
| 2026-10-20 | 移动端页面装修 | 完善可视化编辑器，新增首页组合组件及优惠券、店铺、文章等楼层。               |
| 2026-10-09 | 主题色管理         | 完善主题设置，支持自定义模式。                               |
| 2026-10-02 | 预约服务商品        | 完善预约商品、预约交易及订单详情功能。                           |
| 2026-08-05 | 二级分销          | 由一级分销扩展为二级分销，增加节点配置及分销员中心。                    |
| 2026-08-03 | 卡密商品          | 完善电子卡券履约、订单状态及卡池管理。                           |
| 2026-07-23 | 素材库管理 | 增加文件分类、目录管理及目录归属校验。                           |
| 2026-07-20 | 经营统计报表 | 新增店铺业绩、商品同比环比、销售订单明细及商品销售汇总报表。                |
| 2026-07-13 | 腾讯云直播         | 接入并完善直播、聊天与直播商品相关功能。                          |
| 2026-06-30 | 移动端技术升级 | 升级 Vue 3 与 uView Plus，适配组件和页面。                |
| 2026-06-29 | 电子面单发货 | 完善快递鸟电子面单，支持自动携带运单号发货。                        |
| 2026-06-05 | 后端与管理端框架升级 | Spring Boot 4、管理端 Vue 3 与 Element Plus 升级。    |
| 2026-05-22 | 礼品卡           | 新增礼品卡接口，以及选择、绑定、激活和列表管理。                      |
| 2026-05-20 | 微信提现 | 完善转账状态查询、确认回调和重试处理，后续补充提现规则说明配置。              |
| 2026-04-16 | 置顶评论          | 支持评论置顶及商品评价管理。                                |
| 2026-04-13 | 专用发票（发票上传）    | 完善发票信息字段、发票详情及管理展示。                           |
| 2026-04-01 | 商品虚拟销量        | 支持按商品规格设置虚拟销量，提供单个及批量设置入口。                    |
| 2026-03-30 | 商品分组          | 新增商品分组管理及商品关联功能。                              |
| 2026-03-24 | 会员分组          | 新增会员分组管理。                                     |

### 🔜 近期规划中
- 🔜 微信小店对接
- 🔜 抖店对接
- 🔜 微信小程序原生重构与体验对齐
- 🔜 OpenAPI 开放平台与开发者中心

---

## 9. 常见问题（FAQ）

### 9.1 JDK 25 启动参数（`--sun-misc-unsafe-memory-access=allow`）

业务侧 JSON 已统一为 Jackson（`JsonUtil`），业务模块**禁止**直连 Gson / fastjson / fastjson2。
支付宝 SDK 所需的 Fastjson2 兼容层只存在于 `alipay-sdk-bridge`（optional + shade），
`framework` / `*-api` 的 `dependency:tree` 不再展开这些坐标。父 POM 的
`spring-boot.run.jvmArguments` 仍保留 `--sun-misc-unsafe-memory-access=allow` 与
`--enable-native-access=ALL-UNNAMED`，用于抑制其它库在 JDK 25 上的同类告警/限制。
若用 IDE 直接跑 `*Application.main`，在 Run Configuration 的 VM options 里加同样两项即可。

> 历史说明：迁移前业务 classpath 上的 fastjson2 `JDKUtils` 会刷 `Unsafe::arrayBaseOffset`；
> 现已不再作为业务依赖出现。

### 9.2 操作日志 IP 一直是 `127.0.0.1`

浏览器访问 `localhost` 时 `remoteAddr` 就是回环。`IpUtils.getIpAddress` 对回环会回退到本机局域网 IPv4
（网卡枚举，优先 site-local，如 `192.168.1.5`）。重启 API 后**新日志**生效；历史记录不回写。

### 9.3 经营概况 NPE：`priceDetailDTO` 为 null

部分订单项没有 `price_detail` JSON。`OrderStatisticsServiceImpl.getFreight` / `getDistribution`
已跳过空明细。不要在统计循环里对 `getPriceDetailDTO()` 结果直接取值。

### 9.4 IDE 报 `xxx cannot be resolved`（例如 `cn.breeze.common.utils.SettingValues`）

命令行 `./mvnw compile` 能过，但 VS Code / IDEA 一片红。原因：IDE 解析依赖走的是**本地 Maven 仓库的 jar**，
而不是工作区源码；如果 `framework` 模块加了新类但没重新 `install`，IDE 就会拿旧 jar 解析。

```bash
pnpm backend:install     # 仓库根；等价 backend 下 mvnw -pl framework -am install -DskipTests
```

然后让 IDE 重新加载：

- **VS Code**：`Ctrl+Shift+P` → `Java: Clean Java Language Server Workspace` → Restart and delete
- **IDEA**：右侧 Maven → 点刷新（Reload All Maven Projects）

### 9.5 打包报 `Unable to rename ...manager-api-5.0.2.jar to ....jar.original`

后端进程还在跑，占用了 `target` 里的 jar（Windows 会锁文件）。先停掉进程再打包：

```bash
# 查端口
netstat -ano | findstr :8887      # Windows
lsof -i :8887                      # macOS / Linux
```

### 9.6 MySQL 9 连不上（`mysql_native_password` 相关报错）

MySQL 8.4+ 已移除 `mysql_native_password`，连接串不要带 `useSSL=false&serverTimezone=...&allowPublicKeyRetrieval` 之外的旧参数，
驱动需使用 `caching_sha2_password`。JDBC URL 参考 `config/application-dev.yml`。

### 9.7 启动正常但某些功能报「服务器繁忙」/ 空指针

多为**设置项缺失**（`breeze_setting` 没有对应 key）。

补默认值的脚本已并入 Flyway 迁移 `V3__setting_defaults`，**正常启动 `manager-api` 就会自动补**。
只有在不想启动服务、只想手工修库时才需要直接跑 SQL：

```bash
mysql -u root -p breeze < DB/init-setting-defaults.sql
```

审计与修复背景见 [`SETTING-NPE-AUDIT.md`](SETTING-NPE-AUDIT.md)，迁移现状见 [`DB/MIGRATIONS.md`](DB/MIGRATIONS.md)。

### 9.8 菜单点进去是空白页

菜单表 `breeze_menu.front_route` 存的是**前端视图文件路径**，前端已统一 kebab-case，
因此必须执行三个菜单补丁（幂等，可重复执行）：

```bash
mysql -u root -p breeze < DB/menu-kebab-routes.sql
mysql -u root -p breeze < DB/menu-kebab-names.sql
mysql -u root -p breeze < DB/menu-kebab-front-route.sql
```
