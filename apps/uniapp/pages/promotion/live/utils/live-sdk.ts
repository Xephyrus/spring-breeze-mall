/** 直播 IM SDK AppId 解析（纯函数，便于单测） */
export function resolveSdkAppId(setting?: { imSdkAppid?: string | number } | null): number {
  if (!setting?.imSdkAppid) return 0
  const id = Number(setting.imSdkAppid)
  return Number.isNaN(id) ? 0 : id
}
