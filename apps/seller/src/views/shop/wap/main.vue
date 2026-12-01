<template>
  <div class="box">
    <!-- 顶部栏 -->
    <navbar @selected="selected" :pagetype="pagetype" />

    <component :is="layout[name]"></component>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import layout from "./index"; // 装修模块
import navbar from "./navbar.vue";

const route = useRoute();

const name = ref("index"); // 装修的页面
const pagetype = ref("INDEX");

onMounted(() => {
  const raw = route.query.pagetype;
  pagetype.value = (Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "")) || "INDEX";
});

function selected(val: string): void {
  // 顶部栏点击切换
  name.value = val;
}
</script>
<style scoped lang="scss">
.box {
  height: 100vh;
  width: 100%;
  margin: 0;
  padding: 0 20px;
  background: #f5f7fa;
  overflow: hidden;
  box-sizing: border-box;
}
</style>
