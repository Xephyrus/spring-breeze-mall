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
import {
  asArray,
  asObject,
  asVo,
  type ChatOrderRow,
  type FootPrintRow,
  type ShareGoodsInfo,
  type StoreSummary,
} from "@/types/vo";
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
const storeInfo = ref<StoreSummary>({});
const footPrintParams = reactive({
  pageSize: 20,
  pageNumber: 1,
  memberId: "",
  storeId: "",
});
const goodsDetail = ref<ShareGoodsInfo>({});
const footPrintList = ref<FootPrintRow[]>([]);
const orderPrintList = ref<ChatOrderRow[]>([]);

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
        storeInfo.value = asVo<StoreSummary>(res.result);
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
        const payload = asObject(res.result);
        goodsDetail.value = asVo<ShareGoodsInfo>(payload.data ?? payload);
      }
    })
    .catch(() => {});
}

function pageRecords<T>(result: unknown): T[] {
  return asArray<T>(asObject(result).records);
}

function normalizeFootPrintRecords(records: FootPrintRow[] = []): FootPrintRow[] {
  const goodsId = props.goodsParams?.goodsId;
  return records
    .filter((row) => row != null)
    .filter((row) => !goodsId || row.goodsId !== goodsId)
    .map((row) => ({
      ...row,
      btnHide: localStorage.getItem(String(row.goodsId ?? "")) ? 0 : 1,
    }));
}

function normalizeOrderRecords(records: ChatOrderRow[] = []): ChatOrderRow[] {
  return records.map((row) => ({ ...row, btnHide: 1 }));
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
      const rows = pageRecords<FootPrintRow>(res?.result);
      if (rows.length) {
        footPrintList.value.push(...normalizeFootPrintRecords(rows));
      }
    })
    .catch(() => {});

  ServeGetOrderPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords<ChatOrderRow>(res?.result);
      if (res?.code === 200 && rows.length) {
        orderPrintList.value.push(...normalizeOrderRecords(rows));
      }
    })
    .catch(() => {});
}

function fetchStoreSideData() {
  ServeStoreGetFootPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords<FootPrintRow>(res?.result);
      if (rows.length) {
        footPrintList.value.push(...normalizeFootPrintRecords(rows));
      }
    })
    .catch(() => {});

  ServeStoreGetOrderPrint(footPrintParams, SIDE_REQUEST_OPTIONS)
    .then((res) => {
      const rows = pageRecords<ChatOrderRow>(res?.result);
      if (res?.code === 200 && rows.length) {
        orderPrintList.value.push(...normalizeOrderRecords(rows));
      }
    })
    .catch(() => {});
}

function submitSendMessage(record: unknown, context: unknown, messageType: string) {
  const row = asObject(record);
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

function formateDateAndTimeToString(date: Date): string {
  const pad = (n: number): string => (n < 10 ? "0" + n : String(n));
  return (
    formatDateToString(date) +
    " " +
    pad(date.getHours()) +
    ":" +
    pad(date.getMinutes()) +
    ":" +
    pad(date.getSeconds())
  );
}

function formatDateToString(date: Date): string {
  const pad = (n: number): string => (n < 10 ? "0" + n : String(n));
  return date.getFullYear() + "-" + pad(date.getMonth() + 1) + "-" + pad(date.getDate());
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
