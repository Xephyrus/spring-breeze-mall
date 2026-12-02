<template>
  <div class="msg-detail-page">
    <UserCenterLayout title="消息详情">
      <div v-if="detail.id" class="msg-detail">
        <div class="msg-detail-head">
          <h2>{{ detail.title || "站内消息" }}</h2>
          <p>{{ detail.createTime }}</p>
        </div>
        <div class="msg-detail-content">{{ detail.content || "暂无内容" }}</div>
        <div class="msg-detail-actions">
          <el-button @click="goBack">返回</el-button>
          <el-button v-if="detail.status !== 'ALREADY_REMOVE'" type="danger" @click="removeMessage">
            删除
          </el-button>
        </div>
      </div>
      <div v-else-if="loaded">
        <empty _Title="消息不存在或已失效" />
        <div class="msg-detail-actions is-empty">
          <el-button @click="goBack">返回消息列表</el-button>
        </div>
      </div>
    </UserCenterLayout>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Message, Modal } from "@/utils/message";
import { delMemberMsg, getMemberMessage, readMemberMsg } from "@/api/member.js";
import { refreshUnreadMessage } from "@/utils/unread-message";
import { asVo } from "@/types/vo/common";
import type { MemberMessage } from "@/types/vo/common";

defineOptions({ name: "msg-detail" });

const route = useRoute();

const router = useRouter();

const CACHE_KEY = "buyer-member-message";

const detail = ref<MemberMessage>({});

const loaded = ref(false);

function loadDetail() {
  const id = String(route.query.id ?? "");
  if (!id) {
    loaded.value = true;
    return;
  }
  const cached = readCache(id);
  if (cached) detail.value = cached;
  getMemberMessage(id)
    .then((res) => {
      const result = asVo<MemberMessage>(res.result);
      if (res && res.success && res.result && result.id) {
        detail.value = result;
        sessionStorage.setItem(CACHE_KEY, JSON.stringify(result));
      }
    })
    .catch((err) => {
      console.warn("获取消息详情失败", err);
    })
    .finally(() => {
      loaded.value = true;
      markRead();
    });
}

function readCache(id: string): MemberMessage | null {
  try {
    const raw = sessionStorage.getItem(CACHE_KEY);
    if (!raw) return null;
    const message = asVo<MemberMessage>(JSON.parse(raw));
    return message && String(message.id) === String(id) ? message : null;
  } catch (e) {
    return null;
  }
}

function markRead() {
  if (!detail.value.id || detail.value.status !== "UN_READY") return;
  readMemberMsg(detail.value.id)
    .then((res) => {
      if (res && res.success) {
        detail.value.status = "ALREADY_READY";
        refreshUnreadMessage();
      }
    })
    .catch(() => {
      // 标记已读为尽力而为操作，失败可忽略
    });
}

function goBack() {
  router.push({ name: "msg-list" });
}

function removeMessage() {
  const id = detail.value.id;
  if (!id) return;
  Modal.confirm({
    title: "确认删除",
    content: "确认要删除此消息?",
    loading: true,
    onOk: () =>
      delMemberMsg(id).then((res) => {
        if (res.success) {
          Message.success("消息已成功放入回收站");
          refreshUnreadMessage();
          goBack();
        }
      }),
  });
}

onMounted(() => {
  loadDetail();
});
</script>

<style lang="scss" scoped>
.msg-detail-head {
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;

  h2 {
    margin: 0;
    color: #171a26;
    font-size: 18px;
    font-weight: 600;
    line-height: 1.5;
  }

  p {
    margin: 8px 0 0;
    color: #999;
    font-size: 14px;
    line-height: 22px;
  }
}

.msg-detail-content {
  padding: 20px 0 8px;
  color: #333;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-all;
}

.msg-detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;

  &.is-empty {
    justify-content: center;
  }
}
</style>
