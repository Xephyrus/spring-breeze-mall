import { beforeEach, describe, expect, it, vi } from "vitest";
import { ref } from "vue";
import { useChatScroll } from "./scroll";
import type { ChatMessage } from "./types";

/**
 * 滚动行为的单测。jsdom 不做真实布局，所以直接把容器的 scrollTop/scrollHeight/clientHeight
 * 定义成可读写的值，再调 onScroll 触发判定。
 */
describe("useChatScroll", () => {
  beforeEach(() => {
    vi.stubGlobal("requestAnimationFrame", (cb: FrameRequestCallback) => {
      cb(0);
      return 1;
    });
  });

  function mount(el: HTMLElement, scrollTop: number, scrollHeight: number, clientHeight: number) {
    Object.defineProperty(el, "scrollTop", { value: scrollTop, writable: true });
    Object.defineProperty(el, "scrollHeight", { value: scrollHeight, writable: true });
    Object.defineProperty(el, "clientHeight", { value: clientHeight, writable: true });
  }

  it("距底 10px 以内算在底部", () => {
    const messageList = ref<ChatMessage[]>([]);
    const scroll = useChatScroll(messageList);
    const el = document.createElement("div");
    mount(el, 90, 500, 410); // 90+410 = 500，正好贴底
    scroll.chatListRef.value = el;

    scroll.onScroll();

    expect(scroll.isAtBottom.value).toBe(true);
  });

  it("距底超过 10px 算离开底部，回到底部时清未读", () => {
    const messageList = ref<ChatMessage[]>([]);
    const scroll = useChatScroll(messageList);
    const el = document.createElement("div");
    scroll.chatListRef.value = el;

    mount(el, 0, 500, 400); // 差 100px
    scroll.onScroll();
    expect(scroll.isAtBottom.value).toBe(false);

    scroll.unreadCount.value = 5;
    mount(el, 100, 500, 400); // 贴底
    scroll.onScroll();
    expect(scroll.isAtBottom.value).toBe(true);
    expect(scroll.unreadCount.value).toBe(0);
  });

  it("容器还没挂载时 onScroll 不抛异常", () => {
    const messageList = ref<ChatMessage[]>([]);
    const scroll = useChatScroll(messageList);

    expect(() => scroll.onScroll()).not.toThrow();
    expect(scroll.isAtBottom.value).toBe(true);
  });

  it("scrollToBottomAndClearUnread 清零未读并置为贴底", () => {
    const messageList = ref<ChatMessage[]>([]);
    const scroll = useChatScroll(messageList);
    scroll.unreadCount.value = 3;

    scroll.scrollToBottomAndClearUnread();

    expect(scroll.unreadCount.value).toBe(0);
    expect(scroll.isAtBottom.value).toBe(true);
  });

  it("resetScrollState 清未读并恢复贴底（供重新 init）", () => {
    const messageList = ref<ChatMessage[]>([]);
    const scroll = useChatScroll(messageList);
    const el = document.createElement("div");
    mount(el, 0, 500, 400);
    scroll.chatListRef.value = el;
    scroll.onScroll();
    scroll.unreadCount.value = 4;
    expect(scroll.isAtBottom.value).toBe(false);

    scroll.resetScrollState();

    expect(scroll.unreadCount.value).toBe(0);
    expect(scroll.isAtBottom.value).toBe(true);
  });

  it("force=false 且不在底部时不滚动（不抛异常即可）", () => {
    const messageList = ref<ChatMessage[]>([]);
    const scroll = useChatScroll(messageList);
    const el = document.createElement("div");
    mount(el, 0, 500, 400);
    scroll.chatListRef.value = el;
    scroll.onScroll();

    expect(() => scroll.scrollToBottom()).not.toThrow();
    expect(scroll.isAtBottom.value).toBe(false);
  });
});
