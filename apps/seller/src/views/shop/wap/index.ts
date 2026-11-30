/**
 * WAP 装修入口组件映射（当前只有主装修页）。
 */
import type { Component } from "vue";
import index from "./index.vue";

const templates: Record<string, Component> = {
  index,
};

export default templates;
