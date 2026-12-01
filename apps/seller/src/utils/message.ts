import { ElMessage, ElMessageBox } from "element-plus";
import type { App } from "vue";

/** 提示内容：字符串或带 content 的对象（兼容 view-design 的写法） */
type MessageContent = string | { content?: string } | null | undefined;

/** 兼容 view-design 的 Message 弹窗选项 */
export interface NoticeOptions {
  type?: "success" | "info" | "warning" | "error";
  /** Modal.confirm 期间显示按钮 loading（Element Plus 支持） */
  loading?: boolean;
  content?: string;
  desc?: string;
  title?: string;
  okText?: string;
  cancelText?: string;
  onOk?: () => void | Promise<void>;
  onCancel?: () => void;
}

/**
 * 兼容原 view-design Message API，便于业务页渐进迁移。
 */
export const Message = {
  success(content: MessageContent) {
    return ElMessage.success(normalize(content));
  },
  error(content: MessageContent) {
    return ElMessage.error(normalize(content));
  },
  warning(content: MessageContent) {
    return ElMessage.warning(normalize(content));
  },
  info(content: MessageContent) {
    return ElMessage.info(normalize(content));
  },
};

export const Notice = {
  open(options: NoticeOptions = {}) {
    const fn = (options.type && Message[options.type]) || Message.info;
    return fn(options.desc || options.title || "");
  },
  info(options?: NoticeOptions) {
    return Message.info(options?.desc || options?.title || "");
  },
  success(options?: NoticeOptions) {
    return Message.success(options?.desc || options?.title || "");
  },
  warning(options?: NoticeOptions) {
    return Message.warning(options?.desc || options?.title || "");
  },
  error(options?: NoticeOptions) {
    return Message.error(options?.desc || options?.title || "");
  },
};

export const Modal = {
  confirm(options: NoticeOptions = {}) {
    const content = options.content || options.title || "确认操作？";
    return ElMessageBox.confirm(content, options.title || "提示", {
      confirmButtonText: options.okText || "确定",
      cancelButtonText: options.cancelText || "取消",
      type: options.type || "warning",
    })
      .then(() => {
        if (typeof options.onOk === "function") {
          return options.onOk();
        }
      })
      .catch(() => {
        if (typeof options.onCancel === "function") {
          options.onCancel();
        }
      });
  },
  warning(options: NoticeOptions = {}) {
    const content = options.content || options.title || "";
    return ElMessageBox.alert(content, options.title || "提示", {
      confirmButtonText: options.okText || "确定",
      type: "warning",
    }).then(() => {
      if (typeof options.onOk === "function") {
        return options.onOk();
      }
    });
  },
  remove() {
    ElMessageBox.close();
  },
};

/** 把各种入参收敛成字符串（非字符串对象取 content 字段） */
function normalize(content: MessageContent): string {
  if (typeof content === "string") return content;
  if (content && typeof content === "object" && content.content) return content.content;
  return String(content ?? "");
}

/** 注册 `$Message` / `$Modal` / `$Notice` 全局属性（老页面还在用） */
export function setupLegacyMessage(app: App): void {
  app.config.globalProperties.$Message = Message;
  app.config.globalProperties.$Modal = Modal;
  app.config.globalProperties.$Notice = Notice;
}
