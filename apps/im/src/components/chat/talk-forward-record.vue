<template>
  <div class="lum-dialog-mask" v-show="isShow">
    <el-container class="lum-dialog-box" v-outside="close">
      <el-header class="no-padding header" height="60px">
        <p>会话记录 ({{ records.length }})</p>
        <p class="tools">
          <legacy-el-icon name="el-icon-close" @click="close" />
        </p>
      </el-header>
      <el-main class="no-padding main" v-loading="loading">
        <el-scrollbar class="full-height" tag="section" :native="false">
          <div v-for="record in records" :key="record.id" class="message-group">
            <div class="left-box">
              <el-avatar
                fit="contain"
                shape="square"
                :size="30"
                :src="record.avatar"
              />
            </div>

            <div class="right-box">
              <div class="msg-header">
                <span class="name">
                  {{
                    record.nicknameRemarks
                      ? record.nicknameRemarks
                      : record.nickname
                  }}
                </span>
                <el-divider direction="vertical" />
                <span class="time">{{ record.createdAt }}</span>
              </div>

              <!-- 文本消息 -->
              <text-message
                v-if="record.msgType == 1"
                :content="record.content"
              />

              <!-- 文件 - 图片消息 -->
              <image-message
                v-else-if="record.msgType == 2 && record.file?.fileType == 1"
                :src="record.file?.fileUrl"
              />

              <!-- 文件 - 音频消息 -->
              <audio-message
                v-else-if="record.msgType == 2 && record.file?.fileType == 2"
                :src="record.file?.fileUrl"
              />

              <!-- 文件 - 视频消息 -->
              <video-message
                v-else-if="record.msgType == 2 && record.file?.fileType == 3"
              />

              <!-- 文件 - 其它格式文件 -->
              <file-message
                v-else-if="record.msgType == 2 && record.file?.fileType == 4"
                :file="record.file ?? {}"
                :recordId="record.id"
              />

              <!-- 代码块消息 -->
              <code-message
                v-else-if="record.msgType == 4"
                :code="record.codeBlock?.code"
                :lang="record.codeBlock?.codeLang"
              />

              <div v-else class="other-message">未知消息类型</div>
            </div>
          </div>
        </el-scrollbar>
      </el-main>
    </el-container>
  </div>
</template>
<script setup lang="ts">
import { asArray, asVo, type ForwardRecord } from "@/types/vo";
import { ref } from 'vue'
import { ServeGetForwardRecords } from '@/api/chat'

defineOptions({ name: 'TalkForwardRecord' })

const recordId = ref(0)
const records = ref<ForwardRecord[]>([])
const loading = ref(false)
const isShow = ref(false)

// 由父组件通过 ref 调用（如 ForwardMessage），必须暴露
const open = (id: string | number) => {
  if (id !== recordId.value) {
    recordId.value = id as number
    records.value = []
    loadRecords()
  }

  isShow.value = true
}

const close = () => {
  isShow.value = false
}

const loadRecords = () => {
  loading.value = true
  ServeGetForwardRecords({
    recordId: recordId.value,
  })
    .then(res => {
      if (res.code == 200) {
        const payload = res.data as { rows?: unknown } | undefined
        records.value = asArray<ForwardRecord>(payload?.rows)
      }
    })
    .finally(() => {
      loading.value = false
    })
}

defineExpose({ open })
</script>
<style lang="scss" scoped>
.lum-dialog-mask {
  z-index: 99999;
}

.lum-dialog-box {
  width: 500px;
  max-width: 500px;
  height: 600px;
}

:deep(.el-scrollbar__wrap ) {
  overflow-x: hidden;
}

@import '@/assets/css/talk/talk-records.scss';
</style>
