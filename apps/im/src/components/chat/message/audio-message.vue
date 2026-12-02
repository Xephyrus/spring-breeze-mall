<template>
  <div class="audio-message">
    <div class="videodisc">
      <div class="disc" :class="{ play: isPlay }" @click="toPlay">
        <legacy-el-icon v-if="loading" name="el-icon-loading" />
        <legacy-el-icon v-else-if="isPlay" name="el-icon-video-pause" />
        <legacy-el-icon v-else name="el-icon-video-play" />
        <audio
          ref="audio"
          type="audio/mp3"
          :src="src"
          @timeupdate="timeupdate"
          @ended="ended"
          @canplay="canplay"
        ></audio>
      </div>
    </div>
    <div class="detail">
      <div class="text">
        <legacy-el-icon name="el-icon-service" />
        <span>{{ getCurrDuration }} / {{ getTotalDuration }}</span>
      </div>
      <div class="process">
        <el-progress :percentage="progress" :show-text="false" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";

defineOptions({ name: "AudioMessage" });

defineProps({
  src: {
    type: String,
    default: "",
  },
});

function formatSeconds(value: number | string) {
  // 语音时长格式化：<60s 显示 mm:ss，>=1h 显示 h:mm:ss
  // 原实现用 `10 > theTime > 0` 判断补零（JS 里等价于 (10>theTime) > 0，恒为 true），
  // 会把 15 秒格式化成 "0:015"；这里按总秒数重新算，顺带修掉 60 秒/60 分钟的边界问题。
  const total = Math.max(0, parseInt(String(value)) || 0);
  const hours = Math.floor(total / 3600);
  const minutes = Math.floor((total % 3600) / 60);
  const seconds = total % 60;
  const pad2 = (n: number) => (n < 10 ? "0" + n : "" + n);
  const mmss = pad2(minutes) + ":" + pad2(seconds);
  return hours > 0 ? hours + ":" + mmss : mmss;
}

const loading = ref(true);

const isPlay = ref(false);

const duration = ref(0);

const currentTime = ref(0);

const progress = ref(0);

const audio = ref<HTMLAudioElement | null>(null);

const getTotalDuration = computed(() => formatSeconds(duration.value));

const getCurrDuration = computed(() => formatSeconds(currentTime.value));

function toPlay() {
  if (loading.value) {
    return;
  }

  const audioEl = audio.value;
  if (!audioEl) return;
  if (isPlay.value) {
    audioEl.pause();
  } else {
    audioEl.play();
  }
  isPlay.value = !isPlay.value;
}

// 当目前的播放位置已更改时
function timeupdate() {
  const audioEl = audio.value;
  if (!audioEl) return;
  currentTime.value = audioEl.currentTime;
  progress.value = (audioEl.currentTime / audioEl.duration) * 100;
}

// 当浏览器可以播放音频/视频时
function canplay() {
  if (!audio.value) return;
  duration.value = audio.value.duration;
  loading.value = false;
}

// 当目前的播放列表已结束时
function ended() {
  isPlay.value = false;
}
</script>
<style scoped lang="scss">
.audio-message {
  width: 200px;
  height: 60px;
  border-radius: 5px;
  background: #ffffff;
  display: flex;
  align-items: center;
  border: 1px solid #03a9f4;
  overflow: hidden;

  > div {
    height: 100%;
  }

  .videodisc {
    flex-basis: 60px;
    flex-shrink: 0;
    display: flex;
    justify-content: center;
    align-items: center;
    .disc {
      width: 42px;
      height: 42px;
      background: #e9e5e5;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      cursor: pointer;
      transition: ease 0.5;

      &.play {
        background: #ff5722;
        box-shadow: 0 0 4px 0px #f76a3e;
      }

      i {
        font-size: 24px;
      }

      &:active i {
        transform: scale(1.1);
      }
    }
  }

  .detail {
    flex: 1 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    padding-top: 10px;

    .text {
      width: 90%;
      font-size: 12px;
      i {
        margin-right: 5px;
      }
    }

    .process {
      padding-top: 10px;
      height: 20px;
      width: 90%;
    }
  }
}
</style>
