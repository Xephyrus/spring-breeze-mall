/**
 * Vue / Element Plus 类型补齐（strictTemplates 下必需）。
 * 对齐 apps/manager/src/types/vue-augment.d.ts 的思路。
 */
import type { Directive } from "vue";
import type { LooseArray, LooseValue } from "./loose";

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: LooseValue;
    type?: string;
    width?: string | number;
    height?: string | number;
    id?: string;
    /** 历史模板里常见的原生 onerror 绑定 */
    onerror?: LooseValue;
  }
  interface ImgHTMLAttributes {
    onerror?: LooseValue;
  }
  interface AudioHTMLAttributes {
    type?: string;
  }
  interface SVGAttributes {
    "xlink:href"?: string;
    onerror?: LooseValue;
  }
}

declare module "vue" {
  interface ComponentCustomProperties {
    /** plugins/filters.ts */
    $filters: {
      unitPrice: typeof import("@spring-breeze/shared/money").unitPrice;
    };
    /** core/global-component.ts */
    $legacyIcon: typeof import("@/core/legacy-icon-map").resolveLegacyIcon;
    /** packages/shared sanitizeHtml（若已挂载） */
    $sanitizeHtml?: typeof import("@spring-breeze/shared").sanitizeHtml;
    /** main.ts 挂载的跳转助手（模板里直接调用） */
    linkToGoods: (goodsId: LooseValue, skuId: LooseValue) => void;
    linkToStore: (storeId: LooseValue) => void;
    linkToOrders: (sn: LooseValue) => void;
    /** 历史全局挂载（plugins / mixin），模板与 getCurrentInstance().proxy 仍会用到 */
    $contacts: LooseValue;
    $user: LooseValue;
    $contextmenu: LooseValue;
    $notify: LooseValue;
  }

  interface GlobalDirectives {
    /** core/directives.ts — 模板里写 v-outside / v-focus */
    vOutside: Directive;
    vFocus: Directive;
    vPaste: Directive;
    vDrag: Directive;
  }

  interface ComponentCustomProps {
    title?: string;
    width?: string | number;
    height?: string | number;
    id?: string;
    type?: LooseValue;
    modelValue?: LooseValue;
    "onUpdate:modelValue"?: (...args: LooseArray) => void;
    onClick?: (...args: LooseArray) => void;
    onDblclick?: (...args: LooseArray) => void;
    onMouseenter?: (...args: LooseArray) => void;
    onMouseleave?: (...args: LooseArray) => void;
    onContextmenu?: (...args: LooseArray) => void;
    onKeyup?: (...args: LooseArray) => void;
    onKeydown?: (...args: LooseArray) => void;
    onChange?: (...args: LooseArray) => void;
    onChangeTalk?: (...args: LooseArray) => void;
    onSendMessage?: (...args: LooseArray) => void;
    onCloseTalk?: (...args: LooseArray) => void;
    "onClose-talk"?: (...args: LooseArray) => void;
    onEvent?: (...args: LooseArray) => void;
    onSubmit?: (...args: LooseArray) => void;
    onEnd?: (...args: LooseArray) => void;
    animation?: number;
    ghostClass?: string;
    disabled?: boolean;
  }

  interface GlobalComponents {
    "legacy-el-icon": (typeof import("@/components/global/legacy-el-icon.vue"))["default"];
    LegacyElIcon: (typeof import("@/components/global/legacy-el-icon.vue"))["default"];
    Empty: (typeof import("@/components/global/empty.vue"))["default"];
    Loading: (typeof import("@/components/global/loading.vue"))["default"];
    SvgIcon: (typeof import("@/components/svg-icon/index.vue"))["default"];
    Face: (typeof import("@/components/face.vue"))["default"];
    FaceNull: (typeof import("@/components/face-null.vue"))["default"];
    face: (typeof import("@/components/face.vue"))["default"];
    "face-null": (typeof import("@/components/face-null.vue"))["default"];
    /** main.ts 注册的虚拟滚动 */
    RecycleScroller: LooseValue;

    /** core/global-component.ts 按 name 注册的消息气泡（Pascal + kebab） */
    AudioMessage: (typeof import("@/components/chat/message/audio-message.vue"))["default"];
    "audio-message": (typeof import("@/components/chat/message/audio-message.vue"))["default"];
    CodeMessage: (typeof import("@/components/chat/message/code-message.vue"))["default"];
    "code-message": (typeof import("@/components/chat/message/code-message.vue"))["default"];
    ForwardMessage: (typeof import("@/components/chat/message/forward-message.vue"))["default"];
    "forward-message": (typeof import("@/components/chat/message/forward-message.vue"))["default"];
    ImageMessage: (typeof import("@/components/chat/message/image-message.vue"))["default"];
    "image-message": (typeof import("@/components/chat/message/image-message.vue"))["default"];
    TextMessage: (typeof import("@/components/chat/message/text-message.vue"))["default"];
    "text-message": (typeof import("@/components/chat/message/text-message.vue"))["default"];
    VideoMessage: (typeof import("@/components/chat/message/video-message.vue"))["default"];
    "video-message": (typeof import("@/components/chat/message/video-message.vue"))["default"];
    VoiceMessage: (typeof import("@/components/chat/message/voice-message.vue"))["default"];
    "voice-message": (typeof import("@/components/chat/message/voice-message.vue"))["default"];
    SystemTextMessage: (typeof import("@/components/chat/message/system-text-message.vue"))["default"];
    "system-text-message": (typeof import("@/components/chat/message/system-text-message.vue"))["default"];
    FileMessage: (typeof import("@/components/chat/message/file-message.vue"))["default"];
    "file-message": (typeof import("@/components/chat/message/file-message.vue"))["default"];
    InviteMessage: (typeof import("@/components/chat/message/invite-message.vue"))["default"];
    "invite-message": (typeof import("@/components/chat/message/invite-message.vue"))["default"];
    RevokeMessage: (typeof import("@/components/chat/message/revoke-message.vue"))["default"];
    "revoke-message": (typeof import("@/components/chat/message/revoke-message.vue"))["default"];
    VisitCardMessage: (typeof import("@/components/chat/message/visit-card-message.vue"))["default"];
    "visit-card-message": (typeof import("@/components/chat/message/visit-card-message.vue"))["default"];
    ReplyMessage: (typeof import("@/components/chat/message/reply-message.vue"))["default"];
    "reply-message": (typeof import("@/components/chat/message/reply-message.vue"))["default"];
    VoteMessage: (typeof import("@/components/chat/message/vote-message.vue"))["default"];
    "vote-message": (typeof import("@/components/chat/message/vote-message.vue"))["default"];
    LoginMessage: (typeof import("@/components/chat/message/login-message.vue"))["default"];
    "login-message": (typeof import("@/components/chat/message/login-message.vue"))["default"];
  }
}

declare module "prismjs";
