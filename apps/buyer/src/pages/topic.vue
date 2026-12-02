<template>
  <div v-if="pageData">
    <Index :page-data="pageData" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import Index from './index.vue'
import { getTopicData } from '@/api/index'
import { asObject, asPage, asArray, asVo, asDict } from "@/types/vo/common";

const route = useRoute()

const pageData = ref("")

async function init(id: string | number) {
  const res = await getTopicData(id)
  if (res.success) {
    // 直接复用首页就行
    const page = asDict(res.result).pageData
    if (page) {
      pageData.value = JSON.parse(String(page))
    }
  }
}

onMounted(() => {
  // 接收id进行查询
  init(String(route.query.id ?? ""))
})
</script>

<style lang="scss" scoped></style>
