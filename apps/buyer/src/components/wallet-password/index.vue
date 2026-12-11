<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="420px"
    align-center
    :close-on-click-modal="false"
    :close-on-press-escape="!loading"
    :show-close="!loading"
    @closed="reset"
  >
    <p v-if="tip" class="wallet-password-tip">{{ tip }}</p>
    <el-input
      v-model="password"
      type="password"
      size="large"
      maxlength="20"
      show-password
      placeholder="请输入支付密码"
      :disabled="loading"
      @keyup.enter="confirm"
    >
      <template #prepend>
        <el-icon><Lock /></el-icon>
      </template>
    </el-input>
    <template #footer>
      <el-button size="large" :disabled="loading" @click="cancel">取消</el-button>
      <el-button size="large" type="primary" :loading="loading" @click="confirm">
        {{ okText }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { Lock } from "@element-plus/icons-vue";
import { Message } from "@/utils/message";
import { md5 } from "@/plugins/md5.js";

/**
 * 支付密码输入弹窗。
 *
 * 项目里原先没有可复用的支付密码弹窗，而余额支付和提现都是「资金流出 + 后端二次校验」，
 * 所以把输入框、长度校验和 md5 统一收在这里：`confirm` 直接回传 32 位 md5，
 * 页面拿到的就是后端 `walletPassword` 需要的值，不用每处各写一份加密逻辑。
 */
const props = withDefaults(
  defineProps<{
    /** 弹窗标题 */
    title?: string;
    /** 说明文案，例如本次扣款金额 */
    tip?: string;
    /** 确认按钮文案 */
    okText?: string;
    /** 请求进行中：禁止关闭弹窗与重复提交 */
    loading?: boolean;
  }>(),
  { title: "请输入支付密码", tip: "", okText: "确定", loading: false },
);

/** 弹窗显隐，父组件用 v-model 绑定 */
const visible = defineModel<boolean>({ default: false });

const emit = defineEmits<{ confirm: [md5Password: string] }>();

/** 明文输入，只在弹窗内存在；确认后立即清空 */
const password = ref("");

/** 关闭弹窗（请求进行中不允许关，避免用户以为已取消） */
function cancel(): void {
  if (props.loading) return;
  visible.value = false;
}

/** 关闭动画结束后清空明文 */
function reset(): void {
  password.value = "";
}

function confirm(): void {
  if (props.loading) return;
  const value = password.value.trim();
  if (!value) {
    Message.warning("请输入支付密码");
    return;
  }
  if (value.length < 6) {
    Message.warning("支付密码不能少于 6 位");
    return;
  }
  // 提交前清空明文：失败时用户重输，成功则随弹窗关闭一起丢弃
  password.value = "";
  emit("confirm", md5(value));
}
</script>

<style scoped lang="scss">
.wallet-password-tip {
  margin: 0 0 12px;
  color: $light_sub_color;
  font-size: 14px;
  line-height: 22px;
}
</style>
