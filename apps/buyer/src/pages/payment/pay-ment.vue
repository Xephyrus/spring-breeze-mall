<template>
  <div class="wrapper">
    <BaseHeader></BaseHeader>
    <div class="wrapper-head">
      <div class="head-left">
        <div class="left-tips">订单提交成功，请尽快付款！</div>
        <div class="left-tips-time">请您尽快完成支付，否则订单会被自动取消</div>
        <div class="left-tips-count-down">
          <span class="count-down">{{ countdownText }}</span>
        </div>
      </div>
      <div class="head-right">
        <div>
          应付金额
          <span class="price">{{ $filters.unitPrice(payDetail.price) }}</span>
          元
        </div>
      </div>
    </div>
    <div class="wrapper-box">
      <div v-if="support.includes('ALIPAY')" class="-box-item" @click="handlePay('ALIPAY')">
        <img
          src="https://ss3.bdstatic.com/yrwDcj7w0QhBkMak8IuT_XF5ehU5bvGh7c50/logopic/a9936a369e82e0c6c42112674a5220e8_fullsize.jpg"
          alt=""
        />
        <span>支付宝</span>
      </div>
      <div v-if="support.includes('WECHAT')" class="-box-item" @click="handlePay('WECHAT')">
        <img
          src="https://dss1.bdstatic.com/6OF1bjeh1BF3odCf/it/u=3774939867,2826752539&fm=74&app=80&f=JPEG&size=f121,121?sec=1880279984&t=796e842a5ef2d16d9edc872d6f1147ef"
          alt=""
        />
        <span>微信</span>
      </div>
      <div
        v-if="support.includes('WALLET') && $route.query.orderType !== 'RECHARGE'"
        class="-box-item"
        @click="handlePay('WALLET')"
      >
        <i class="icomoon icon-wallet" style="font-size: 60px"></i>
        <span>余额支付</span>
        <span>当前剩余({{ $filters.unitPrice(walletValue, "￥") }})</span>
      </div>
    </div>
    <!-- 余额支付需要输入支付密码：md5 由弹窗统一处理，回传后作为 walletPassword 提交 -->
    <WalletPasswordDialog
      v-model="walletPwdVisible"
      title="余额支付"
      :tip="`本次将从余额扣款 ${$filters.unitPrice(payDetail.price)}，请输入支付密码确认`"
      ok-text="确认支付"
      :loading="walletPaying"
      @confirm="walletPay"
    />
    <BaseFooter></BaseFooter>
  </div>
</template>
<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { tradeDetail, payByWallet } from "@/api/pay.js";
import { checkWalletPassword } from "@/api/account";
import { Message } from "@/utils/message";
import {
  guideToSetWalletPassword,
  isWalletPasswordNotSet,
  isWalletPasswordWrong,
} from "@/utils/wallet-password";
import WalletPasswordDialog from "@/components/wallet-password/index.vue";
import { asVo } from "@/types/vo/common";
import type { PayTradeDetail } from "@/types/vo/common";

const route = useRoute();

const router = useRouter();

const payDetail = ref<PayTradeDetail>({});

const support = ref<NonNullable<PayTradeDetail["support"]>>([]);

const walletValue = ref(0);

const endTime = ref(0);

const endText = ref("订单已超时取消");

const isStart = ref(false);

const now = ref(Date.now());
let countdownTimer: ReturnType<typeof setInterval> | null = null;

/** 支付密码弹窗显隐 */
const walletPwdVisible = ref(false);

/** 余额支付请求进行中：弹窗按钮 loading，避免重复扣款 */
const walletPaying = ref(false);

const countdownText = computed(() => {
  if (!isStart.value || !endTime.value) return "";
  const diff = endTime.value - now.value;
  if (diff <= 0) return endText.value;
  const days = Math.floor(diff / 86400000);
  const hours = Math.floor((diff % 86400000) / 3600000);
  const minutes = Math.floor((diff % 3600000) / 60000);
  const seconds = Math.floor((diff % 60000) / 1000);
  return `${days}天${hours}小时${minutes}分钟${seconds}秒`;
});

// 获取订单详情
function getTradeDetail() {
  const params = route.query;
  params.clientType = "PC";
  tradeDetail(params)
    .then((res) => {
      if (res.success) {
        payDetail.value = asVo<PayTradeDetail>(res.result);
        endTime.value = Number(payDetail.value.autoCancel) || 0;
        isStart.value = true;
        support.value = payDetail.value.support || [];
        walletValue.value = Number(payDetail.value.walletValue) || 0;
        const price = Number(payDetail.value.price);
        if (!Number.isNaN(price) && price <= 0) {
          router.replace("/pay-done");
        }
      }
    })
    .catch(() => {
      router.push({ name: "my-order" });
    });
}

// 支付
function handlePay(way: string) {
  if (way === "WALLET") {
    // 如果待支付金额大于余额，则报错
    if (Number(payDetail.value.price) > walletValue.value) {
      Message.error("余额不足以支付当前订单，如需充值请前往会员中心");
      return;
    }
    // 余额是资金流出，先确认是否设置过支付密码，再弹密码框
    openWalletPassword();
    return;
  }
  router.push({ path: "/qrpay", query: buildPayParams(way) });
}

/**
 * 收银台请求参数。
 *
 * 不直接改 `route.query`：上一次余额支付失败会把 walletPassword 留在 query 上，
 * 用户改点支付宝时这个 md5 就会被带进 /qrpay 的地址栏。
 *
 * @param way 支付方式（ALIPAY / WECHAT / WALLET）
 */
function buildPayParams(way: string) {
  return {
    ...route.query,
    clientType: "PC",
    paymentMethod: way,
    paymentClient: "NATIVE",
    price: String(payDetail.value.price ?? ""),
  };
}

/**
 * 余额支付前置检查：没设置过支付密码就直接引导去设置，
 * 避免用户输完密码才被告知「请先设置支付密码」。
 */
function openWalletPassword() {
  checkWalletPassword()
    .then((res) => {
      if (!res.success) {
        Message.error(res.message || "查询支付密码状态失败");
        return;
      }
      if (!res.result) {
        guideToSetWalletPassword(
          router,
          "余额支付需要先设置支付密码，设置完成后即可用余额付款。",
          route.fullPath,
        );
        return;
      }
      walletPwdVisible.value = true;
    })
    .catch((err) => {
      Message.error(err?.message || "查询支付密码状态失败");
    });
}

/**
 * 用 md5 后的支付密码发起余额支付。
 *
 * 走 POST + 请求体：walletPassword（32 位 md5）不能放 query，
 * 否则会留在浏览器历史、网关访问日志与 Referer 里。字段名与后端 `PayParam.walletPassword` 一致。
 *
 * @param md5Password 弹窗回传的 32 位 md5
 */
function walletPay(md5Password: string) {
  const params = { ...buildPayParams("WALLET"), walletPassword: md5Password };
  walletPaying.value = true;
  // 密码走 POST body：GET 会把支付密码带进 URL（历史/日志/Referer）
  payByWallet(params, { skipMessage: true })
    .then((res) => {
      if (!res.success) {
        Message.warning(res.message || "支付失败");
        return;
      }
      walletPwdVisible.value = false;
      Message.success(res.message || "支付成功");
      router.push("/pay-done");
    })
    .catch((err) => {
      // 支付失败兜底：业务错误（如 CARD_KEY_STORE_SELL_FORBIDDEN）已由这里统一提示
      if (isWalletPasswordNotSet(err)) {
        // 后端仍说没设置（本地检查与支付之间状态变了），按同一口径引导
        walletPwdVisible.value = false;
        guideToSetWalletPassword(
          router,
          "余额支付需要先设置支付密码，设置完成后即可用余额付款。",
          route.fullPath,
        );
        return;
      }
      if (isWalletPasswordWrong(err)) {
        // 密码错误：弹窗保持打开（明文已清空），不跳转
        Message.error("支付密码错误，请重新输入");
        return;
      }
      walletPwdVisible.value = false;
      Message.error(err?.message || "支付失败");
    })
    .finally(() => {
      walletPaying.value = false;
    });
}

onMounted(() => {
  getTradeDetail();
  countdownTimer = setInterval(() => {
    now.value = Date.now();
  }, 1000);
});

onBeforeUnmount(() => {
  if (countdownTimer) clearInterval(countdownTimer);
});
</script>
<style scoped lang="scss">
.head-left {
  font-weight: bold;
}

.left-tips {
  font-size: 21px;
}
.-box-item {
  display: flex;
  font-size: 18px;
  font-weight: bold;
  align-items: center;
  margin: 20px 20px;
  cursor: pointer;
  @include content_color($light_content_color);

  &:hover {
    color: $theme_color;
  }

  > span {
    margin-left: 15px;
  }

  > img {
    border-radius: 10px;
    width: 60px;
    height: 60px;
  }
}

.left-tips-time {
  font-size: 16px;
}

.left-tips-count-down {
  font-size: 14px;
  color: red;
}

.wrapper-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  line-height: 1.75;
}

.wrapper-head,
.wrapper-box {
  padding: 20px 40px;
  width: 1200px;
  margin: 20px auto;
}

.wrapper-box {
  @include white_background_color();
  height: auto;
}

.wrapper {
  width: 100%;
  height: 100%;
}

.price {
  font-size: 18px;
  font-weight: bold;
  color: $theme_color;
}

.head-right {
  font-weight: bold;
  font-size: 18px;
}
.count-down {
  font-size: 16px !important;
}
</style>
