/**
 * 视频楼层的样式模型与默认值（面板、预览、生成样式共用）。
 *
 * `ensureVideoItem` 负责给老数据补齐缺失字段——楼层数据是后端持久化的 JSON，
 * 新加的样式字段在老数据里不存在，读到时要能自动补默认值。
 */

/** 视频楼层的样式字段 */
export interface VideoStyle {
  bgType: "color" | "image";
  bgColorStart: string;
  bgColorEnd: string;
  bgGradientDir: "horizontal" | "vertical" | "skewLeft" | "skewRight";
  bgRadius: number;
  bottomBgColor: string;
  bgImage: string;
  margin: number;
  padding: number;
  borderShow: boolean;
  borderStyle: string;
  borderWidth: number;
  borderColor: string;
  shadowShow: boolean;
  shadowColor: string;
  shadowX: number;
  shadowY: number;
  shadowBlur: number;
  shadowSpread: number;
}

/** 视频楼层条目 */
export interface VideoItem {
  aspectRatio?: string;
  style?: Partial<VideoStyle>;
  [key: string]: unknown;
}

export const DEFAULT_VIDEO_STYLE: VideoStyle = {
  bgType: "color",
  bgColorStart: "#F5F5F5",
  bgColorEnd: "#F5F5F5",
  bgGradientDir: "horizontal",
  bgRadius: 0,
  bottomBgColor: "#F5F5F5",
  bgImage: "",
  margin: 0,
  padding: 0,
  borderShow: false,
  borderStyle: "solid",
  borderWidth: 1,
  borderColor: "#e5e5e5",
  shadowShow: false,
  shadowColor: "rgba(0,0,0,0.1)",
  shadowX: 0,
  shadowY: 0,
  shadowBlur: 10,
  shadowSpread: 0,
};

/** 宽高比 → 占位高度百分比（padding-top 撑高用） */
export const ASPECT_RATIO_MAP: Record<string, number> = {
  "16:9": 56.25,
  "4:3": 75,
  "1:1": 100,
};

/** 补齐老数据缺失字段（原地修改，返回同一个 item） */
export function ensureVideoItem(item: VideoItem): VideoItem {
  if (!item.aspectRatio) item.aspectRatio = "16:9";
  if (!item.style) {
    item.style = { ...DEFAULT_VIDEO_STYLE };
    return item;
  }
  const style = item.style as Record<string, unknown>;
  const defaults = DEFAULT_VIDEO_STYLE as unknown as Record<string, unknown>;
  for (const key of Object.keys(defaults)) {
    if (style[key] === undefined) {
      style[key] = defaults[key];
    }
  }
  return item;
}

/** 背景渐变（按方向生成 linear-gradient） */
export function getVideoGradient(style: Partial<VideoStyle>): string {
  const start = style.bgColorStart || "#F5F5F5";
  const end = style.bgColorEnd || start;
  const colors = `${start}, ${end}`;
  const dirMap: Record<string, string> = {
    horizontal: `linear-gradient(to right, ${colors})`,
    vertical: `linear-gradient(to bottom, ${colors})`,
    skewLeft: `linear-gradient(135deg, ${colors})`,
    skewRight: `linear-gradient(45deg, ${colors})`,
  };
  return dirMap[style.bgGradientDir || "horizontal"] || dirMap.horizontal;
}

/** 外层容器样式（外边距 / 内边距 / 底色） */
export function getVideoWrapperStyle(item: VideoItem): Record<string, string> {
  ensureVideoItem(item);
  const style = item.style as VideoStyle;
  return {
    margin: `${style.margin || 0}px`,
    padding: `${style.padding || 0}px`,
    background: style.bottomBgColor || "#F5F5F5",
    boxSizing: "border-box",
  };
}

/** 视频盒子样式（背景 / 圆角 / 边框 / 阴影） */
export function getVideoBoxStyle(item: VideoItem): Record<string, string> {
  ensureVideoItem(item);
  const style = item.style as VideoStyle;
  const box: Record<string, string> = {
    borderRadius: `${style.bgRadius || 0}px`,
    overflow: "hidden",
    position: "relative",
    width: "100%",
  };

  if (style.bgType === "image" && style.bgImage) {
    box.backgroundImage = `url(${style.bgImage})`;
    box.backgroundSize = "cover";
    box.backgroundPosition = "center";
  } else {
    box.background = getVideoGradient(style);
  }

  if (style.borderShow) {
    box.border = `${style.borderWidth || 1}px ${style.borderStyle || "solid"} ${
      style.borderColor || "#e5e5e5"
    }`;
  }

  if (style.shadowShow) {
    box.boxShadow = `${style.shadowX || 0}px ${style.shadowY || 0}px ${
      style.shadowBlur || 10
    }px ${style.shadowSpread || 0}px ${style.shadowColor || "rgba(0,0,0,0.1)"}`;
  }

  return box;
}

/** 宽高比 → padding-top 百分比（默认 16:9） */
export function getAspectPadding(ratio?: string): number {
  return (ratio && ASPECT_RATIO_MAP[ratio]) || ASPECT_RATIO_MAP["16:9"];
}
