<template>
  <div>
    <div class="vote-message">
      <div class="vote-from">
        <div class="vheader">
          <p>
            {{ answerMode == 1 ? "[多选投票]" : "[单选投票]" }}
            <legacy-el-icon
              v-show="isVote"
              class="pointer"
              :name="refresh ? 'el-icon-loading' : 'el-icon-refresh'"
              title="刷新投票结果"
              @click="loadRefresh"
            />
          </p>
          <p>{{ title }}</p>
        </div>

        <template v-if="isVote">
          <div class="vbody">
            <div class="vote-view" v-for="option in options" :key="option.value">
              <p class="vote-option">{{ option.value }}. {{ option.text }}</p>
              <p class="vote-census">
                {{ option.num }} 票 {{ option.progress }}%
              </p>
              <p class="vote-progress">
                <el-progress
                  :show-text="false"
                  :percentage="parseInt(String(option.progress))"
                />
              </p>
            </div>
          </div>
          <div class="vfooter vote-view">
            <p>应参与人数：{{ answerNum }} 人</p>
            <p>实际参与人数：{{ answeredNum }} 人</p>
          </div>
        </template>
        <template v-else>
          <div class="vbody">
            <p
              class="option"
              v-for="(option, index) in options"
              :key="option.value"
            >
              <el-checkbox
                v-model="option.isChecked"
                @change="toSelect2(option)"
              />
              <span @click="toSelect(option, index)" style="margin-left: 10px">
                {{ option.value }} 、{{ option.text }}
              </span>
            </p>
          </div>
          <div class="vfooter">
            <el-button plain round @click="toVote">
              {{ isUserVote ? "立即投票" : "请选择进行投票" }}
            </el-button>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { ServeConfirmVoteHandle } from "@/api/chat";
import { useUserStore } from "@/stores/user";
import type { PropType } from "vue";
import { asVo, type VotePayload, type VoteStatistics } from "@/types/vo";

defineOptions({ name: "VoteMessage" });

type VoteOption = {
  value: string | number;
  text: string;
  isChecked: boolean | string | number;
  num: number;
  progress: string | number;
};

const props = defineProps({
  vote: {
    type: Object as PropType<VotePayload>,
    required: true,
  },
  recordId: {
    type: Number,
    required: true,
  },
});

const userStore = useUserStore();

const answerMode = ref(0);
const title = ref("啊谁叫你打开你卡沙发那,那就是看、卡收纳是你");
const radioValue = ref("");
const options = ref<VoteOption[]>([]);
const isVote = ref(false);
const answerNum = ref(0);
const answeredNum = ref(0);
const refresh = ref(false);

const isUserVote = computed(() => {
  return options.value.some((iten) => {
    return iten.isChecked;
  });
});

function loadRefresh() {
  refresh.value = true;

  setTimeout(() => {
    refresh.value = false;
  }, 500);
}

function updateStatistics(data: VoteStatistics) {
  const count = Number(data.count ?? 0);
  const counts = data.options ?? {};
  options.value.forEach((option) => {
    const num = Number(counts[String(option.value)] ?? 0);
    option.num = num;

    if (count > 0) {
      option.progress = (num / count) * 100;
    }
  });
}

function toSelect(option: VoteOption, index: number) {
  if (answerMode.value == 0) {
    options.value.forEach((option) => {
      option.isChecked = false;
    });
  }

  options.value[index].isChecked = !option.isChecked;
}

function toSelect2(option: VoteOption) {
  if (answerMode.value == 0) {
    options.value.forEach((item) => {
      if (option.value == item.value) {
        item.isChecked = option.isChecked;
      } else {
        item.isChecked = false;
      }
    });
  }
}

function toVote() {
  if (isUserVote.value == false) {
    return false;
  }

  const items: Array<string | number> = [];
  options.value.forEach((item) => {
    if (item.isChecked) {
      items.push(item.value);
    }
  });

  ServeConfirmVoteHandle({
    recordId: props.recordId,
    options: items.join(","),
  }).then((res) => {
    if (res.code == 200) {
      isVote.value = true;
      updateStatistics(asVo<VoteStatistics>(res.result));
    }
  });
}

// 原 created() 生命周期逻辑
const userId = userStore.id;
const { detail, statistics, voteUsers } = props.vote;

answerMode.value = Number(detail?.answerMode ?? 0);
answerNum.value = Number(detail?.answerNum ?? 0);
answeredNum.value = Number(detail?.answeredNum ?? 0);

for (const item of detail?.answerOption ?? []) {
  options.value.push({
    value: item.key ?? "",
    text: item.value ?? "",
    isChecked: false,
    num: 0,
    progress: "00.0",
  });
}

isVote.value = (voteUsers ?? []).some((value) => {
  return value == userId;
});

updateStatistics(statistics ?? {});
</script>
<style lang="scss" scoped>
.vote-message {
  width: 300px;
  min-height: 150px;
  border: 1px solid #eceff1;
  box-sizing: border-box;
  border-radius: 5px;
  overflow: hidden;

  .vote-from {
    width: 100%;

    .vheader {
      min-height: 50px;
      background: #4e83fd;
      padding: 8px;
      position: relative;
      p {
        margin: 3px 0;
        &:first-child {
          color: rgb(245, 237, 237);
          font-size: 13px;
          margin-bottom: 8px;
        }

        &:last-child {
          color: white;
        }
      }

      &::before {
        content: "投票";
        position: absolute;
        font-size: 60px;
        color: white;
        opacity: 0.1;
        top: -5px;
        right: 10px;
      }
    }

    .vbody {
      min-height: 80px;
      width: 100%;
      padding: 5px 15px;
      box-sizing: border-box;
      .option {
        margin: 14px 0px;
        font-size: 13px;
        span {
          cursor: pointer;
          user-select: none;
          line-height: 22px;
        }

        .el-radio {
          margin-right: 0;
          .el-radio__label {
            padding-left: 5px;
          }
        }
      }
      margin-bottom: 10px;
    }

    .vfooter {
      height: 55px;
      text-align: center;
      box-sizing: border-box;

      .el-button {
        width: 80%;
        font-weight: 400;
      }

      &.vote-view {
        display: flex;
        flex-direction: column;
        justify-content: flex-start;
        align-items: flex-start;
        padding-left: 15px;

        p {
          border-left: 2px solid #2196f3;
          padding-left: 5px;
        }
      }
    }
  }

  .vote-view {
    width: 100%;
    min-height: 30px;
    margin: 15px 0;
    box-sizing: border-box;

    > p {
      margin: 6px 0px;
      font-size: 13px;
    }

    .vote-option {
      min-height: 20px;
      line-height: 20px;
    }

    .vote-census {
      height: 20px;
      line-height: 20px;
    }
  }
}
</style>
