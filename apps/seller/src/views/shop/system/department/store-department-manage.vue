<template>
  <div class="search">
    <el-card>
      <div class="operation">
        <el-button type="primary" @click="openAdd('0')">添加部门</el-button>
        <el-button @click="delAll">批量删除</el-button>
        <el-button @click="getList">刷新</el-button>
      </div>
      <el-table
        v-loading="loading"
        :data="data"
        row-key="id"
        border
        default-expand-all
        @selection-change="onSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="title" label="部门名称" min-width="180" />
        <el-table-column label="上级部门" min-width="140">
          <template #default="{ row }">{{ parentTitle(row) }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序值" width="90" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="170" align="center" />
        <el-table-column prop="updateTime" label="修改时间" width="170" align="center" />
        <el-table-column label="操作" width="200" align="right" fixed="right">
          <template #default="{ row }">
            <a class="link-text" @click="openAdd(row.id)">添加子级</a>
            <span class="op-split">|</span>
            <a class="link-text" @click="openEdit(row)">编辑</a>
            <span class="op-split">|</span>
            <a class="link-text" @click="delOne(row)">删除</a>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="modalVisible"
      :title="modalTitle"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" label-width="85px" :rules="formValidate">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'title', children: 'children' }"
            node-key="id"
            check-strictly
            default-expand-all
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item v-if="modalType === 1" label="选择角色">
          <el-select
            v-model="selectedRole"
            multiple
            :loading="roleLoading"
            placeholder="请选择角色"
            style="width: 100%"
          >
            <el-option
              v-for="item in roles"
              :key="item.id ?? item.roleName ?? ''"
              :label="String(item.roleName ?? item.name ?? '')"
              :value="String(item.id ?? '')"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序值" prop="sortOrder">
          <el-tooltip placement="right" content="值越小越靠前，支持小数">
            <el-input-number v-model="form.sortOrder" :max="1000" :min="0" />
          </el-tooltip>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import {
  initDepartment,
  addDepartment,
  editDepartment,
  deleteDepartment,
  getUserByDepartmentId,
  getRoleList,
  updateDepartmentRole,
} from "@/api/index";
import { Message, Modal } from "@/utils/message";

defineOptions({ name: "store-department-manage" });

const formRef = ref<FormInstanceLike | null>(null);

const loading = ref(true);

const modalVisible = ref(false);

const modalType = ref(0); // 0 添加 1 编辑
const modalTitle = ref("");

const submitLoading = ref(false);

const roleLoading = ref(false);

const data = ref<DepartmentNode[]>([]);

const roles = ref<RoleRow[]>([]);

const selectedRole = ref<Array<string | number>>([]);

const selectedRows = ref<DepartmentNode[]>([]);

const form = ref<{
  id: string | number;
  parentId: string | number;
  title: string;
  sortOrder?: number;
  status: number;
}>({
  id: "",
  parentId: "0",
  title: "",
  sortOrder: 0,
  status: 0,
});
/** 部门树节点 */
interface DepartmentNode {
  id?: string | number;
  parentId?: string | number;
  title?: string;
  sortOrder?: number;
  status?: number;
  children?: DepartmentNode[];
  [key: string]: unknown;
}

/** 角色行 */
interface RoleRow {
  id?: string | number;
  roleName?: string;
  name?: string;
  [key: string]: unknown;
}

/** 部门绑定角色 */
interface DepartmentRoleBind {
  roleId?: string | number;
  departmentId?: string | number;
  [key: string]: unknown;
}

/** Element Plus 表单实例 */
interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void;
  clearValidate?: () => void;
  resetFields?: () => void;
}

const formValidate = {
  title: [{ required: true, message: "名称不能为空", trigger: "blur" }],
  sortOrder: [
    {
      required: true,
      type: "number",
      message: "排序值不能为空",
      trigger: "blur",
    },
  ],
};

// id -> title 映射，用于展示上级部门名称
const titleMap = computed<Record<string, string>>(() => {
  const map: Record<string, string> = {};
  const walk = (list: DepartmentNode[]): void => {
    list.forEach((item) => {
      if (item.id !== undefined) map[String(item.id)] = String(item.title ?? "");
      if (item.children?.length) walk(item.children);
    });
  };
  walk(data.value);
  return map;
});

// 上级部门下拉树：根节点为“一级部门”；编辑时剔除自身及子级，防止循环挂级
const parentOptions = computed(() => {
  const tree =
    modalType.value === 1 ? pruneTree(data.value, form.value.id) : data.value;
  return [{ id: "0", title: "一级部门", children: tree }];
});

function pruneTree(list: DepartmentNode[], excludeId?: string | number): DepartmentNode[] {
  return list
    .filter((item) => item.id !== excludeId)
    .map((item) => ({
      ...item,
      children: item.children?.length
        ? pruneTree(item.children, excludeId)
        : undefined,
    }));
}

function parentTitle(row: DepartmentNode): string {
  if (row.parentId === "0" || row.parentId == null) return "-";
  return titleMap.value[String(row.parentId)] || "-";
}

function getList() {
  loading.value = true;
  initDepartment({})
    .then((res) => {
      if (res.success) {
        const list = Array.isArray(res.result) ? res.result : [];
        data.value = sortTree(normalizeDepartmentTree(list));
      }
    })
    .finally(() => {
      loading.value = false;
    });
}

function normalizeDepartmentTree(list: DepartmentNode[]): DepartmentNode[] {
  return list.map((item) => {
    const node = { ...item };
    if (Array.isArray(node.children) && node.children.length > 0) {
      node.children = normalizeDepartmentTree(node.children);
    } else {
      delete node.children;
    }
    return node;
  });
}

function sortTree(list: DepartmentNode[]): DepartmentNode[] {
  list.sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0));
  list.forEach((item) => {
    if (item.children?.length) sortTree(item.children);
  });
  return list;
}

function onSelectionChange(rows: DepartmentNode[]): void {
  selectedRows.value = rows;
}

function openAdd(parentId?: string | number): void {
  modalType.value = 0;
  modalTitle.value = parentId === "0" ? "添加部门" : "添加子部门";
  form.value = { id: "", parentId: parentId ?? "0", title: "", sortOrder: 0, status: 0 };
  modalVisible.value = true;
}

function openEdit(row: DepartmentNode): void {
  modalType.value = 1;
  modalTitle.value = "编辑部门";
  form.value = {
    id: row.id ?? "",
    parentId: row.parentId ?? "0",
    title: String(row.title ?? ""),
    sortOrder: row.sortOrder ?? 0,
    status: 0,
  };
  selectedRole.value = [];
  roleLoading.value = true;
  modalVisible.value = true;
  Promise.all([
    getUserByDepartmentId(String(row.id ?? ""), {}),
    getRoleList({ pageNumber: 1, pageSize: 10000 }),
  ]).then(([bindRes, roleRes]) => {
    roleLoading.value = false;
    if (bindRes.result) {
      const binds = bindRes.result as unknown as DepartmentRoleBind[];
      selectedRole.value = binds.map((item) => item.roleId as string | number);
    }
    if (roleRes.success) {
      const page = roleRes.result as unknown as { records?: RoleRow[] } | undefined;
      roles.value = page?.records ?? [];
    }
  });
}

function handleSubmit(): void {
  const elForm = formRef.value;
  if (!elForm) return;
  elForm.validate((valid: boolean) => {
    if (!valid) return;
    submitLoading.value = true;
    if (modalType.value === 0) {
      addDepartment(form.value).then((res) => {
        submitLoading.value = false;
        if (res.success) {
          Message.success("添加成功");
          modalVisible.value = false;
          getList();
        }
      });
    } else {
      const roleWay = selectedRole.value.map((roleId) => ({
        departmentId: form.value.id,
        roleId,
      }));
      Promise.all([
        editDepartment(
          String(form.value.id ?? ""),
          form.value as unknown as Record<string, unknown>,
        ),
        updateDepartmentRole(
          String(form.value.id ?? ""),
          roleWay as unknown as Record<string, unknown>,
        ),
      ]).then((res) => {
        submitLoading.value = false;
        if (res[0].success) {
          Message.success("编辑成功");
          modalVisible.value = false;
          getList();
        }
      });
    }
  });
}

function delOne(row: DepartmentNode): void {
  Modal.confirm({
    title: "确认删除",
    content: "删除该部门将同时删除其下级所有部门，确认删除？",
    loading: true,
    onOk: () => {
      deleteDepartment(String(row.id ?? "")).then((res) => {
        Modal.remove();
        if (res.success) {
          Message.success("删除成功");
          getList();
        }
      });
    },
  });
}

function delAll() {
  if (selectedRows.value.length === 0) {
    Message.warning("您还未勾选要删除的数据");
    return;
  }
  Modal.confirm({
    title: "确认删除",
    content: `您确认要删除所选的 ${selectedRows.value.length} 条数据及其下级所有数据?`,
    loading: true,
    onOk: () => {
      const ids = selectedRows.value.map((e) => String(e.id ?? "")).join(",");
      deleteDepartment(ids).then((res) => {
        Modal.remove();
        if (res.success) {
          Message.success("删除成功");
          selectedRows.value = [];
          getList();
        }
      });
    },
  });
}

onMounted(() => {
  getList();
});
</script>

<style lang="scss" scoped>
.operation {
  margin-bottom: 12px;
}
.link-text {
  color: #2d8cf0;
  cursor: pointer;
  text-decoration: none;
}
.op-split {
  margin: 0 8px;
  color: #dcdee2;
}
</style>
