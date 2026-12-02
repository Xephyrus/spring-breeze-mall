/**
 * Vue / Element Plus 类型补齐（strictTemplates 下必需）。
 *
 * 原则：只补「框架类型里确实缺的」，且给出真实类型 —— 不用 `any` 糊。
 * 对齐 apps/manager、apps/seller、apps/buyer 的同一套约定。
 */
import type { Directive } from "vue";
import { ElNotification } from "element-plus";

/** `data-*` / `aria-*` 允许的取值（浏览器会把它们转成字符串） */
type AttributeValue = string | number | boolean | null | undefined;

/** 图片/媒体加载失败：原生 error 事件 */
type MediaErrorHandler = ((e: Event) => void) | string;

declare module "@vue/runtime-dom" {
  interface HTMLAttributes {
    [key: `data-${string}`]: AttributeValue;
    type?: string;
    width?: string | number;
    height?: string | number;
    id?: string;
    /** 历史模板里常见的原生 onerror 绑定 */
    onerror?: MediaErrorHandler;
  }
  interface ImgHTMLAttributes {
    onerror?: MediaErrorHandler;
  }
  interface AudioHTMLAttributes {
    type?: string;
  }
  interface SVGAttributes {
    "xlink:href"?: string;
    onerror?: MediaErrorHandler;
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
    linkToGoods: (goodsId: string, skuId: string) => void;
    linkToStore: (storeId: string) => void;
    linkToOrders: (sn: string) => void;
    /** plugins/message.ts：ElNotification 本体 */
    $notify: typeof ElNotification;
    /** components/user/user-card：挂载用户名片弹窗 */
    $user: (
      userId: string | number,
      options?: { editRemarkCallbak?: (data: unknown) => void },
    ) => void;
    /**
     * 联系人选择器（多选转发用）。
     *
     * 注意：全仓**没有找到它的注册点**（plugins 与 core 都没有 globalProperties.$contacts），
     * 这里如实标成可选；调用处必须先判空，否则运行时会抛 TypeError。
     */
    $contacts?: (options: { confirm: (data: unknown) => void }) => void;
    /** plugins/contextmenu.ts：右键菜单 */
    $contextmenu: (
      options:
        | import("@/plugins/contextmenu").ContextmenuOptions
        | import("@/plugins/contextmenu").ContextmenuItem[],
    ) => void;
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
    type?: string | number;
    /** v-model 的值：具体类型由各组件自己声明，这里只兜「未知」 */
    modelValue?: unknown;
    /** vuedraggable 透传 */
    animation?: number;
    ghostClass?: string;
    disabled?: boolean;

    // ---- 原生 DOM 事件（透传到组件根元素，运行时有效；给出真实 Event 子类型）----
    onClick?: (e: MouseEvent) => void;
    onDblclick?: (e: MouseEvent) => void;
    onMouseenter?: (e: MouseEvent) => void;
    onMouseleave?: (e: MouseEvent) => void;
    onContextmenu?: (e: MouseEvent) => void;
    onKeyup?: (e: KeyboardEvent) => void;
    onKeydown?: (e: KeyboardEvent) => void;
    onFocusout?: (e: FocusEvent) => void;
    onSubmit?: (e: Event) => void;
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
    /** main.ts 注册的虚拟滚动（vue-virtual-scroller） */
    RecycleScroller: (typeof import("vue-virtual-scroller"))["RecycleScroller"];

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

export {};
