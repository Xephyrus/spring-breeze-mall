# Breeze 品牌标识

> Spring Breeze Mall · 让每一次购物，如沐春风。

![Breeze](breeze-logo.png)

## 设计概念

- **主识别**：以字母 **B** 为骨架，保持电商平台的易识别性与国际化表达；
- **风带**：图标右上两条上扬的弧线是「风」的抽象笔触，同时隐喻速度、轻盈与商品流转；
- **圆角方形**：圆角与柔和渐变让品牌更亲和、适合移动端小尺寸场景；
- **色彩**：深海蓝（稳定、可信）+ 晴空蓝（清晰、开放）+ 薄荷青（轻盈、新鲜）。

## 品牌色

| 名称 | Hex | 用途 |
|---|---|---|
| 深海蓝 Deep Navy | `#0B2B6B` | 文字、深色背景、品牌主色 |
| 晴空蓝 Azure | `#0E6FE2` | 渐变中间色、强调信息 |
| 薄荷青 Mint | `#2DD9C4` | 渐变高光、点缀 |
| 冰蓝 Ice | `#DFF9FF` | 图标内部浅色渐变 |
| 品牌浅底 Mist | `#F5FBFF` | 浅色背景、登录/启动页 |

## 标识文件

| 文件 | 说明 |
|---|---|
| `breeze-icon.svg` / `breeze-icon.png` | 方形图标（SVG 源文件 + 1024px PNG） |
| `breeze-logo.svg` / `breeze-logo.png` | 横向主标识（图标 + Breeze 字标 + 副标，透明背景） |
| `breeze-logo-white.svg` / `breeze-logo-white.png` | 深色背景用的白色字标版本 |

应用内资产：

- Web 应用（manager / seller / buyer / im）的 `public/static/brand/logo-breeze.png` 与
  `public/static/brand/breeze-icon.png`；`BASE_SETTING` 的 logo / favicon 与页面装修默认值
  统一使用 `/static/brand/...`，各端同时内置，管理端、商家端、买家端均可直接加载；
- uni-app：`static/brand/breeze-icon.png`（配置 logo）与 `static/brand/logo-breeze.png`；
- 浏览器 favicon / `logo.ico` 统一由 `breeze-icon.svg` 导出多尺寸 ICO；
- 商家端登录背景、uni-app 启动页与 iOS 启动屏图片均使用新标识重新制作。

## 使用规范

- 图标保持原始比例，不拉伸、不旋转、不重新上色；
- 横向主标识默认用于浅色背景；深色背景请使用 `breeze-logo-white.*`；
- 建议四周保留约「图标宽度 / 4」的留白；
- 站点标题、版权文案统一使用 `Breeze`（项目全称 `Spring Breeze Mall`）；
- 不再在产品界面、应用图标、启动页、favicon、默认配置中使用原 Lilishop 标识；
  历史 README 与上游仓库链接仅作为署名/来源保留。

## 字体

- 英文：`Bahnschrift`，回退 `Segoe UI` / `Arial`；
- 中文：`Microsoft YaHei`，回退 `PingFang SC` / `Noto Sans SC`。
