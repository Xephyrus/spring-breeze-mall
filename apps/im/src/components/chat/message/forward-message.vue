<template>
  <div>
    <div class="forward-message" @click="catForwardRecords">
      <div class="title">{{ title }}</div>
      <div v-for="(record, index) in records" :key="index" class="lists">
        <p>
          <span>{{ record.nickname }}：</span>
          <span>{{ record.text }}</span>
        </p>
      </div>
      <div class="footer">
        <span>转发：聊天会话记录 ({{ num }}条)</span>
      </div>
    </div>

    <!-- 会话记录查看器 -->
    <talk-forward-record ref="forwardRecordsRef" />
  </div>
</template>
<script setup lang="ts">
import { ref } from "vue";
import type { PropType } from "vue";
import TalkForwardRecord from "@/components/chat/talk-forward-record.vue";
import type { ForwardPayload } from "@/types/vo";

defineOptions({ name: "ForwardMessage" });

type ForwardRecordItem = {
  nickname: string;
  text: string;
};

const props = defineProps({
  forward: {
    type: Object as PropType<ForwardPayload>,
    required: true,
  },
  recordId: {
    type: [Number, String],
    required: true,
    default: 0,
  },
});

const forwardRecordsRef = ref<{ open: (id: number) => void } | null>(null);

const title = ref("");

const records = ref<ForwardRecordItem[]>([]);

const num = ref(0);

function catForwardRecords() {
  forwardRecordsRef.value?.open(Number(props.recordId));
}

function getForwardTitle(list: ForwardRecordItem[]) {
  const names = [...new Set(list.map((v) => v.nickname))].filter(Boolean);
  return names.join("、") + "的会话记录";
}

num.value = Number(props.forward.num ?? 0);
records.value = (props.forward.list ?? []).map((row) => ({
  nickname: row.nickname ?? "",
  text: row.text ?? "",
}));
title.value = getForwardTitle(records.value);
</script>
<style lang="scss" scoped>
/* 会话记录消息 */
.forward-message {
  width: 250px;
  min-height: 95px;
  max-height: 150px;
  border-radius: 3px;
  background-color: white;
  padding: 3px 10px;
  cursor: pointer;
  box-shadow: 0 0 5px 0px #e8e4e4;
  text-align: left;
  user-select: none;

  .title {
    height: 30px;
    line-height: 30px;
    font-size: 14px;
    color: #565353;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-weight: 400;
  }

  .lists p {
    height: 18px;
    line-height: 18px;
    font-size: 10px;
    color: #aaa9a9;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-weight: 100;
  }

  .footer {
    height: 32px;
    line-height: 35px;
    color: #858282;
    border-top: 1px solid #f1ebeb;
    font-size: 12px;
    margin-top: 12px;
    font-weight: 300;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &:hover {
    box-shadow: 0 0 5px 0px #cac6c6;
  }
}
</style>
