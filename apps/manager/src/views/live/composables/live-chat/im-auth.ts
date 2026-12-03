import TencentCloudChat from "@tencentcloud/chat";
import { resolveImConfigFromDetail } from "../use-live-setting";
import { genTestUserSig } from "../../utils/generate-test-user-sig";
import { errorMessage } from "./format-message";
import type { ImSessionCtx } from "./im-session-ctx";
import { ADMIN_IM_USER_ID } from "./types";
import type { LiveDetailLike } from "./types";

export type ResolvedImCredentials =
  | { ok: true; sdkAppId: number; userSig: string }
  | { ok: false; error: string };

/** 从直播间详情解析 SDKAppID 与 userSig（缺 sig 时用 secretKey 本地生成） */
export function resolveImCredentials(detail: LiveDetailLike): ResolvedImCredentials {
  const { sdkAppId, secretKey, userSig: detailUserSig } = resolveImConfigFromDetail(detail);
  if (!sdkAppId) {
    return { ok: false, error: "直播间详情缺少 IM SDK APPID" };
  }

  let userSig = detailUserSig;
  if (!userSig) {
    if (!secretKey) {
      return { ok: false, error: "直播间详情缺少 IM 登录凭证" };
    }
    userSig = genTestUserSig({
      SDKAppID: sdkAppId,
      secretKey,
      userID: ADMIN_IM_USER_ID,
    }).userSig;
  }

  return { ok: true, sdkAppId, userSig };
}

export function createImAuth(ctx: ImSessionCtx) {
  function waitForSdkReady(timeoutMs: number = 15000) {
    if (ctx.imReady.value) {
      return Promise.resolve(undefined);
    }
    return new Promise<void>((resolve, reject) => {
      function onReady() {
        clearTimeout(timer);
        ctx.chat.value?.off(TencentCloudChat.EVENT.SDK_READY, onReady);
        resolve();
      }

      const timer = setTimeout(() => {
        // 超时也必须摘掉临时监听，否则后续 SDK_READY 仍会打到已 reject 的 Promise
        ctx.chat.value?.off(TencentCloudChat.EVENT.SDK_READY, onReady);
        reject(new Error("IM SDK 就绪超时"));
      }, timeoutMs);

      ctx.chat.value?.on(TencentCloudChat.EVENT.SDK_READY, onReady);
    });
  }

  function loginChat(userSig: string) {
    if (!ctx.chat.value) {
      return Promise.reject(new Error("IM 实例不存在"));
    }
    if (ctx.flags.loginPromise) {
      return ctx.flags.loginPromise;
    }

    ctx.flags.loginPromise = ctx.chat.value
      .login({
        userID: ADMIN_IM_USER_ID,
        userSig,
      })
      .then((imResponse) => {
        if (imResponse.data.repeatLogin === true) {
          ctx.imReady.value = true;
        }
        return imResponse;
      })
      .catch((imError: unknown) => {
        ctx.initError.value = errorMessage(imError, "IM 登录失败");
        throw imError;
      })
      .finally(() => {
        ctx.flags.loginPromise = null;
      });

    return ctx.flags.loginPromise;
  }

  return { waitForSdkReady, loginChat };
}

export type ImAuth = ReturnType<typeof createImAuth>;
