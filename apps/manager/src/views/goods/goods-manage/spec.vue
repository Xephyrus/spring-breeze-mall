<template>
  <div class="goods-spec-page search">
    <!-- 顶部筛选 -->
    <el-card shadow="never" class="filter-card">
      <el-form
        ref="searchFormRef"
        :model="searchForm"
        inline
        label-width="80px"
        class="search-form"
        @keyup.enter="handleSearch"
      >
        <el-form-item label="规格名称" prop="specName">
          <el-input
            v-model="searchForm.specName"
            placeholder="请输入规格名称"
            clearable
            style="width: 200px"
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card mt_10">
      <list-action-bar>
        <el-button type="primary" @click="openAdd">新增规格</el-button>
        <template #right>
          <el-button @click="getDataList">刷新</el-button>
        </template>
      </list-action-bar>

      <el-table ref="tableRef" v-loading="loading" border stripe :data="data" style="width: 100%">
        <el-table-column prop="specName" label="规格名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="规格值" min-width="320">
          <template #default="{ row }">
            <div v-if="row" class="spec-value-tags">
              <el-tag
                v-for="(value, index) in previewValues(row.values)"
                :key="index"
                type="info"
                effect="plain"
              >
                {{ value }}
              </el-tag>
              <el-tag v-if="restValueCount(row.values) > 0" type="info" effect="plain">
                +{{ restValueCount(row.values) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="关联类目" width="110" align="center">
          <template #default="{ row }">
            <span v-if="row">{{ categoryCount(row.categoryIds) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <div v-if="row">
              <a class="link-text" @click="openEdit(row)">编辑</a>
              <span class="op-split">|</span>
              <a class="link-text" @click="remove(row)">删除</a>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap mt_10">
        <TablePager
          v-model:page="searchForm.pageNumber"
          v-model:size="searchForm.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[20, 50, 100]"
          @current-change="handleCurrentChange"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <!-- 新增 / 编辑规格 -->
    <el-dialog
      v-model="modalVisible"
      :title="modalTitle"
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        v-loading="detailLoading"
        :model="form"
        label-width="90px"
        :rules="formValidate"
      >
        <el-form-item label="规格名称" prop="specName">
          <el-input
            v-model="form.specName"
            placeholder="请输入规格名称，如：颜色、尺码"
            :maxlength="SPEC_NAME_MAX"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="规格值" prop="values">
          <div class="spec-value-editor">
            <div v-for="(item, index) in form.values" :key="index" class="spec-value-editor__row">
              <el-input
                v-model="item.value"
                placeholder="请输入规格值"
                :maxlength="SPEC_VALUE_MAX"
                clearable
                style="width: 320px"
              />
              <a class="link-text" @click="removeValueRow(index)">删除</a>
            </div>
            <el-button type="primary" link @click="addValueRow">新增规格值</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import ListActionBar from "@/components/list-action-bar.vue";
import { nextTick, reactive, ref } from "vue";
import { useTable } from "@/utils/use-table";
import {
  addSpecification,
  delSpecification,
  getSpecificationDetail,
  getSpecificationPage,
  updateSpecification,
} from "@/api/goods";
import { regular } from "@/utils/index";
import { ElMessage, ElMessageBox } from "element-plus";
import type { FormInstance } from "element-plus";
import type { FormRefLike, TableRefLike } from "@/types/el-refs";
import type { GoodsSpecRow } from "@/types/vo/goods";
import type { Id } from "@/types/api";

defineOptions({ name: "goodsSpec" });

/** Element Plus 校验回调 */
type ValidateCallback = (error?: Error) => void;

/** 规格值按行编辑，提交前统一过滤空行 */
type SpecValueRow = { value: string };

/** 规格弹窗表单 */
type SpecForm = {
  id?: Id;
  specName: string;
  values: SpecValueRow[];
};

/** 表格里最多直接铺几个规格值，其余折成 +N，避免长规格把行撑爆 */
const VALUE_PREVIEW_LIMIT = 6;

/** 与后端列定义对齐：spec_name varchar(64)、spec_value varchar(255)，前端先拦一道 */
const SPEC_NAME_MAX = 64;

const SPEC_VALUE_MAX = 255;

const searchFormRef = ref<FormRefLike | null>(null);

const tableRef = ref<TableRefLike | null>(null);

const formRef = ref<FormInstance | null>(null);

const modalVisible = ref(false);

const modalTitle = ref("");

const submitLoading = ref(false);

const detailLoading = ref(false);

/** 后端原有类目关联：本页不编辑类目，编辑时原样回传，避免后端按全量覆盖处理时把关联清空 */
const originCategoryIds = ref<string[]>([]);

const form = ref<SpecForm>({
  specName: "",
  values: [{ value: "" }],
});

const {
  loading,
  data,
  total,
  searchForm,
  getDataList,
  handleCurrentChange,
  handleSizeChange,
  handleSearch,
  resetSearch,
} = useTable<GoodsSpecRow>(getSpecificationPage, {
  pageSize: 20,
  form: { specName: "" },
});

/** 取一条规格值的文本：后端可能给字符串，表单行是 { value } 对象，两种都要认 */
function toValueText(item: unknown): string {
  if (item !== null && typeof item === "object" && "value" in item) {
    const raw = (item as { value?: unknown }).value;
    return typeof raw === "string" ? raw.trim() : "";
  }
  return typeof item === "string" ? item.trim() : "";
}

/** 规整规格值列表：去空白、去空项 */
function normalizeValues(values?: string[]): string[] {
  if (!Array.isArray(values)) return [];
  return values.map((item) => toValueText(item)).filter((text) => text.length > 0);
}

function previewValues(values?: string[]): string[] {
  return normalizeValues(values).slice(0, VALUE_PREVIEW_LIMIT);
}

function restValueCount(values?: string[]): number {
  return Math.max(normalizeValues(values).length - VALUE_PREVIEW_LIMIT, 0);
}

function categoryCount(categoryIds?: string[]): string {
  if (!Array.isArray(categoryIds) || categoryIds.length === 0) return "-";
  return `${categoryIds.length} 个`;
}

/** 规格值是一个数组，required 只能判断「非空数组」，逐项校验要自己写 */
function validateValues(_rule: unknown, value: unknown, callback: ValidateCallback): void {
  const texts = Array.isArray(value) ? value.map((item) => toValueText(item)) : [];
  const filled = texts.filter((text) => text.length > 0);
  if (filled.length === 0) {
    callback(new Error("请至少填写一个规格值"));
    return;
  }
  const tooLong = filled.some((text) => text.length > SPEC_VALUE_MAX);
  if (tooLong) {
    callback(new Error(`单个规格值不能超过${SPEC_VALUE_MAX}个字符`));
    return;
  }
  if (new Set(filled).size !== filled.length) {
    callback(new Error("规格值不能重复"));
    return;
  }
  callback();
}

const formValidate = reactive({
  specName: [
    regular.REQUIRED,
    {
      pattern: new RegExp(`^.{1,${SPEC_NAME_MAX}}$`),
      message: `规格名称不能超过${SPEC_NAME_MAX}个字符`,
    },
  ],
  values: [{ required: true, validator: validateValues, trigger: "change" }],
});

function toValueRows(values?: string[]): SpecValueRow[] {
  const texts = normalizeValues(values);
  return texts.length > 0 ? texts.map((text) => ({ value: text })) : [{ value: "" }];
}

function addValueRow(): void {
  form.value.values.push({ value: "" });
}

function removeValueRow(index: number): void {
  form.value.values.splice(index, 1);
  // 至少留一行，否则「新增规格值」按钮会孤零零贴在表单里，也没法触发表单校验
  if (form.value.values.length === 0) form.value.values.push({ value: "" });
}

function openAdd(): void {
  modalTitle.value = "新增规格";
  originCategoryIds.value = [];
  form.value = { specName: "", values: [{ value: "" }] };
  modalVisible.value = true;
  nextTick(() => formRef.value?.clearValidate?.());
}

function openEdit(row: GoodsSpecRow): void {
  modalTitle.value = "编辑规格";
  originCategoryIds.value = normalizeValues(row.categoryIds);
  form.value = { id: row.id, specName: row.specName ?? "", values: toValueRows(row.values) };
  modalVisible.value = true;
  nextTick(() => formRef.value?.clearValidate?.());
  if (row.id === undefined || row.id === "") return;
  loadDetail(row);
}

/** 列表行不一定带全量规格值，编辑时以详情接口为准 */
async function loadDetail(row: GoodsSpecRow): Promise<void> {
  const id = row.id;
  if (id === undefined || id === "") return;
  detailLoading.value = true;
  const res = await getSpecificationDetail(id).catch(() => null);
  detailLoading.value = false;
  if (!(res && res.success && res.result)) return;
  // 期间用户可能已关掉弹窗或改点了另一行，晚到的响应不能覆盖当前表单
  if (!modalVisible.value || String(form.value.id) !== String(id)) return;
  const detail = res.result;
  form.value = {
    id: detail.id ?? id,
    specName: detail.specName ?? row.specName ?? "",
    values: toValueRows(detail.values),
  };
  originCategoryIds.value = normalizeValues(detail.categoryIds);
}

function handleSubmit(): void {
  formRef.value?.validate((valid: boolean) => {
    if (!valid) return;
    const payload: Record<string, unknown> = {
      specName: form.value.specName.trim(),
      values: normalizeValues(form.value.values.map((item) => item.value)),
    };
    const isEdit = form.value.id !== undefined && form.value.id !== "";
    const request = isEdit
      ? updateSpecification({
          ...payload,
          id: form.value.id,
          categoryIds: originCategoryIds.value,
        })
      : addSpecification(payload);
    submitLoading.value = true;
    request
      .then((res) => {
        if (!(res && res.success)) return;
        ElMessage.success(isEdit ? "修改成功" : "新增成功");
        modalVisible.value = false;
        getDataList();
      })
      .finally(() => {
        submitLoading.value = false;
      });
  });
}

function remove(row: GoodsSpecRow): void {
  const name = row.specName || "";
  ElMessageBox.confirm(`确认删除规格「${name}」？删除后不可恢复。`, "确认删除", {
    type: "warning",
    confirmButtonText: "删除",
    cancelButtonText: "取消",
  })
    .then(() => {
      if (row.id === undefined || row.id === "") return null;
      return delSpecification(row.id).then((res) => {
        if (res && res.success) {
          ElMessage.success("删除成功");
          getDataList();
        }
      });
    })
    .catch(() => {});
}
</script>

<style lang="scss" scoped>
.goods-spec-page {
  .filter-card {
    .search-form {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      margin-bottom: 0;

      :deep(.el-form-item) {
        margin-bottom: 0;
        margin-right: 16px;
      }
    }
  }

  .spec-value-tags {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px;
  }

  .pagination-wrap {
    display: flex;
    justify-content: flex-end;
  }
}

.spec-value-editor {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;

  &__row {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}
</style>
