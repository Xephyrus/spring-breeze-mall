<template>
  <div class="wrapper">
    <UserCenterLayout>
      <!--  设置支付密码前的身份验证  -->
      <div v-if="(status == 2 || status == 3) && !showPwd" class="wallet-verify">
        <el-form label-position="left" label-width="100px">
          <el-form-item label="手机号">
            <div class="phone">{{ displayMobile }}</div>
          </el-form-item>
          <el-form-item label="安全验证">
            <el-button type="primary" :disabled="verifyStatus" @click="startVerify">
              {{ verifyStatus ? "验证通过" : "点击完成拼图验证" }}
            </el-button>
          </el-form-item>
        </el-form>
        <!-- 拼图验证码 -->
        <Verify ref="verifyRef" verifyType="WALLET_PASSWORD" @change="verifyChange"></Verify>
      </div>

      <!--  修改  -->
      <el-form
        ref="formRegisterRef"
        :model="formRegister"
        :rules="ruleInline"
        label-width="80px"
        v-if="status == 1 && !showPwd"
      >
        <el-form-item label="旧密码" prop="password">
          <el-input
            type="password"
            v-model="formRegister.password"
            clearable
            size="large"
            placeholder="请输入旧密码"
            style="width: 300px"
            maxlength="12"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            type="password"
            v-model="formRegister.newPassword"
            clearable
            size="large"
            placeholder="请输入新密码"
            style="width: 300px"
            maxlength="12"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="againPassword">
          <el-input
            type="password"
            v-model="formRegister.againPassword"
            clearable
            size="large"
            placeholder="请输入确认密码"
            style="width: 300px"
            maxlength="12"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegist">修改</el-button>
        </el-form-item>
      </el-form>
      <!-- 设置&修改的第二种情况   -->
      <el-form
        ref="formDataUpdateRef"
        :model="formDataUpdate"
        label-position="left"
        label-width="100px"
        :rules="ruleIn"
        v-if="showPwd"
      >
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            type="password"
            v-model="formDataUpdate.newPassword"
            clearable
            size="large"
            placeholder="请输入新密码"
            style="width: 300px"
            maxlength="12"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="againPassword">
          <el-input
            type="password"
            v-model="formDataUpdate.againPassword"
            clearable
            size="large"
            placeholder="请输入确认密码"
            style="width: 300px"
            maxlength="12"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="setPassword">设置</el-button>
        </el-form-item>
      </el-form>
    </UserCenterLayout>
  </div>
</template>

<script setup lang="ts">
import { asObject, asVo } from "@/types/vo/common";
import type { LoginForm, MemberInfo } from "@/types/vo/common";
import type { FormInstance } from "element-plus";
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Message } from "@/utils/message";
import { Lock } from "@element-plus/icons-vue";
import { setPwd, editPwd } from "@/api/account";
import { getMemberMsg } from "@/api/login.js";
import Verify from "@/components/verify/index.vue";
import storage from "@/plugins/storage.js";
import { md5 } from "@/plugins/md5.js";
import { secrecyMobile } from "@/plugins/filters.js";

defineOptions({ name: "modifyPwd" });

const route = useRoute();

const router = useRouter();

// 拼图验证码组件通过 defineExpose 暴露的可调用方法
interface VerifyInstance {
  init: () => void;
  close: () => void;
}

// 1为修改    2为设置     3为提交校验的下一步
const status = ref<string | number>("");

const mobile = ref("");

const showPwd = ref(false); // 显示密码
const verifyStatus = ref(false); // 拼图验证是否通过

const verifyRef = ref<VerifyInstance | null>(null);

const formDataUpdate = reactive<LoginForm & { newPassword?: string; againPassword?: string }>({
  // 直接输入新密码表单
  newPassword: "",
  againPassword: "",
});

const formRegister = reactive<LoginForm & { againPassword?: string; newPassword?: string }>({
  // 第三步 新密码表单
  password: "",
  againPassword: "",
  newPassword: "",
});

const ruleIn = {
  // 验证规则
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { type: "string", min: 6, message: "密码不能少于6位" },
  ],
  againPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { type: "string", min: 6, message: "密码不能少于6位" },
  ],
};

const ruleInline = {
  // 验证规则
  password: [{ required: true, message: "请输入旧密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { type: "string", min: 6, message: "密码不能少于6位" },
  ],
  againPassword: [
    { required: true, message: "请确认新密码", trigger: "blur" },
    { type: "string", min: 6, message: "密码不能少于6位" },
  ],
};

const formRegisterRef = ref<FormInstance | null>(null);

const formDataUpdateRef = ref<FormInstance | null>(null);

const displayMobile = computed(() => {
  if (!mobile.value) return "未绑定手机号";
  return secrecyMobile(mobile.value);
});

function loadMobile() {
  const rawUserInfo = storage.getItem("userInfo");
  if (rawUserInfo) {
    try {
      const userInfo = JSON.parse(rawUserInfo);
      if (userInfo && userInfo.mobile) mobile.value = userInfo.mobile;
    } catch {
      // 缓存的用户信息解析失败时忽略，改走接口获取
    }
  }
  if (!storage.getItem("accessToken")) return;
  getMemberMsg()
    .then((res) => {
      if (res.success && res.result) {
        storage.setItem("userInfo", JSON.stringify(res.result));
        mobile.value = asVo<MemberInfo>(res.result).mobile || "";
      }
    })
    .catch((err) => {
      console.warn("获取会员信息失败", err);
    });
}

function normalizePwdError(message?: string) {
  if (!message) return "修改失败，请稍后重试";
  if (String(message).includes("旧密码") || String(message).includes("密码不正确")) {
    return "旧密码不正确";
  }
  return message;
}

// 修改
function handleRegist() {
  const form = formRegisterRef.value;
  if (!form) return;
  form.validate((valid) => {
    if (valid) {
      const { newPassword, againPassword, password } = formRegister;
      // 表单规则已要求必填，这里收窄类型并杜绝空值提交
      if (!newPassword || !againPassword || !password) {
        Message.error({
          content: "请完整填写密码",
        });
        return;
      }
      if (newPassword !== againPassword) {
        Message.error({
          content: "新密码和确认密码不一致",
        });
        return;
      }
      const params = { newPassword, password };
      params.newPassword = md5(newPassword);
      params.password = md5(password);
      editPwd(params)
        .then((res) => {
          if (res.success && res.result) {
            Message.success("修改密码成功");
            backToSource();
          } else {
            Message.error(normalizePwdError(res.message));
          }
        })
        .catch((err) => {
          Message.error(normalizePwdError(err?.message || err?.data?.message));
        });
    }
  });
}

/**
 * 回到来源页。
 *
 * 用户是从收银台或提现页被引导过来的（`returnUrl` 带的是当时的路径），
 * 设置成功后应当回到那里继续操作，而不是丢到首页。
 * 只接受**站内绝对路径**（以单个 / 开头），避免被构造的 returnUrl 带到外部站点。
 */
function backToSource() {
  const raw = route.query.returnUrl;
  const target = Array.isArray(raw) ? raw[0] : raw;
  if (typeof target === "string" && target.startsWith("/") && !target.startsWith("//")) {
    router.push(target);
    return;
  }
  router.push("/home");
}

// 打开拼图验证：后端设置支付密码只校验 WALLET_PASSWORD 验证标记
function startVerify() {
  if (verifyStatus.value) return;
  verifyRef.value?.init();
}

// 拼图验证回调：通过后才允许填新密码
function verifyChange(con: unknown) {
  if (!asObject(con).status) return;
  verifyRef.value?.close();
  verifyStatus.value = true;
  showPwd.value = true;
}

/**
 * 处理设置支付密码的结果。
 *
 * 后端成功时给的是 `throw ServiceException(ResultCode.SUCCESS)` ——
 * HTTP 400 + `{ success: false, code: 200, message: "成功" }`，
 * 所以成功与否只能看 code=200（或正常响应里的 success=true），不能只看 success。
 *
 * @param body 响应体或请求错误里的响应体
 */
function handleSetPwdResult(body: unknown) {
  const result = asObject(body);
  const code = Number(result.code);
  if (code === 200 || result.success === true) {
    verifyStatus.value = false;
    Message.success("支付密码设置成功");
    backToSource();
    return;
  }
  // 80204：拼图验证标记已过有效期，退回上一步重新验证
  if (code === 80204) {
    verifyStatus.value = false;
    showPwd.value = false;
    Message.error("验证已失效，请重新完成拼图验证");
    return;
  }
  Message.error(String(result.message || "设置支付密码失败"));
}

// 设置密码
function setPassword() {
  const form = formDataUpdateRef.value;
  if (!form) return;
  form.validate((valid) => {
    if (valid) {
      const { newPassword, againPassword } = formDataUpdate;
      if (!newPassword) {
        Message.error({
          content: "请输入密码",
        });
        return;
      }
      if (newPassword !== againPassword) {
        Message.error({
          content: "新密码和确认密码不一致",
        });
        return;
      }
      // 后端要求 32 位 md5；uuid 与拼图验证用的是同一个，走请求头
      setPwd(md5(newPassword), storage.getItem("uuid") ?? "")
        .then((res) => handleSetPwdResult(res))
        .catch((err) => handleSetPwdResult(asObject(err).data ?? err));
    }
  });
}

onMounted(() => {
  const q = route.query.status;
  status.value = Array.isArray(q) ? String(q[0] ?? "") : ((q as string | number | undefined) ?? "");
  loadMobile();
});
</script>

<style scoped lang="scss">
.phone {
  text-align: left;
}
</style>
