export interface AppConfig {
  title: string;
  icpCard: string;
  company: {
    href: string;
    name: string;
  };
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

/** `public/config.js` 运行时注入的地图 Key（部署环境填写） */
const mapConfig = (typeof window !== "undefined" ? window.BASE?.MAP : undefined) ?? {};

const config: AppConfig = {
  title: "lilishop",
  icpCard: "",
  company: {
    href: "https://pickmall.cn",
    name: "北京宏业汇成科技有限公司",
  },
  icpMessage: "京ICP备20009696号-1",
  /**
   * 地图 Key 不再硬编码在源码里（会随仓库泄露）。
   * 统一由 `public/config.js` 的 `BASE.MAP` 在运行时注入。
   */
  aMapSecurityJsCode: mapConfig.aMapSecurityJsCode ?? "",
  aMapKey: mapConfig.aMapKey ?? "",
  tMapKey: mapConfig.tMapKey ?? "",
  website: "https://www.pickmall.cn",
  aMapSwitch: false,
  enableCDN: true,
  port: 10002,
  inputMaxLength: "140",
  mainColor: "#ff5c47",
  setting: {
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
