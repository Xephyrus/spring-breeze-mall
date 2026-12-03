<template>
  <div class="member-recycle-page search">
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
        <el-form-item label="手机号" prop="mobile">
          <el-input
            v-model="searchForm.mobile"
            placeholder="请输入会员手机号"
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
        <span class="recycle-tip">这里的会员已被删除，可恢复或彻底删除</span>
        <template #right>
          <el-button @click="getDataList">刷新</el-button>
        </template>
      </list-action-bar>

      <el-table ref="tableRef" v-loading="loading" border stripe :data="data" style="width: 100%">
        <el-table-column label="会员" min-width="220">
          <template #default="{ row }">
            <div v-if="row" class="member-cell">
              <el-avatar :size="32" :src="row.face || undefined">
                {{ avatarFallback(row) }}
              </el-avatar>
              <div class="member-cell__info">
                <span class="member-name">{{ memberName(row) }}</span>
                <span v-if="showUsername(row)" class="member-meta">{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="手机号" min-width="140">
          <template #default="{ row }">
            <span v-if="row">{{ row.mobile || "-" }}</span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="170">
          <template #default="{ row }">
            <span v-if="row">{{ row.createTime || "-" }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div v-if="row">
              <a class="link-text" @click="restore(row)">恢复</a>
              <span class="op-split">|</span>
              <a class="link-text danger-text" @click="purge(row)">彻底删除</a>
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
  </div>
</template>

<script setup lang="ts">
import ListActionBar from "@/components/list-action-bar.vue";
import { ref } from "vue";
import { useTable } from "@/utils/use-table";
import { getMemberRecyclePage, purgeMember, restoreMember } from "@/api/member";
import { ElMessage, ElMessageBox } from "element-plus";
import type { FormRefLike, TableRefLike } from "@/types/el-refs";
import type { MemberRecycleRow } from "@/types/vo/member";

defineOptions({ name: "memberRecycle" });

const searchFormRef = ref<FormRefLike | null>(null);

const tableRef = ref<TableRefLike | null>(null);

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
} = useTable<MemberRecycleRow>(getMemberRecyclePage, {
  pageSize: 20,
  form: { mobile: "" },
});

/** 主展示名：昵称优先，没有昵称就退回用户名 */
function memberName(row: MemberRecycleRow): string {
  return row.nickName || row.username || "-";
}

/** 已有昵称时把用户名作为副标题，方便运营对着手机号核对 */
function showUsername(row: MemberRecycleRow): boolean {
  return Boolean(row.nickName && row.username && row.username !== row.nickName);
}

/** 无头像时用名字首字兜底，避免一片空白头像 */
function avatarFallback(row: MemberRecycleRow): string {
  const name = row.nickName || row.username || "会员";
  return name.slice(0, 1);
}

function restore(row: MemberRecycleRow): void {
  if (row.id === undefined || row.id === "") return;
  restoreMember(row.id)
    .then((res) => {
      if (!(res && res.success)) return;
      ElMessage.success("恢复成功");
      getDataList();
    })
    .catch(() => {});
}

function purge(row: MemberRecycleRow): void {
  const name = memberName(row);
  ElMessageBox.confirm(
    `彻底删除后，会员「${name}」的账号及相关数据将被永久清除，且无法恢复。确认继续？`,
    "彻底删除",
    {
      type: "warning",
      confirmButtonText: "彻底删除",
      cancelButtonText: "取消",
      confirmButtonClass: "el-button--danger",
    },
  )
    .then(() => {
      if (row.id === undefined || row.id === "") return null;
      return purgeMember(row.id).then((res) => {
        if (res && res.success) {
          ElMessage.success("已彻底删除");
          getDataList();
        }
      });
    })
    .catch(() => {});
}
</script>

<style lang="scss" scoped>
.member-recycle-page {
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

  .recycle-tip {
    font-size: 12px;
    color: #909399;
  }

  .member-cell {
    display: flex;
    align-items: center;
    gap: 10px;

    &__info {
      display: flex;
      flex-direction: column;
      line-height: 1.4;
    }
  }

  .member-name {
    color: #303133;
    font-weight: 600;
  }

  .member-meta {
    font-size: 12px;
    color: #909399;
  }

  .danger-text {
    color: #f56c6c;
  }

  .pagination-wrap {
    display: flex;
    justify-content: flex-end;
  }
}
</style>
