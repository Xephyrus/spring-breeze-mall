<template>
  <div class="setting-page">
    <el-form
      ref="formValidateRef"
      label-width="150px"
      label-position="right"
      :model="formValidate"
      :rules="ruleValidate"
    >
      <div class="setting-section">
        <div class="section-title">积分赠送</div>
        <el-form-item label="消费1元赠送积分" prop="consumer">
          <el-input class="w400" type="number" v-model="formValidate.consumer">
            <template #append>积分</template>
          </el-input>
        </el-form-item>

        <el-form-item label="注册账号" prop="register">
          <el-input class="w400" type="number" v-model="formValidate.register">
            <template #append>积分</template>
          </el-input>
        </el-form-item>

        <el-form-item label="订单评价赠送积分" prop="comment">
          <el-input class="w400" type="number" v-model="formValidate.comment">
            <template #append>积分</template>
          </el-input>
        </el-form-item>
      </div>

      <div class="setting-section">
        <div class="section-title">签到奖励</div>
        <el-form-item label="每日签到积分" prop="signIn">
          <el-input class="w400" type="number" v-model="formValidate.signIn">
            <template #append>积分</template>
          </el-input>
        </el-form-item>

        <el-form-item
          class="label-item"
          v-for="(point, index) in formValidate.pointSettingItems"
          :key="index"
          :label="'签到设置' + (Number(index) + 1)"
        >
          <div class="label-item">
            <el-input-number :min="1" v-model="point.day" />
            <el-input-number :min="0" v-model="point.point" />
            <el-button plain type="danger" @click="delSign(point, Number(index))">删除</el-button>
            <span class="ml_10">
              签到
              <span class="theme_color">{{ point.day }}</span>
              天，赠送
              <span class="theme_color">{{ point.point }}</span>
              积分
            </span>
          </div>
        </el-form-item>
        <el-form-item label=" ">
          <div class="field-item">
            <el-button @click="addSign">新增签到</el-button>
            <span class="field-desc">
              连续签到满指定天数时，当天按规则赠送积分（替代当日基础签到积分），最多可添加4条
            </span>
          </div>
        </el-form-item>
      </div>

      <div class="submit-bar">
        <el-button type="primary" @click="submit('formValidate')">保存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import type { FormInstance, FormItemRule, FormRules } from "element-plus";
import { setSetting } from "@/api/index";
import { handleSubmit } from "./validate";

type PointSettingItem = { day?: number | null; point?: number | null };

type PointSettingForm = {
  consumer: string;
  register: string;
  comment: string;
  signIn: string;
  pointSettingItems: PointSettingItem[];
  [key: string]: string | PointSettingItem[];
};

type SettingApiResult = { success?: boolean; message?: string; result?: unknown };

const props = defineProps(["res", "type"]);

const ruleValidate = reactive<FormRules>({});

const formValidate = ref<PointSettingForm>({
  consumer: "",
  register: "",
  comment: "",
  signIn: "",
  pointSettingItems: [],
});

const result = ref<Record<string, unknown>>({});

// 模板 ref 与 data 同名会互相覆盖，改名 formValidateRef
const formValidateRef = ref<FormInstance | null>(null);

function submit(name: string) {
  // validate.js 的 handleSubmit 未去 vm 化，仍按 that.$refs[name] 取值，此处用表单 ref 构造同构对象
  handleSubmit({ $refs: { [name]: formValidateRef.value } }, name)
    .then(() => {
      setupSetting();
    })
    .catch(() => {});
}

function setupSetting() {
  setSetting(props.type, formValidate.value).then((res: SettingApiResult) => {
    if (res.success) {
      ElMessage.success("保存成功!");
    } else {
      ElMessage.error(res?.message || "保存失败");
    }
  });
}

function delSign(_item: PointSettingItem, index: number) {
  formValidate.value.pointSettingItems.splice(index, 1);
}

function addSign() {
  if (formValidate.value.pointSettingItems.length >= 4) {
    ElMessage.error("最多设置4项签到设置");
    return false;
  }
  formValidate.value.pointSettingItems.push({
    point: 0,
    day: formValidate.value.pointSettingItems.length,
  });
}

function init() {
  result.value = JSON.parse(props.res || "{}") as Record<string, unknown>;
  Object.keys(result.value).forEach((item) => {
    if (item == "pointSettingItems") {
      return;
    }
    result.value[item] = String(result.value[item] ?? "");
  });

  const parsed = result.value;
  formValidate.value = {
    ...formValidate.value,
    ...(parsed as Partial<PointSettingForm>),
    pointSettingItems: Array.isArray(parsed.pointSettingItems)
      ? (parsed.pointSettingItems as PointSettingItem[])
      : [],
  };

  Object.keys(formValidate.value).forEach((item) => {
    ruleValidate[item] = [
      {
        required: true,
        message: "请填写必填项",
        trigger: "blur",
      },
      {
        validator: (_rule: FormItemRule, value: number, callback: (e?: Error) => void) => {
          if (value < 0) {
            callback(new Error("不能输入负数！"));
          } else {
            callback();
          }
        },
        trigger: "change",
      },
    ];
  });
}

init();
</script>

<style lang="scss" scoped>
@import "./shared.scss";

.setting-page {
  padding: 16px 0;
}

.setting-section {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px 24px 4px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.field-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.field-desc {
  margin-top: 8px;
  color: #999;
  font-size: 12px;
  line-height: 1.4;
}

.label-item {
  display: flex;

  > .el-input-number {
    width: 120px;
    margin-right: 5px;
  }

  > .el-input-number:nth-last-of-type(1) {
    width: 180px;
    margin-right: 5px;
  }
}

// 覆盖共享样式里 :deep(.el-input) 的 200px !important，仅统一普通输入框宽度，签到规则行内的数字框不受影响
:deep(.el-input.w400) {
  width: 400px !important;
}

.submit-bar {
  text-align: center;
  margin: 24px 0 8px;
}
</style>
