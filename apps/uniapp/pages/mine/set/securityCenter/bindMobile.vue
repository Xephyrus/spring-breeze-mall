<template>
	<view :style="themeStyle" class="box">
		<view class="box-tips">
			<h2 class="h2">绑定手机号码</h2>
			<view class="verification"></view>
		</view>
		<view class="form">
			<up-form
        :model="codeForm"
        ref="validateCodeForm"
        label-position="left"
        label-width="180rpx"
      >
				<view v-if="!phoneVerified">
					<up-form-item label-width="180rpx" label="手机号" prop="mobile">
						<u-input maxlength="11" v-model="codeForm.mobile" placeholder="请输入您的手机号" />
					</up-form-item>

					<up-form-item class="sendCode" label-width="180rpx" prop="code" label="验证码">
						<u-input v-model="codeForm.code" placeholder="请输入验证码" />
						<u-code
							unique-key="page-edit"
							:seconds="seconds"
							@end="onCodeCountdownEnd"
							@start="onCodeCountdownStart"
							ref="uCodeRef"
							@change="onCodeTextChange"
						></u-code>
						<view @tap="requestSmsCode" class="text-tips">{{ codeTips }}</view>
					</up-form-item>

					<up-form-item
						v-if="needWalletPassword"
						label-width="180rpx"
						label="支付密码"
					>
						<u-input
							v-model="codeForm.walletPassword"
							type="password"
							placeholder="换绑手机号需要验证支付密码"
						/>
					</up-form-item>

					<view class="submit" @click="submitBindMobile">绑定</view>
					<myVerification
						keep-running
						@send="onVerificationPassed"
						class="verification"
						ref="verificationRef"
						business="BIND_MOBILE"
					/>
				</view>
			</up-form>
		</view>
	</view>
</template>

<script setup lang="ts">
import { ref, reactive, watch, getCurrentInstance, computed } from 'vue'
import { onLoad, onReady } from '@dcloudio/uni-app'
import { useStore } from '@/store'
import { sendMobile, bindMobile } from '@/api/login'
import { md5 } from '@/utils/md5'
import { getUserInfo } from '@/api/members'
import storage from '@/utils/storage'
import MyVerification from '@/components/verification/verification.vue'
import { getThemeStyle } from '@/utils/theme'
import { showLoading, hideLoading } from '@/utils/loading'

const store = useStore()
const themeStyle = computed(() => getThemeStyle(store.state.theme))
const { proxy } = getCurrentInstance()!

const phoneVerified = ref(false)
const verificationPassed = ref(false)
const codeForm = reactive({
	mobile: '',
	code: '',
	// 换绑手机号时后端要求验证支付密码，首轮不填，收到 34011 后再展示输入框
	walletPassword: '',
})
/** 是否需要支付密码：后端返回 34011 时置为 true */
const needWalletPassword = ref(false)
const codeTips = ref('')
const seconds = 69

const validateCodeForm = ref<any>(null)
const uCodeRef = ref<any>(null)
const verificationRef = ref<any>(null)

const codeRules = {
	mobile: [
		{
			validator: (_rule: any, value: string) => proxy.$u.test.mobile(value),
			message: '手机号码不正确',
			trigger: ['blur'],
		},
	],
	code: [
		{
			min: 4,
			max: 6,
			required: true,
			message: '请输入验证码',
			trigger: ['blur'],
		},
	],
}

onLoad(() => {})

onReady(() => {
	validateCodeForm.value?.setRules(codeRules)
})

watch(verificationPassed, (val) => {
	if (!val) return
	if (!uCodeRef.value?.canGetCode) {
		proxy.$u.toast('请倒计时结束后再发送')
		return
	}
	showLoading({ title: '正在获取验证码' })
	sendMobile(codeForm.mobile, 'BIND_MOBILE').then((res) => {
		if (store.state.isShowToast) hideLoading()
		if (res.data.success) {
			uCodeRef.value?.start()
		} else {
			uni.showToast({ title: res.data.message, duration: 2000, icon: 'none' })
			verificationPassed.value = false
			verificationRef.value?.getCode()
		}
	})
})

function onVerificationPassed(val: string) {
	verificationPassed.value = val === store.state.verificationKey
}

function submitBindMobile() {
	validateCodeForm.value?.validate((valid: boolean) => {
		if (!valid) return
		if (needWalletPassword.value && !codeForm.walletPassword) {
			uni.showToast({ title: '请输入支付密码', duration: 2000, icon: 'none' })
			return
		}
		const params: Record<string, string> = {
			mobile: codeForm.mobile,
			code: codeForm.code,
		}
		// 支付密码在库里是 BCrypt 存储，前端按 md5 提交（与收银台/提现同一口径）
		if (codeForm.walletPassword) {
			params.walletPassword = md5(codeForm.walletPassword)
		}
		bindMobile(params).then((res) => {
			// 34011：已有支付密码时换绑手机号必须先验支付密码（后端在短信校验前拦下，验证码未被消耗）
			if (res.data.code === 34011) {
				needWalletPassword.value = true
				uni.showToast({ title: '请先输入支付密码', duration: 2000, icon: 'none' })
				return
			}
			if (res.data.success) {
				phoneVerified.value = true
				getUserInfo().then((userRes) => {
					if (userRes.data.success) {
						storage.setUserInfo(userRes.data.result)
					}
					uni.showToast({ title: '绑定成功!', duration: 2000, icon: 'none' })
					setTimeout(() => {
						uni.navigateBack({ delta: 1 })
					}, 1000)
				})
			}
		})
	})
}

function onCodeTextChange(text: string) {
	codeTips.value = text
}

function onCodeCountdownEnd() {
	verificationPassed.value = false
	verificationRef.value?.getCode()
}

function requestSmsCode() {
	if (codeTips.value === '重新获取') {
		verificationRef.value?.error()
	}
	if (!proxy.$u.test.mobile(codeForm.mobile)) {
		uni.showToast({ title: '请输入正确手机号', icon: 'none' })
		return
	}
	if (!verificationPassed.value) {
		verificationRef.value?.error()
	}
}

function onCodeCountdownStart() {
	proxy.$u.toast('验证码已发送')
	verificationPassed.value = true
	verificationRef.value?.hide()
}
</script>

<style lang="scss" scoped>
@import url("@/pages/passport/login.scss");

::v-deep .u-form-item {
	margin: 40rpx 0;
}

.sendCode {
	::v-deep .u-form-item__body__right__content__slot {
		display: flex;
	}
}

.h2 {
	font-size: 40rpx;
	font-weight: bold;
}

/* #ifdef H5 */
page {
	background: #fff;
}
/* #endif */

.box {
	padding: 80rpx 0;
	border-radius: 20rpx;
}

.submit {
	background: $light-color;
}

.box-tips {
	margin: 0 72rpx;
}

.verification {
	font-size: 24rpx;
	color: #999;
	margin-top: 10rpx;
}
</style>
