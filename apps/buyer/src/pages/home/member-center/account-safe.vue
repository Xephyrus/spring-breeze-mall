<template>
  <div class="wrapper">
    <UserCenterLayout>
      <div class="safe-list">
        <div class="safe-card">
          <div class="safe-icon">
            <el-icon :size="22"><Key /></el-icon>
          </div>
          <div class="safe-body">
            <p class="safe-title">登录密码</p>
            <p class="safe-desc">互联网账号存在被盗风险，建议您定期更改密码以保护账户安全。</p>
          </div>
          <el-button @click="modifyPwd">修改密码</el-button>
        </div>

        <div class="safe-card">
          <div class="safe-icon">
            <el-icon :size="22"><Wallet /></el-icon>
          </div>
          <div class="safe-body">
            <p class="safe-title">支付密码</p>
            <p class="safe-desc">
              余额支付与提现时需要输入支付密码；已设置过可在此修改，忘记时可重新验证后设置。
            </p>
          </div>
          <el-button @click="handleWalletPwd">
            {{ walletPwdSet ? "修改支付密码" : "设置支付密码" }}
          </el-button>
        </div>

        <div class="safe-card safe-card-connect">
          <div class="safe-card-main">
            <div class="safe-icon">
              <el-icon :size="22"><Link /></el-icon>
            </div>
            <div class="safe-body">
              <p class="safe-title">第三方账户绑定</p>
              <p class="safe-desc">绑定后可使用第三方账号快捷登录。</p>
            </div>
            <el-button
              v-if="!isBound(wechatConnect.type)"
              type="primary"
              @click="openBindModal(wechatConnect)"
            >
              绑定
            </el-button>
            <el-button v-else @click="confirmUnbind(wechatConnect)">解绑</el-button>
          </div>
          <div class="connect-row">
            <span class="connect-name">{{ wechatConnect.label }}</span>
            <el-tag :type="isBound(wechatConnect.type) ? 'success' : 'info'" size="small">
              {{ isBound(wechatConnect.type) ? "已绑定" : "未绑定" }}
            </el-tag>
            <el-skeleton v-if="connectLoading" animated class="connect-skeleton" />
          </div>
        </div>
      </div>
    </UserCenterLayout>

    <el-dialog
      v-model="bindModalVisible"
      title="绑定第三方账户"
      :close-on-click-modal="false"
      @closed="resetBindForm"
    >
      <el-form label-width="110px">
        <el-form-item label="类型">
          <el-input v-model="bindForm.typeLabel" disabled />
        </el-form-item>

        <el-form-item v-if="bindForm.type === 'WECHAT'" label="公众号二维码">
          <div class="wechatQrBox">
            <div class="wechatQrImgBox">
              <el-skeleton fix v-if="qrCodeLoading"></el-skeleton>
              <img v-if="qrCodeSrc" class="wechatQrImg" :src="qrCodeSrc" alt="微信公众号二维码" />
              <div v-else class="wechatQrEmpty">二维码获取失败，请刷新重试</div>
            </div>
            <div class="wechatQrActions">
              <el-button :loading="qrCodeLoading" @click="fetchWechatQrCode">刷新二维码</el-button>
              <el-button type="primary" :loading="bindSubmitLoading" @click="submitBind">
                我已完成绑定
              </el-button>
            </div>
            <div class="wechatQrTip">
              请使用微信扫码关注/授权，完成后点击“我已完成绑定”检测绑定状态
            </div>
          </div>
        </el-form-item>

        <el-form-item v-if="bindForm.type !== 'WECHAT'" label="OpenID/UnionID">
          <el-input v-model="bindForm.unionID" placeholder="请输入 OpenID/UnionID" />
        </el-form-item>
      </el-form>

      <template v-if="bindForm.type !== 'WECHAT'" #footer>
        <el-button @click="bindModalVisible = false">取消</el-button>
        <el-button type="primary" :loading="bindSubmitLoading" @click="submitBind">
          {{ bindModalOkText }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 修改支付密码：需要原密码，走 update-password/ordinary（与「忘记后重新设置」区分开） -->
    <el-dialog
      v-model="walletPwdDialogVisible"
      title="修改支付密码"
      width="420px"
      :close-on-click-modal="false"
    >
      <el-form label-width="96px">
        <el-form-item label="原支付密码">
          <el-input
            v-model="walletPwdForm.oldPassword"
            type="password"
            show-password
            placeholder="请输入原支付密码"
          />
        </el-form-item>
        <el-form-item label="新支付密码">
          <el-input
            v-model="walletPwdForm.newPassword"
            type="password"
            show-password
            placeholder="6-20 位，建议数字与字母组合"
          />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input
            v-model="walletPwdForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新支付密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="walletPwdDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="walletPwdLoading" @click="submitWalletPwd">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Message, Modal } from "@/utils/message";
import { Key, Link, Wallet } from "@element-plus/icons-vue";
// import { getPwdStatus } from '@/api/account';
import storage from "@/plugins/storage";
import { asArray } from "@/types/vo/common";
import { checkWalletPassword, updateWalletPassword } from "@/api/account";
import { md5 } from "@/plugins/md5.js";
import {
  bindThirdAccount,
  getThirdAccountBindList,
  getWechatH5QrCode,
  unbindThirdAccount,
} from "@/api/login.js";

defineOptions({ name: "account-safe" });

const route = useRoute();
const router = useRouter();

/** 可绑定的第三方账号类型 */
interface ThirdAccountType {
  type: string;
  label: string;
}

const connectLoading = ref(false);

const bindModalVisible = ref(false);

const bindSubmitLoading = ref(false);

const connectBoundTypes = ref<string[]>([]);

const thirdAccountTypes = ref<ThirdAccountType[]>([{ type: "WECHAT", label: "微信" }]);

const qrCodeLoading = ref(false);

const qrCodeBase64 = ref("");
/** 绑定第三方账户表单 */
type BindForm = {
  type: string;
  typeLabel: string;
  unionID: string;
};

const bindForm = reactive<BindForm>({
  type: "",
  typeLabel: "",
  unionID: "",
});

const wechatConnect = computed(() => thirdAccountTypes.value[0]);

const qrCodeSrc = computed(() => {
  if (!qrCodeBase64.value) return "";
  if (qrCodeBase64.value.startsWith("data:image")) return qrCodeBase64.value;
  return `data:image/png;base64,${qrCodeBase64.value}`;
});

const bindModalOkText = computed(() => {
  if (bindForm.type === "WECHAT") return "我已完成绑定";
  return "确定";
});

function modifyPwd() {
  // 修改密码
  router.push({ name: "modify-pwd", query: { status: 1 } });
}
/** 是否已设置支付密码（决定按钮文案与流程：设置 vs 修改） */
const walletPwdSet = ref(false);

const walletPwdDialogVisible = ref(false);

const walletPwdLoading = ref(false);

/** 修改支付密码表单（提交前统一 md5，明文不出组件） */
const walletPwdForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
});

/**
 * 查询支付密码设置状态。
 *
 * 失败时不打扰用户（页面其它卡片仍可用），只把按钮留在「设置 / 修改」的保守分支。
 */
function getPwdStatus() {
  checkWalletPassword()
    .then((res) => {
      walletPwdSet.value = res.success ? res.result === true : false;
    })
    .catch(() => {
      walletPwdSet.value = false;
    });
}

/**
 * 点击支付密码卡片。
 *
 * 没设置过 → 走「验证 + 设置」页（并带上 returnUrl，设完回本页）；
 * 已设置过 → 弹窗要求原密码，走 update-password/ordinary。
 */
function handleWalletPwd() {
  if (!walletPwdSet.value) {
    router.push({ name: "modify-pwd", query: { status: 2, returnUrl: route.fullPath } });
    return;
  }
  walletPwdForm.oldPassword = "";
  walletPwdForm.newPassword = "";
  walletPwdForm.confirmPassword = "";
  walletPwdDialogVisible.value = true;
}

/** 提交修改支付密码 */
function submitWalletPwd() {
  const { oldPassword, newPassword, confirmPassword } = walletPwdForm;
  if (!oldPassword || !newPassword || !confirmPassword) {
    Message.error("请完整填写原密码与新密码");
    return;
  }
  if (newPassword.length < 6 || newPassword.length > 20) {
    Message.error("新支付密码需为 6-20 位");
    return;
  }
  if (newPassword !== confirmPassword) {
    Message.error("两次输入的新密码不一致");
    return;
  }
  if (newPassword === oldPassword) {
    Message.error("新密码不能与原密码相同");
    return;
  }
  walletPwdLoading.value = true;
  updateWalletPassword(md5(oldPassword), md5(newPassword))
    .then((res) => {
      if (res.success) {
        Message.success("支付密码修改成功");
        walletPwdDialogVisible.value = false;
        walletPwdSet.value = true;
        return;
      }
      Message.error(res.message || "支付密码修改失败");
    })
    .catch((err) => {
      Message.error(err?.message || err?.data?.message || "支付密码修改失败");
    })
    .finally(() => {
      walletPwdLoading.value = false;
    });
}
// function getPwdStatus () {
//   getPwdStatus().then(res => {
//     if (res) {
//       pwdStatus.value = '修改密码'
//     } else {
//       pwdStatus.value = '设置密码'
//     }
//   });
// }
function isBound(type: string) {
  return connectBoundTypes.value.includes(type);
}

function refreshConnectBinds() {
  connectLoading.value = true;
  return getThirdAccountBindList()
    .then((res) => {
      if (res && res.success) {
        connectBoundTypes.value = asArray<string>(res.result);
      }
    })
    .finally(() => {
      connectLoading.value = false;
    });
}

function openBindModal(item: ThirdAccountType) {
  bindForm.type = item.type;
  bindForm.typeLabel = item.label;
  bindForm.unionID = "";
  qrCodeBase64.value = "";
  bindModalVisible.value = true;
  if (item.type === "WECHAT") {
    fetchWechatQrCode();
  }
}

function resetBindForm() {
  bindForm.type = "";
  bindForm.typeLabel = "";
  bindForm.unionID = "";
  qrCodeLoading.value = false;
  qrCodeBase64.value = "";
  bindSubmitLoading.value = false;
}

function fetchWechatQrCode() {
  if (bindForm.type !== "WECHAT") return;
  const rawUserInfo = storage.getItem("userInfo");
  const userInfo = rawUserInfo ? JSON.parse(rawUserInfo) : null;
  const userId = userInfo && userInfo.id ? String(userInfo.id) : "";
  if (!userId) {
    qrCodeBase64.value = "";
    Message.error("未获取到当前用户ID，请重新登录后重试");
    return;
  }
  qrCodeLoading.value = true;
  getWechatH5QrCode({ scene: userId })
    .then((res) => {
      if (res && res.success) {
        qrCodeBase64.value = String(res.result ?? "");
        return;
      }
      qrCodeBase64.value = "";
      Message.error((res && res.message) || "二维码获取失败");
    })
    .catch(() => {
      qrCodeBase64.value = "";
    })
    .finally(() => {
      qrCodeLoading.value = false;
    });
}

function submitBind() {
  if (bindSubmitLoading.value) return;
  if (bindForm.type === "WECHAT" && !bindForm.unionID) {
    bindSubmitLoading.value = true;
    refreshConnectBinds()
      .then(() => {
        if (isBound(bindForm.type)) {
          Message.success("绑定成功");
          bindModalVisible.value = false;
          resetBindForm();
          return;
        }
        Message.warning("暂未检测到绑定，请扫码后重试");
        nextTick(() => {
          bindModalVisible.value = true;
        });
      })
      .finally(() => {
        bindSubmitLoading.value = false;
      });
    return;
  }
  if (!bindForm.type) {
    Message.error("绑定类型不能为空");
    return;
  }
  if (!bindForm.unionID) {
    Message.error("OpenID/UnionID 不能为空");
    nextTick(() => {
      bindModalVisible.value = true;
    });
    return;
  }

  bindSubmitLoading.value = true;
  bindThirdAccount({ unionID: bindForm.unionID, type: bindForm.type })
    .then(() => {
      Message.success("绑定成功");
      bindModalVisible.value = false;
      resetBindForm();
      refreshConnectBinds();
    })
    .finally(() => {
      bindSubmitLoading.value = false;
    });
}

function confirmUnbind(item: ThirdAccountType) {
  Modal.confirm({
    title: "解绑确认",
    content: `<p>确定解绑 ${item.label} 吗？</p>`,
    onOk: () => {
      unbindThirdAccount({ type: item.type }).then(() => {
        Message.success("解绑成功");
        refreshConnectBinds();
      });
    },
  });
}

onMounted(() => {
  getPwdStatus();
  refreshConnectBinds();
});
</script>

<style scoped lang="scss">
.safe-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 4px;
}

.safe-card,
.safe-card-main {
  display: flex;
  align-items: center;
  gap: 16px;
}

.safe-card {
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 8px;
  background: #fff;
}

.safe-card-connect {
  display: block;
  padding: 0;
}

.safe-card-main {
  padding: 20px 20px 16px;
}

.safe-icon {
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background: color-mix(in srgb, #{$theme_color} 8%, #fff);
  color: $theme_color;
  display: flex;
  align-items: center;
  justify-content: center;
}

.safe-body {
  flex: 1;
  min-width: 0;
}

.safe-title {
  margin: 0;
  color: #333;
  font-size: 16px;
  font-weight: 600;
  line-height: 24px;
}

.safe-desc {
  margin: 6px 0 0;
  color: #999;
  font-size: 13px;
  line-height: 20px;
}

.connect-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 20px 16px 84px;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;
}

.connect-name {
  color: #333;
  font-size: 14px;
  line-height: 22px;
}

.connect-skeleton {
  width: 120px;
  height: 22px;
}

.wechatQrBox {
  width: 100%;
}

.wechatQrImgBox {
  position: relative;
  width: 180px;
  height: 180px;
  border: 1px solid $border_color;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}

.wechatQrImg {
  width: 168px;
  height: 168px;
  object-fit: contain;
}

.wechatQrEmpty {
  color: $light_sub_color;
  font-size: 14px;
  text-align: center;
  padding: 0 8px;
}

.wechatQrActions {
  margin-top: 10px;
  display: flex;
  gap: 10px;
}

.wechatQrTip {
  margin-top: 10px;
  color: $light_sub_color;
  font-size: 14px;
  line-height: 1.6;
}
</style>
