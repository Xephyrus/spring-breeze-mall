<template>
  <div class="forget-password" @click="hideVerify">
    <div style="height: 50px"></div>
    <div class="logo-box">
      <img alt="店铺 Logo" :src="logoImg" width="150" @click="$router.push('/')" />
      <div>修改密码</div>
    </div>
    <div class="login-container">
      <el-form
        ref="formFirstRef"
        :model="formFirst"
        :rules="ruleInline"
        style="width: 300px"
        v-show="step === 0"
      >
        <el-form-item prop="mobile">
          <el-input v-model="formFirst.mobile" clearable placeholder="手机号">
            <template #prepend>
              <el-icon><Iphone /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="code">
          <el-input v-model="formFirst.code" clearable placeholder="手机验证码">
            <template #prepend>
              <el-icon><Message /></el-icon>
            </template>
            <template #append>
              <el-button @click="sendCode">{{ codeMsg }}</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            style="width: 100%"
            :type="verifyStatus ? 'success' : 'default'"
            @click="verifyBtnClick"
          >
            {{ verifyStatus ? "验证通过" : "点击完成安全验证" }}
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="danger" style="width: 100%" :loading="loading" @click="next">
            下一步
          </el-button>
        </el-form-item>
      </el-form>
      <el-form
        ref="formRef"
        :model="form"
        :rules="ruleInline"
        style="width: 300px"
        v-show="step === 1"
      >
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            clearable
            placeholder="请输入至少六位密码"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="oncePasd">
          <el-input
            v-model="form.oncePasd"
            type="password"
            show-password
            clearable
            placeholder="请再次输入密码"
          >
            <template #prepend>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="danger"
            size="large"
            style="width: 100%"
            :loading="loading1"
            @click="handleSubmit"
          >
            提交
          </el-button>
        </el-form-item>
      </el-form>
      <verify
        ref="verifyRef"
        class="verify-con"
        :verifyType="verifyType"
        @change="verifyChange"
      />
      <div class="login-btn"><a @click="$router.push('login')">前往登录</a></div>
    </div>
    <div class="foot">
      <el-row v-if="website" justify="space-around" class="help">
        <a class="item" :href="website" target="_blank">帮助</a>
        <a class="item" :href="website" target="_blank">隐私</a>
        <a class="item" :href="website" target="_blank">条款</a>
      </el-row>
      <el-row justify="center" class="copyright">
        Copyright © {{ year }}
        <a :href="website || undefined" target="_blank" style="margin: 0 5px">{{
          copyrightOwner
        }}</a>
        版权所有
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { Iphone, Message, Lock } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import { md5 } from "@/utils/md5.js";
import * as RegExp from "@/utils/regular";
import * as apiLogin from "@/api/index";
import { sendSms } from "@/api/common";
import { useSiteSettings } from "@/composables/use-site-settings";
import verify from "@/views/my-components/verify/index.vue";
import { useAppStore } from "@/stores/app";

defineOptions({ name: "ForgetPassword" });

const router = useRouter();

const appStore = useAppStore();

/** 站点 logo（appStore 里没有单独的 logoImg，取站点设置中的 logo） */
const logoImg = computed(() => {
  const store = appStore as unknown as { logoImg?: string; logo?: string };
  return store.logoImg ?? store.logo ?? "";
});

const loading = ref(false);

const loading1 = ref(false);

const formFirst = reactive({
  mobile: "",
  code: "",
});

const form = reactive({
  password: "",
  oncePasd: "",
});

const year = new Date().getFullYear();
const { website, copyrightOwner } = useSiteSettings();

const step = ref(0);

const ruleInline = {
  mobile: [
    { required: true, message: "请输入手机号码" },
    {
      pattern: RegExp.mobile,
      trigger: "blur",
      message: "请输入正确的手机号",
    },
  ],
  code: [{ required: true, message: "请输入手机验证码" }],
  password: [
    { required: true, message: "密码不能为空" },
    { pattern: RegExp.password, message: "密码不能少于6位" },
  ],
};
/** Element Plus 表单实例 */
interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void;
  resetFields?: () => void;
}

/** 滑块验证组件实例（父组件用到的两个成员） */
interface VerifyInstance {
  show?: boolean;
  init?: () => void;
}

const verifyStatus = ref(false);

const verifyType = ref("FIND_USER");

const codeMsg = ref<string | number>("发送验证码");

const interval = ref<ReturnType<typeof setInterval> | null>(null);

const time = ref(60);

const formFirstRef = ref<FormInstanceLike | null>(null);

const formRef = ref<FormInstanceLike | null>(null);

const verifyRef = ref<VerifyInstance | null>(null);

function hideVerify(): void {
  if (verifyRef.value) verifyRef.value.show = false;
}

function next(): void {
  const elForm = formFirstRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (valid) {
      loading.value = true;
      const data = JSON.parse(JSON.stringify(formFirst));
      apiLogin
        .validateCode(data)
        .then((res) => {
          loading.value = false;
          if (res.success) {
            step.value = 1;
          } else {
            ElMessage.warning(res.message);
          }
        })
        .catch(() => {
          loading.value = false;
        });
    }
  });
}

function handleSubmit(): void {
  const elForm = formRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (valid) {
      const params = JSON.parse(JSON.stringify(form));
      if (params.password !== params.oncePasd) {
        ElMessage.warning("两次输入密码不一致");
        return;
      }
      params.mobile = formFirst.mobile;
      params.password = md5(params.password);
      delete params.oncePasd;
      loading1.value = true;

      apiLogin
        .forgetAndModify(params)
        .then((res) => {
          loading1.value = false;
          if (res.success) {
            ElMessage.success("修改密码成功");
            router.push("login");
          }
        })
        .catch(() => {
          loading1.value = false;
        });
    }
  });
}

function sendCode(): void {
  if (time.value === 60) {
    if (formFirst.mobile === "") {
      ElMessage.warning("请先填写手机号");
      return;
    }
    if (!verifyStatus.value) {
      ElMessage.warning("请先完成安全验证");
      return;
    }
    const params = {
      mobile: formFirst.mobile,
      verificationEnums: "FIND_USER",
    };
    sendSms(params)
      .then((res) => {
        if (res.success) {
          ElMessage.success("验证码发送成功");
          interval.value = setInterval(() => {
            time.value--;
            if (time.value === 0) {
              time.value = 60;
              codeMsg.value = "重新发送";
              verifyStatus.value = false;
              if (interval.value) clearInterval(interval.value);
            } else {
              codeMsg.value = time.value;
            }
          }, 1000);
        } else {
          ElMessage.warning(res.message);
        }
      })
      .catch(() => {});
  }
}

function verifyChange(con: { status: boolean }): void {
  if (!con.status) return;
  hideVerify();
  verifyStatus.value = true;
}

function verifyBtnClick(): void {
  if (!verifyStatus.value) {
    verifyRef.value?.init?.();
  }
}

onMounted(() => {
  const container = document.querySelector(".forget-password") as HTMLElement | null;
  if (container) container.style.height = window.innerHeight + "px";
  formFirstRef.value?.resetFields?.();
});
</script>

<style scoped lang="scss">
.forget-password {
  min-height: 700px;
}
.logo-box {
  width: 600px;
  height: 80px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  img {
    width: 150px;
    cursor: pointer;
  }
  div {
    font-size: 20px;
    margin-top: 10px;
  }
}

.login-container {
  border-top: 2px solid $theme_color;
  position: relative;
  margin: 0 auto;
  width: 600px;
  background-color: #fff;
  padding: 20px 150px;
  .login-btn {
    position: absolute;
    right: 20px;
    top: -45px;
  }
}

.verify-con {
  position: absolute;
  left: 140px;
  top: -30px;
  z-index: 10;
}

.foot {
  position: fixed;
  bottom: 4vh;
  width: 368px;
  left: calc(50% - 184px);
  color: rgba(0, 0, 0, 0.45);
  font-size: 14px;
  .help {
    margin: 0 auto;
    margin-bottom: 1vh;
    width: 60%;
    .item {
      color: rgba(0, 0, 0, 0.45);
    }
    :hover {
      color: rgba(0, 0, 0, 0.65);
    }
  }
}
</style>
