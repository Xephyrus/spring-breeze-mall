/**
 * 图片魔方各布局预览共用的样式字段。
 *
 * 面板写入的样式字段是「设计稿单位」（750 宽），预览按一半像素呈现；
 * 老数据没有这些字段时返回空对象，保持原样。
 */

/** 图片魔方的样式字段（都可能缺失：老数据没有） */
export interface CubeResStyle {
  paddingTop?: number;
  paddingBottom?: number;
  paddingX?: number;
  pageGap?: number;
  borderRadius?: number;
  imgRadius?: number;
  contentGap?: number;
  bgColor1?: string;
  bgColor2?: string;
  [key: string]: unknown;
}

/** 设计稿单位（750）→ 预览像素（375） */
function px(v: unknown): string {
  return `${(Number(v) || 0) / 2}px`;
}

/** 外层容器：内边距、背景（单色或渐变）、圆角、楼间距 */
export function cubeWrapperStyle(res?: CubeResStyle | null): Record<string, string> {
  if (!res || res.paddingTop === undefined) return {};
  const bg =
    !res.bgColor2 || res.bgColor1 === res.bgColor2
      ? res.bgColor1
      : `linear-gradient(180deg, ${res.bgColor1}, ${res.bgColor2})`;
  return {
    padding: `${px(res.paddingTop)} ${px(res.paddingX)} ${px(res.paddingBottom)}`,
    background: bg || "",
    borderRadius: px(res.borderRadius),
    marginBottom: px(res.pageGap),
    overflow: Number(res.borderRadius) > 0 ? "hidden" : "visible",
  };
}

/** 图片圆角 */
export function cubeImgStyle(res?: CubeResStyle | null): Record<string, string> {
  if (!res || res.imgRadius === undefined) return {};
  return { borderRadius: px(res.imgRadius), overflow: "hidden" };
}

/** 子项间距 */
export function cubeGapStyle(res?: CubeResStyle | null): Record<string, string> {
  if (!res || res.contentGap === undefined) return {};
  return { gap: px(res.contentGap) };
}
