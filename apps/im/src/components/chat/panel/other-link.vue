<template>
  <el-tabs :model-value="activeName"
       @update:model-value="(v) => (activeName = String(v ?? ''))" @tab-click="handleClick" :stretch=true>
    <el-tab-pane :label="toUser.storeFlag ? '正在咨询' : '他的足迹'" name="history">
      <div>
        <!-- GoodsLink 只负责展示商品，不 emit 事件（发送消息由 FootPrint 触发） -->
        <GoodsLink :goodsDetail="goodsDetail" v-if="toUser.userId === goodsDetail.storeId" />
        <FootPrint :list="footPrintList" @loadMore="loadMoreFootPrint()" :orderList="orderPrintList"
          @sendMessage="submitSendMessage" />
      </div>
    </el-tab-pane>
    <el-tab-pane label="店铺信息" name="UserInfo" v-if="toUser.storeFlag">
      <div v-if="toUser.storeFlag">
        <StoreDetail :storeInfo="storeInfo" />
      </div>
    </el-tab-pane>
  </el-tabs>
</template>

<script setup lang="ts">
import type { LooseValue } from "@/types/loose";
import { computed, nextTick, onMounted, reactive, ref, watch } from "vue";
import { useRoute } from "vue-router";
import {
  ServeGetStoreDetail,
  ServeGetFootPrint,
  ServeGetOrderPrint,
  ServeGetGoodsDetail,
  ServeStoreGetFootPrint,
  ServeStoreGetOrderPrint,
} from "@/api/user";
import StoreDetail from "@/components/chat/panel/template/store-detail.vue";
import FootPrint from "@/components/chat/panel/template/foot-print.vue";
import GoodsLink from "@/components/chat/panel/template/goods-link.vue";
import SocketInstance from "@/im-server/socket-instance";
import { useTalkStore } from "@/stores/talk";
import { useDialogueStore } from "@/stores/dialogue";
import { getToken } from "@/utils/auth";
// 与 computed 属性同名，改用别名导入
import { isBuyerImMode as isBuyerImModeFn } from "@/utils/im-mode";

const SIDE_REQUEST_OPTIONS = { skipAuthDialog: true };

const props = defineProps({
  toUser: {
    type: Object,
    default: null,
  },
  id: {
    type: [String, Number],
    default: "",
  },
  goodsParams: {
    type: Object,
    default: null,
  },
});

const talkStore = useTalkStore();
const dialogueStore = useDialogueStore();
const route = useRoute();

const activeName = ref("history");
const storeInfo = ref<Record<string, LooseValue>>({});
const memberInfo = ref<Record<string, LooseValue>>({});
const footPrintParams = reactive({
  pageSize: 20,
  pageNumber: 1,
  memberId: "",
  storeId: "",
});
const goodsDetail = ref<Record<string, LooseValue>>({});
const footPrintList = ref<LooseValue[]>([]);
const orderPrintList = ref<LooseValue[]>([]);

const talkItems = computed(() => talkStore.talkItems);
const index_name = computed(() => dialogueStore.index_name);
const isBuyerImMode = computed(() => isBuyerImModeFn(route));

watch(
  () => props.toUser,
  () => {
    syncStoreFlagCache();
    resetSidePanelData();
    if (props.toUser.storeFlag) {
      getStoreDetail();
    }
    getFootPrint();
    if (props.goodsParams && props.toUser.storeFlag) {
      getGoodsDetail();
    }
  }
);

onMounted(() => {
  syncStoreFlagCache();
  if (props.toUser.storeFlag) {
    getStoreDetail();
  }
  getFootPrint();
  if (props.goodsParams && props.toUser.storeFlag) {
    getGoodsDetail();
  }
});

function syncStoreFlagCache() {
  localStorage.setItem(
    "storeFlag",
    isBuyerImMode.value ? "true" : "false"
  );
}

function resetSidePanelData() {
  footPrintList.value = [];
  orderPrintList.value = [];
  footPrintParams.pageNumber = 1;
}

function getStoreDetail() {
  ServeGetStoreDetail(props.toUser.userId, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      if (res.success) {
        storeInfo.value = (res.result ?? {}) as Record<string, LooseValue>;
      }
    })
    .catch(() => {});
}

function loadMoreFootPrint() {
  footPrintParams.pageNumber++;
  getFootPrint();
}

function handleClick() {}

function getGoodsDetail() {
  if (!props.toUser.storeFlag) {
    return;
  }
  if (!props.goodsParams || !props.goodsParams.goodsId) {
    return;
  }
  ServeGetGoodsDetail(props.goodsParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      if (res.success) {
        const payload = res.result as Record<string, LooseValue> | undefined;
        goodsDetail.value = (payload?.data ?? payload ?? {}) as Record<string, LooseValue>;
      }
    })
    .catch(() => {});
}

function pageRecords(result: LooseValue): LooseValue[] {
  const page = result as { records?: LooseValue[] } | null | undefined;
  return Array.isArray(page?.records) ? page!.records! : [];
}

function normalizeFootPrintRecords(records: LooseValue[] = []) {
  const goodsId = props.goodsParams?.goodsId;
  return records
    .filter((item) => item != null)
    .filter((item) => {
      const row = item as Record<string, LooseValue>;
      return !goodsId || row.goodsId !== goodsId;
    })
    .map((item) => {
      const row = item as Record<string, LooseValue>;
      return {
        ...row,
        btnHide: localStorage.getItem(String(row.goodsId ?? "")) ? 0 : 1,
      };
    });
}

function normalizeOrderRecords(records: LooseValue[] = []) {
  return records.map((item) => ({
    ...(item as Record<string, LooseValue>),
    btnHide: 1,
  }));
}

function getFootPrint() {
  if (!getToken()) {
    return;
  }
  if (!props.toUser?.userId || !props.id) {
    return;
  }

  if (isBuyerImMode.value) {
    footPrintParams.memberId = String(props.id);
    footPrintParams.storeId = String(props.toUser.userId);
    fetchBuyerSideData();
  } else {
    footPrintParams.memberId = String(props.toUser.userId);
    footPrintParams.storeId = String(props.id);
    fetchStoreSideData();
  }
}

function fetchBuyerSideData() {
  ServeGetFootPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords(res?.result);
      if (rows.length) {
        footPrintList.value.push(...normalizeFootPrintRecords(rows));
      }
    })
    .catch(() => {});

  ServeGetOrderPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords(res?.result);
      if (res?.code === 200 && rows.length) {
        orderPrintList.value.push(...normalizeOrderRecords(rows));
      }
    })
    .catch(() => {});
}

function fetchStoreSideData() {
  ServeStoreGetFootPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords(res?.result);
      if (rows.length) {
        footPrintList.value.push(...normalizeFootPrintRecords(rows));
      }
    })
    .catch(() => {});

  ServeStoreGetOrderPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords(res?.result);
      if (res?.code === 200 && rows.length) {
        orderPrintList.value.push(...normalizeOrderRecords(rows));
      }
    })
    .catch(() => {});
}

function submitSendMessage(record: LooseValue, context: LooseValue, messageType: LooseValue) {
  const row = record as Record<string, LooseValue>;
  SocketInstance.emit("event_talk", record);
  talkStore.UPDATE_TALK_ITEM({
    index_name: index_name.value,
    draft_text: "",
  });
  const insterChat = {
    createTime: formateDateAndTimeToString(new Date()),
    fromUser: props.id,
    toUser: row.to as string | number,
    isRead: false,
    messageType: messageType as string | number,
    text: context,
    float: "right",
  };

  dialogueStore.PUSH_DIALOGUE(insterChat);
  const el = document.getElementById("lumenChatPanel");
  if (!el) return;
  const isBottom =
    Math.ceil(el.scrollTop) + el.clientHeight >= el.scrollHeight;

  if (isBottom || row.to == props.id) {
    nextTick(() => {
      el.scrollTop = el.scrollHeight;
    });
  } else {
    talkStore.SET_TLAK_UNREAD_MESSAGE({
      content: String(context ?? ""),
      nickname: String(row.name ?? ""),
    });
  }
}

function formateDateAndTimeToString(date: LooseValue) {
  var hours = date.getHours();
  var mins = date.getMinutes();
  var secs = date.getSeconds();
  var msecs = date.getMilliseconds();
  if (hours < 10) hours = "0" + hours;
  if (mins < 10) mins = "0" + mins;
  if (secs < 10) secs = "0" + secs;
  if (msecs < 10) secs = "0" + msecs;
  return (
    formatDateToString(date) + " " + hours + ":" + mins + ":" + secs
  );
}

function formatDateToString(date: LooseValue) {
  var year = date.getFullYear();
  var month = date.getMonth() + 1;
  var day = date.getDate();
  if (month < 10) month = "0" + month;
  if (day < 10) day = "0" + day;
  return year + "-" + month + "-" + day;
}
</script>

<style scoped lang="scss">
:deep(.el-tabs__nav ) {
  height: 60px;
  line-height: 60px;
}

:deep(.el-tabs__nav-scroll) {
  min-width: 0;
}
:deep(.el-tabs__item) {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
:deep(.el-tabs__header) {
  margin-bottom: 0;
}

/* 高度链：tabs 撑满面板，pane 高度传递给内部滚动容器 */
:deep(.el-tabs) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.el-tabs__content) {
  flex: 1;
  min-height: 0;
}

:deep(.el-tab-pane) {
  height: 100%;
}
</style>
