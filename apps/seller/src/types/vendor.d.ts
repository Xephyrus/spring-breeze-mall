/**
 * 浏览器厂商前缀 API 与站点配置的类型补齐。
 *
 * 全屏 API 在旧浏览器里带 moz/webkit/ms 前缀，TS 标准库没有这些成员，
 * 这里按「可选成员」补齐，业务代码用 `if (document.webkitCancelFullScreen)` 判断即可。
 */

declare global {
  interface Document {
    mozCancelFullScreen?: () => void;
    webkitCancelFullScreen?: () => void;
    msExitFullscreen?: () => void;
    mozFullScreenElement?: Element | null;
    webkitFullscreenElement?: Element | null;
    /** 旧 spec：布尔值 */
    fullScreen?: boolean;
    mozFullScreen?: boolean;
    webkitIsFullScreen?: boolean;
  }

  interface HTMLElement {
    mozRequestFullScreen?: () => void;
    webkitRequestFullScreen?: () => void;
    msRequestFullscreen?: () => void;
  }
}

export {};
