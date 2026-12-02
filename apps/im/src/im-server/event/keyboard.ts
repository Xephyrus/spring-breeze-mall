import Base, { type SocketResource } from "./base";
import { useNotifyStore } from "@/stores/notify";

/** 键盘输入（正在输入）事件 */
export default class Keyboard extends Base {
  resource: SocketResource;

  constructor(resource: SocketResource) {
    super();
    this.resource = resource;
  }

  handle(): boolean {
    const params = this.getTalkParams();

    // 当前没有打开会话
    if (params.indexName === null) {
      return false;
    }

    // 只在私聊里提示「正在输入」
    if (params.talkType !== 1) {
      return false;
    }

    // 消息必须来自当前对话对象
    // eslint-disable-next-line eqeqeq -- 前后端 id 类型不一致（string vs number），需宽松比较
    if (params.receiverId != Number(this.resource.senderId)) {
      return false;
    }

    useNotifyStore().UPDATE_KEYBOARD_EVENT();
    return true;
  }
}
