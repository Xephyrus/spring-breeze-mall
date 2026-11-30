import type { App } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";

function normalize(content: unknown): string {
  if (typeof content === "string") return content;
  if (content && typeof content === "object" && "content" in content) {
    return String((content as { content?: unknown }).content ?? "");
  }
  return String(content ?? "");
}

/**
 * 兼容原 view-design Message API，便于业务页渐进迁移
 */
export const Message = {
  success(content: unknown) {
    return ElMessage.success(normalize(content));
  },
  error(content: unknown) {
    return ElMessage.error(normalize(content));
  },
  warning(content: unknown) {
    return ElMessage.warning(normalize(content));
  },
  info(content: unknown) {
    return ElMessage.info(normalize(content));
  },
};

export type NoticeOptions = {
  type?: keyof typeof Message;
  desc?: string;
  title?: string;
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

export type ConfirmOptions = {
  title?: string;
  content?: string;
  okText?: string;
  cancelText?: string;
  type?: "success" | "info" | "warning" | "error";
  onOk?: () => void | Promise<unknown>;
  onCancel?: () => void;
};

export const Modal = {
  confirm(options: ConfirmOptions = {}) {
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
  warning(options: ConfirmOptions = {}) {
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

export function setupLegacyMessage(app: App) {
  app.config.globalProperties.$Message = Message;
  app.config.globalProperties.$Modal = Modal;
  app.config.globalProperties.$Notice = Notice;
}
