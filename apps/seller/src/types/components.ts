/**
 * 通过模板 ref / `this.$refs` 拿到的组件实例类型。
 *
 * 这些组件是 **Options API** 写的（`defineExpose` 也能被 ref 拿到），
 * 以前在调用点统一写成 `(this.$refs as LooseValue).xxx`——等于放弃类型检查。
 * 这里把「调用方实际用到的方法/字段」显式列出来：
 * - 只声明真正用到的成员，避免把组件内部实现细节写进公共类型；
 * - 可选方法用 `?`，调用方配合 `?.()`，与运行时一致（组件没 expose 时不会炸）。
 */

/** Element Plus 表单实例（只声明页面用到的方法） */
export interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void | Promise<boolean>;
  validateField?: (props: string | string[]) => void;
  clearValidate?: (props?: string | string[]) => void;
  resetFields?: () => void;
  scrollToField?: (prop: string) => void;
}

/** Element Plus 表格实例（部分发货 / 批量选择用） */
export interface TableInstanceLike {
  clearSelection?: () => void;
  toggleRowSelection?: (row: unknown, selected?: boolean) => void;
  toggleAllSelection?: () => void;
  getSelectionRows?: () => unknown[];
}

/** 商品 / 链接选择弹窗（`views/lili-dialog/index.vue`） */
export interface LiliDialogInstance {
  /** 打开某个 tab：goods / link / … */
  open: (type: string) => void;
  /** 已选商品（选择器回填 / 回读） */
  goodsData: unknown[];
  /** 是否为「商品选择」模式 */
  goodsFlag: boolean;
  /** 弹窗显隐 */
  flag: boolean;
  /** 清空已选商品 */
  clearGoodsSelected: () => void;
}

/** OSS 素材管理弹窗（`views/sys/oss-manage/oss-manage.vue`） */
export interface OssManageInstance {
  /** 是否处于「选择文件」模式 */
  selectImage: boolean;
  /** 当前素材类型：pic / video */
  fileType: string;
  /** 切换素材类型后重新拉列表 */
  changeFileType: () => void;
}

/** 热区编辑器（`views/shop/wap/config-panel/components/hotzone.vue` 一类） */
export interface HotzoneInstance {
  /** 用一条数据打开热区编辑器 */
  open: (item: unknown) => void;
  /** 关闭编辑器（有则调用） */
  close?: () => void;
}

/** 地图选点（腾讯 / 高德封装），`open()` 拉起选点弹窗 */
export interface MapPickerInstance {
  open: () => void;
  /** 选点结果回调由模板事件回传，这里只声明可读的当前坐标 */
  center?: { lat: number; lng: number };
}
