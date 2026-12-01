<template>
  <div class="content-goods-publish">
    <div class="success" style="text-align: left">
      <h1>恭喜您，商品发布成功!</h1>
      <div class="operation">
        <h3>您还可以：</h3>
        <div>
          1、继续
          <a @click="gotoBack">发布商品</a>
        </div>
        <div>
          2、进入卖家中心，管理
          <a @click="gotoGoodsList">商品列表</a>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup lang="ts">
import { useRouter } from "vue-router";

const router = useRouter();

// 跳转商品列表
function gotoGoodsList(): void {
  router.push({ name: "goods" });
}

// 刷新页面
function gotoBack(): void {
  // router.go 必须传步数：-1 等价于浏览器后退
  router.go(-1);
}
</script>
<style lang="scss" scoped>
@import "./add-goods.scss";

.success {
  a {
    color: #409eff;
    cursor: pointer;
    text-decoration: none;

    &:hover {
      color: #66b1ff;
    }
  }
}
</style>