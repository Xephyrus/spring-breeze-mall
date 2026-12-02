<template>
  <div class="search seckill">
    <el-card>
      <el-form
        ref="searchFormRef"
        :model="searchForm"
        inline
        label-width="70px"
        class="search-form"
        @keyup.enter="handleSearch"
      >
        <el-form-item label="活动名称" prop="promotionName">
          <el-input
            v-model="searchForm.promotionName"
            placeholder="请输入活动名称"
            clearable
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="活动状态" prop="promotionStatus">
          <el-select
            v-model="searchForm.promotionStatus"
            placeholder="请选择"
            clearable
            style="width: 240px"
          >
            <el-option label="未开始" value="NEW" />
            <el-option label="已开始/上架" value="START" />
            <el-option label="已结束/下架" value="END" />
            <el-option label="紧急关闭/作废" value="CLOSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动时间">
          <el-date-picker
            v-model="selectDate"
            type="daterange"
            clearable
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="search-btn" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table
        ref="table"
        v-loading="loading"
        border
        :data="data"
        class="mt_10"
        style="width: 100%"
      >
        <el-table-column
          prop="promotionName"
          label="活动名称"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="applyEndTime" label="申请截止时间" width="180" />
        <el-table-column label="活动状态" width="110">
          <template #default="{ row }">
            <el-tag v-if="row" :type="promotionStatusTagType(row.promotionStatus)">
              {{ promotionStatusText(row.promotionStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="seckillRule"
          label="申请规则"
          min-width="120"
          show-overflow-tooltip
        />
        <el-table-column label="操作" width="120" align="right" fixed="right">
          <template #default="{ row }">
            <template v-if="row">
              <a
                v-if="row.promotionStatus === 'NEW'"
                class="link-text"
                @click="manage(row)"
              >
                管理
              </a>
              <a v-else class="link-text" @click="view(row)">查看</a>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt_10" style="display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="searchForm.pageNumber"
          v-model:page-size="searchForm.pageSize"
          :page-sizes="[20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          size="small"
          @current-change="changePage"
          @size-change="changePageSize"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { seckillList } from "@/api/promotion";

defineOptions({ name: "seckill" });

const router = useRouter();

/** 秒杀活动行 */
interface SeckillRow {
  id?: string | number;
  promotionName?: string;
  promotionStatus?: string;
  startTime?: string | number;
  endTime?: string | number;
  [key: string]: unknown;
}

/** 查询表单 */
interface SeckillQuery {
  pageNumber: number;
  pageSize: number;
  sort: string;
  order: string;
  promotionName?: string;
  promotionStatus?: string;
  startTime?: number | null;
  endTime?: number | null;
  [key: string]: unknown;
}

type TagType = "info" | "success" | "danger" | "warning" | "primary";

const selectDate = ref<Date[]>([]);

const loading = ref(true);

const searchForm = reactive<SeckillQuery>({
  pageNumber: 1,
  pageSize: 20,
  sort: "createTime",
  order: "desc",
  promotionName: "",
  promotionStatus: "",
});

const data = ref<SeckillRow[]>([]);

const total = ref(0);

// searchFormRef：模板 ref 改名避免与顶层变量互相覆盖
const searchFormRef = ref(null);

onMounted(() => {
  init();
});

function promotionStatusText(status?: string | null): string {
  const map: Record<string, string> = {
    NEW: "未开始",
    START: "已开始",
    END: "已结束",
    CLOSE: "已关闭",
  };
  if (!status) return "未知";
  return map[status] || "未知";
}

function promotionStatusTagType(status?: string | null): TagType {
  const map: Record<string, TagType> = {
    NEW: "info",
    START: "success",
    END: "danger",
    CLOSE: "danger",
  };
  if (!status) return "danger";
  return map[status] || "danger";
}

function init() {
  getDataList();
}

function changePage(v: number): void {
  searchForm.pageNumber = v;
  getDataList();
}

function changePageSize(v: number): void {
  searchForm.pageNumber = 1;
  searchForm.pageSize = v;
  getDataList();
}

function handleSearch() {
  searchForm.pageNumber = 1;
  searchForm.pageSize = 20;
  getDataList();
}

function view(v: SeckillRow): void {
  router.push({
    name: "seckill-goods",
    query: { id: String(v.id ?? ""), mode: "view" },
  });
}

function manage(v: SeckillRow): void {
  router.push({ name: "seckill-goods", query: { id: String(v.id ?? "") } });
}

function getDataList() {
  loading.value = true;
  if (selectDate.value && selectDate.value[0] && selectDate.value[1]) {
    searchForm.startTime = new Date(selectDate.value[0]).getTime();
    searchForm.endTime = new Date(selectDate.value[1]).getTime();
  } else {
    searchForm.startTime = null;
    searchForm.endTime = null;
  }
  seckillList(searchForm)
    .then((res) => {
      if (res.success) {
        const page = res.result as { records?: SeckillRow[]; total?: number } | undefined;
        data.value = page?.records ?? [];
        total.value = page?.total ?? 0;
      }
    })
    .finally(() => {
      loading.value = false;
    });
}
</script>

<style lang="scss" scoped>
.link-text {
  color: #409eff;
  cursor: pointer;
  text-decoration: none;
  margin-right: 5px;
}
.op-split {
  margin: 0 8px;
  color: #dcdee2;
}
.mt_10 {
  margin-top: 10px;
}
</style>
