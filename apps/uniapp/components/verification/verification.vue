<template>
  <view>
    <view
      v-if="!state.hidden"
      class="flex-row-center"
      :style="{ top: state.panelTop }"
      style="width: 750rpx; position: fixed; z-index: 100; left: 0; background-color: #ffffff; padding: 40rpx 0"
    >
      <view class="flex-column-center">
        <movable-area
          class="flex"
          style="width: 100%"
          animation="false"
          :style="{ height: state.originalHeight }"
        >
          <movable-view
            scale-value="1"
            animation="false"
            damping="5000"
            :x="state.moveX"
            :style="{
              height: state.sliderHeight,
              width: state.sliderWidth,
              'z-index': 101,
            }"
            direction="horizontal"
          >
            <image
              :src="state.puzzleImage"
              class="image"
              mode="aspectFit"
              :style="{
                height: state.sliderHeight,
                width: state.sliderWidth,
                'margin-top': state.puzzleOffsetY,
              }"
            ></image>
          </movable-view>
          <image
            :src="state.backgroundImage"
            mode="aspectFit"
            :style="{ height: state.originalHeight, width: state.originalWidth }"
            style="border-radius: 24rpx"
          ></image>
        </movable-area>

        <movable-area class="v-track" animation="false">
          <view class="v-fill" :style="{ width: fillWidth }"></view>
          <text class="v-track-text" :style="{ color: state.hintColor }">{{
            state.trackHint
          }}</text>
          <movable-view
            scale-value="1"
            animation="false"
            damping="50"
            :x="state.handleNudge"
            class="v-handle"
            :style="handleStyle"
            direction="horizontal"
            @change="moveChange"
            @touchend="end"
          >
            <u-icon
              color="#ffffff"
              size="38"
              v-if="state.verifyIdle"
              name="arrow-right"
            ></u-icon>
            <u-icon color="#ffffff" size="38" v-else name="reload"></u-icon>
          </movable-view>
        </movable-area>

        <view class="v-foot">
          <view class="v-icon-btn" @click="getCode">
            <u-icon color="#888888" size="32" name="reload"></u-icon>
          </view>
          <view class="v-icon-btn" @click="hide">
            <u-icon color="#888888" size="30" name="close"></u-icon>
          </view>
        </view>
        <view class="v-mark">
          <text class="cuIcon-safe v-mark-icon"></text>
          <text>Breeze-FRAMEWORK 安全验证</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { reactive, computed } from 'vue'
import { useStore } from '@/store'
import api from '@/config/api'
import storage from '@/utils/storage'
import uuid from '@/utils/uuid-modified'

const emit = defineEmits(['send'])
const props = withDefaults(defineProps<{
  height?: string
  width?: string
  left?: string
  top?: string
  business?: string
  apiType?: string
}>(), {
  height: '80rpx',
  width: '350rpx',
  left: '180rpx',
  top: '30rpx',
  business: 'LOGIN',
  apiType: 'buyer'
})

const sliderBaseUrl = computed(() => {
  return props.apiType === 'store' ? api.store : api.buyer
})

const store = useStore()
// 窗口尺寸统一走 getWindowInfo（getSystemInfoSync 已废弃）
const win = uni.getWindowInfo()
const l = win.screenWidth / 750

const mainColor = computed(() => store.getters.mainColor)
const fillWidth = computed(() => `${state.moveX + 42 * l}px`)
const handleStyle = computed(() => {
  const glow = /^#[0-9a-fA-F]{6}$/.test(mainColor.value)
    ? mainColor.value + '59'
    : 'rgba(0, 0, 0, 0.18)'
  return { background: mainColor.value, boxShadow: `0 6rpx 20rpx ${glow}` }
})
const state = reactive({
  key: '',
  verified: false,
  hidden: true,
  hintColor: '#838383',
  /** 失败后微调手柄位置，强制 movable-view 复位 */
  handleNudge: 0,
  trackHint: '拖动滑块已完成拼图',
  captchaCode: '',
  distanceRatio: 0,
  movePos: 0,
  moveX: 0,
  originalHeight: '',
  originalWidth: '',
  sliderHeight: '',
  sliderWidth: '',
  panelTop: 0 as number | string,
  backgroundImage: '',
  puzzleImage: '',
  verifyIdle: true,
  puzzleOffsetY: '',
})

state.panelTop = win.screenHeight / 2 - 200 + 'px'
getCode()

function show() {
  state.hidden = false
}

function hide() {
  if (!state.verified) {
    state.hidden = !state.hidden
  }
}

function error() {
  state.verified = false
  state.hidden = false
  state.moveX = 0
  state.movePos = 0
}

function getCode() {
  state.hintColor = '#b3afae'
  state.trackHint = '图片加载中...'
  if (!storage.getUuid()) {
    storage.setUuid((uuid as any).v1())
  }
  uni.request({
    url: sliderBaseUrl.value + '/common/slider/' + props.business,
    header: {
      uuid: storage.getUuid()
    },
    success: (res: any) => {
      state.hintColor = '#838383'
      state.trackHint = '拖动滑块以完成拼图'
      const data = res.data.result

      state.backgroundImage = data.backImage
      state.puzzleImage = data.slidingImage
      state.puzzleOffsetY = data.randomY * 1.8 + 'rpx'
      state.originalHeight = data.originalHeight * 1.8 + 'rpx'
      state.originalWidth = data.originalWidth * 1.8 + 'rpx'
      state.sliderHeight = data.sliderHeight * 1.8 + 'rpx'
      state.sliderWidth = data.sliderWidth * 1.8 + 'rpx'
      state.distanceRatio = 1 / (1.8 * l)
      state.captchaCode = data.capcode
      state.key = data.key
      store.state.verificationKey = data.key
    }
  })
}

function end() {
  state.verifyIdle = false
  uni.request({
    method: 'POST',
    url:
      sliderBaseUrl.value +
      '/common/slider/' +
      props.business +
      '?xPos=' +
      parseInt(String(state.movePos * state.distanceRatio)),
    header: {
      uuid: storage.getUuid()
    },
    success: (res: any) => {
      state.verifyIdle = true
      if (res.data.result == false) {
        res.data.result = false
      } else {
        res.data.result = true
      }

      if (res.data && res.data.result) {
        emit('send', state.key)
        hide()
        state.verified = true
      } else {
        getCode()
        state.handleNudge = state.handleNudge == 1 ? 0 : 1
      }
    },
    fail: () => {
      uni.showToast({ title: '连接服务器失败', icon: 'none' })
    }
  })
}

function moveChange(e: any) {
  state.moveX = e.detail.x
  state.movePos = e.detail.x
}

defineExpose({
  show,
  hide,
  error,
  getCode,
})
</script>

<style lang="scss" scoped>
/* animation.css / icon.css 里用了 `[class*=animation-]`、`[class*="cuIcon-"]` 这类
 * 属性选择器；微信小程序把组件 wxss 里的属性选择器/标签选择器/ID 选择器一律拒绝
 * （控制台报 Some selectors are not allowed in component wxss）。
 * 这两份是全局工具样式（动画 keyframes + cuIcon 字体），已改到 App.vue 全局引入。 */

.v-track {
  position: relative;
  width: 100%;
  height: 84rpx;
  margin-top: 36rpx;
  background-color: #f7f7f8;
  border-radius: 42rpx;
}

.v-fill {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  background-color: #ffe9e5;
  border-radius: 42rpx;
}

.v-track-text {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  line-height: 84rpx;
  text-align: center;
  font-size: 26rpx;
  letter-spacing: 2rpx;
}

.v-handle {
  width: 84rpx;
  height: 84rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.v-foot {
  display: flex;
  flex-direction: row;
  justify-content: flex-end;
  width: 100%;
  margin-top: 28rpx;
}

.v-icon-btn {
  width: 68rpx;
  height: 68rpx;
  border-radius: 50%;
  background-color: #f4f4f5;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 24rpx;
}

.v-mark {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  margin-top: 32rpx;
  font-size: 22rpx;
  color: #d2d2d2;
}

.v-mark-icon {
  margin-right: 8rpx;
  font-size: 22rpx;
  color: #d9d9d9;
}
.flex {
  display: flex;
}

.flex-column-center {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.flex-row-center {
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
}

</style>
