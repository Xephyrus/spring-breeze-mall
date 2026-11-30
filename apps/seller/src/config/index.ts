/**
 * 站点静态配置（标题、备案、地图 Key、端口等）。
 *
 * 地图 Key 由 `public/config.js` 运行时注入到 `window.BASE.MAP`，
 * 不写进源码，避免随仓库泄露。
 */

/** 公司信息 */
export interface CompanyInfo {
  href: string;
  name: string;
}

/** 注入的地图配置（`public/config.js`） */
interface InjectedMapConfig {
  aMapSecurityJsCode?: string;
  aMapKey?: string;
  tMapKey?: string;
}

export interface SellerConfig {
  title: string;
  icpCard: string;
  company: CompanyInfo;
  icpMessage: string;
  aMapSecurityJsCode: string;
  aMapKey: string;
  tMapKey: string;
  website: string;
  aMapSwitch: boolean;
  enableCDN: boolean;
  port: number;
  inputMaxLength: string;
  mainColor: string;
  setting: {
    isUseTabsRouter: boolean;
  };
}

const mapConfig: InjectedMapConfig =
  (typeof window !== "undefined" && window.BASE?.MAP) || {};

const config: SellerConfig = {
  title: "lilishop", // 配置显示在浏览器标签的 title
  icpCard: "", // icp 证
  company: {
    href: "https://pickmall.cn",
    name: "北京宏业汇成科技有限公司",
  },
  icpMessage: "京ICP备20009696号-1",
  /**
   * 高德地图：`public/config.js` 的 BASE.MAP 里配置
   * 2021-12-02 之后申请的 Key 必须同时配安全密钥 jscode
   */
  aMapSecurityJsCode: mapConfig.aMapSecurityJsCode || "",
  aMapKey: mapConfig.aMapKey || "",
  /**
   * 腾讯位置服务 JavaScript API GL，用于上门服务电子围栏
   * 与后端 lili.lbs.key 同一把 Key，控制台需开通 JavaScript API GL
   */
  tMapKey: mapConfig.tMapKey || "",
  website: "https://www.pickmall.cn",
  aMapSwitch: false, // 是否开启高德定位
  enableCDN: true, // 生产环境是否启用 cdn 加载 vue 等 js
  port: 10002, // 端口
  inputMaxLength: "140", // 全局输入框默认最大输入长度
  /** 如需更换主题请修改此处以及 styles/theme.scss */
  mainColor: "#ff5c47",
  setting: {
    // 商家后台固定关闭多标签页内嵌模式，详情使用新页面展示。
    isUseTabsRouter: false,
  },
};

export const {
  title,
  icpCard,
  company,
  icpMessage,
  aMapSecurityJsCode,
  aMapKey,
  tMapKey,
  website,
  aMapSwitch,
  enableCDN,
  port,
  inputMaxLength,
  mainColor,
  setting,
} = config;

export default config;
