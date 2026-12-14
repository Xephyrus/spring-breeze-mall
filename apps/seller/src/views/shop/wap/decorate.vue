<template>
  <div class="decorate">
    <div class="decorate-title" v-if="!hidePanelTitle">
      {{ res.name }}

      <el-button
        style="margin-left: 20px"
        size="small"
        plain
        v-if="res.type == 'tpl_ad_list' || res.type == 'tpl_activity_list' || res.drawer"
        type="primary"
        @click="selectStyle()"
      >
        选择风格
      </el-button>
      <el-button
        style="margin-left: 20px"
        size="small"
        plain
        v-if="res.drawerPromotions"
        type="primary"
        @click="selectPromotions()"
      >
        选择促销活动
      </el-button>
    </div>

    <!-- 新组件独立配置面板（按 type 分发） -->
    <component
      v-if="panelComponent"
      :is="panelComponent"
      :res="res"
      @handleDrawer="emit('handleDrawer', $event)"
    />
    <!-- 老组件遗留配置分支 -->
    <template v-else>
      <el-alert v-if="res.name == '商品列表'" type="warning" title="装修提示" :closable="false">
        <template #default>
          <div style="color: red">
            如果当前装修模块不是最后一项模块且模块内容绑定为分类，则会默认展示绑定分类的100条商品信息。
          </div>
          <div style="color: red">
            如果当前装修模块是最后一项模块且模块内容绑定为分类，则会默认会根据绑定分类触底加载商品信息。
          </div>
          <div style="color: red">如果当前装修内容不为分类，则会展示当前商品的静态信息。</div>
        </template>
      </el-alert>

      <!-- 右侧显示抽屉 -->
      <el-drawer
        title="选择风格"
        :show-close="false"
        size="400px"
        v-model="styleFlag"
        append-to-body
        destroy-on-close
      >
        <div class="drawer">
          <template v-for="(item, index) in modelData" :key="index">
            <div v-if="item.drawer" class="drawer-item" @click="clickDrawer(item, index)">
              <img src="" alt="" />
              <span>{{ item.name }}</span>
            </div>
          </template>
        </div>
      </el-drawer>

      <!-- 右侧显示抽屉 -->
      <el-drawer
        title="选择促销活动(最多只能展示两个活动)"
        :show-close="false"
        size="400px"
        v-model="promotionsFlag"
        append-to-body
        destroy-on-close
      >
        <div class="drawer">
          <template v-for="(item, index) in modelData" :key="index">
            <div v-if="item.drawerPromotions" class="drawer-item" @click="clickDrawer(item, index)">
              <img src="" alt="" />
              <span>{{ item.name }}</span>
            </div>
          </template>
        </div>
      </el-drawer>

      <!-- 卡片集合 -->
      <div
        class="decorate-list"
        v-if="
          (res.type != 'tpl_ad_list' && res.type != 'tpl_activity_list') ||
          res.drawer ||
          res.drawerPromotions
        "
      >
        <div class="decorate-item" v-for="(item, index) in res.options.list" :key="index">
          <div class="decorate-item-title" v-if="res.type != 'video'">
            <div>卡片</div>
            <el-icon
              v-if="res.close || res.type == 'promotionDetail'"
              @click="closeDecorate(index)"
              :size="20"
              color="#e1251b"
              class="close-icon"
            >
              <CircleClose />
            </el-icon>
          </div>

          <div class="decorate-item-box">
            <template v-if="item.titleWay">
              <div
                class="decorate-border"
                v-for="(title_item, title_index) in item.titleWay"
                :key="title_index"
              >
                <div class="decorate-view">
                  <div class="decorate-view-title">标题{{ Number(title_index) + 1 }}</div>
                  <div>
                    <el-input
                      :model-value="menuTitle(title_item)"
                      @update:model-value="(v) => setMenuTitle(title_item, v)"
                    />
                  </div>
                </div>
                <div class="decorate-view">
                  <div class="decorate-view-title">描述</div>
                  <div>
                    <el-input v-model="title_item.desc" />
                  </div>
                </div>
                <div class="decorate-view">
                  <div class="decorate-view-title">绑定</div>
                  <div class="decorate-view-link">
                    <div v-if="(res.options.list[0].listWay ?? []).length != 0">
                      <!-- 绑定商品选择器回调已选择的商品 -->

                      <template
                        v-for="(bindGoods, bindGoodsIndex) in res.options.list[0].listWay"
                        :key="bindGoodsIndex"
                      >
                        <div
                          v-if="
                            title_item.___index == bindGoods.___index ||
                            title_item.title == bindGoods.type
                          "
                          class="title-item wes-2"
                        >
                          <el-tooltip placement="left" :content="menuTitle(bindGoods)">
                            <div class="title-goodsName">
                              {{ menuTitle(bindGoods) }}
                            </div>
                          </el-tooltip>
                          <div class="title-btn">
                            <el-button
                              @click="
                                slotGoods(
                                  res.options.list[0].listWay ?? [],
                                  title_item.___index ?? 0,
                                  bindGoods,
                                  'up',
                                )
                              "
                              style="margin-right: 10px"
                              size="small"
                            >
                              上移
                            </el-button>
                          </div>
                        </div>
                      </template>
                    </div>
                    <!-- 显示绑定分类 -->
                    <div v-if="title_item.bindCategory">
                      绑定分类为：{{ title_item.bindCategory.name }}
                    </div>
                  </div>

                  <div class="decorate-view-btn">
                    <el-button @click="bindGoodsId(title_item, title_index)" size="small">
                      选择商品
                    </el-button>
                    <el-button @click="bindGoodsCategory(title_index)" size="small">
                      选择分类
                    </el-button>
                  </div>
                </div>
              </div>
            </template>
            <div class="decorate-view" v-if="res.type == 'carousel'">
              <div class="decorate-view-title">
                <el-button
                  @click="slotBanner(res, item, index, 'up')"
                  style="margin-right: 10px"
                  size="small"
                >
                  上移
                </el-button>
                <el-button @click="slotBanner(res, item, index, 'down')" size="small">
                  下移
                </el-button>
              </div>
            </div>
            <!-- 选择照片 -->
            <div class="decorate-view" v-if="!res.notImg">
              <div class="decorate-view-title">选择照片</div>
              <div>
                <img class="show-image" :src="item.img" alt="" />

                <div class="tips" v-if="!res.onlyImg">
                  建议尺寸
                  <span>{{ item.size }}</span>
                </div>
              </div>
              <div class="selectBtn">
                <el-button size="small" @click="handleClickFile(item, index)" plain type="primary">
                  选择照片
                </el-button>
              </div>
            </div>
            <div
              class="decorate-view"
              v-if="item.title != void 0 && !res.notTitle && res.type == 'title'"
            >
              <div class="decorate-view-title">文字对齐方式</div>
              <div class="card-box">
                <div
                  class="card"
                  :class="{ active: textAlign == 'left' }"
                  @click="changeTextAlign('left')"
                >
                  <img :src="alignTextLeft" class="align-text" alt="" />
                </div>
                <div
                  class="card"
                  :class="{ active: textAlign == 'center' }"
                  @click="changeTextAlign('center')"
                >
                  <img :src="alignTextCenter" class="align-text" alt="" />
                </div>
                <!-- <div
                class="card"
                :class="{ active: textAlign == 'right' }"
                @click="changeTextAlign('right')"
              >
                <img
                  :src="alignTextRight"
                  class="align-text"
                  alt=""
                />
              </div> -->
              </div>
            </div>
            <div
              class="decorate-view"
              v-if="
                item.title != void 0 &&
                !res.notTitle &&
                (res.type == 'title' || res.type == 'notice' || res.type == 'promotionDetail')
              "
            >
              <div class="decorate-view-title">背景颜色</div>
              <div class="decorate-view">
                <el-color-picker
                  :model-value="item.bk_color"
                  @update:model-value="(v) => (item.bk_color = v ?? '')"
                />
                <el-input v-model="item.bk_color" />
              </div>
            </div>
            <div
              class="decorate-view"
              v-if="item.title != void 0 && !res.notTitle && res.type == 'notice'"
            >
              <div class="decorate-view-title">方向</div>
              <div class="decorate-view">
                <el-select
                  style="width: 200px"
                  @change="changeDirection($event, item)"
                  v-model="item.direction"
                >
                  {{ item.direction }}
                  <el-option label="横向" value="horizontal"></el-option>
                  <el-option label="纵向" value="vertical"></el-option>
                </el-select>
              </div>
            </div>

            <!-- 填写标题 -->
            <div
              class="decorate-view"
              v-if="item.title != void 0 && !res.notTitle && res.type != 'notice'"
            >
              <div class="decorate-view-title">菜单标题</div>
              <div>
                <el-input
                  :model-value="menuTitle(item)"
                  style="width: 200px"
                  @update:model-value="(v) => setMenuTitle(item, v)"
                />
              </div>
            </div>
            <div
              class="decorate-view"
              v-if="
                item.title != void 0 &&
                !res.notTitle &&
                (res.type == 'title' || res.type == 'notice')
              "
            >
              <div class="decorate-view-title">标题颜色</div>
              <div class="decorate-view">
                <el-color-picker
                  :model-value="item.color"
                  @update:model-value="(v) => (item.color = v ?? '')"
                />
                <el-input v-model="item.color" />
              </div>
            </div>
            <!-- 填写小标题 -->
            <div class="decorate-view" v-if="item.title1 != void 0 && !res.notTitle">
              <div class="decorate-view-title">小标题</div>
              <div>
                <el-input v-model="item.title1" style="width: 200px" />
              </div>
            </div>
            <div class="decorate-view" v-if="item.title1 != void 0 && !res.notTitle">
              <div class="decorate-view-title">小标题颜色</div>
              <div class="decorate-view">
                <el-color-picker
                  :model-value="item.color1"
                  @update:model-value="(v) => (item.color1 = v ?? '')"
                />
                <el-input v-model="item.color1" />
              </div>
            </div>
            <div class="decorate-view" v-if="res.type === 'notice' && !res.notTitle">
              <div class="decorate-view-title">公告内容</div>
              <div>
                <div v-for="(t, tindex) in noticeLines(item)" :key="tindex" class="decorate-notice">
                  <el-input v-model="t.context" style="width: 200px" />
                  <el-icon @click="removeNotice(tindex)" :size="16" color="#e1251b">
                    <CircleClose />
                  </el-icon>
                </div>
              </div>
            </div>

            <!-- 视频楼层配置 -->
            <video-config
              v-if="res.type == 'video'"
              :item="item"
              @select-file="(field) => handleClickFile(item, index, field)"
            />

            <!-- 填写链接 -->

            <div class="decorate-view" v-if="!res.notLink">
              <div class="decorate-view-title">
                {{ item.model === "hotzone" ? "热区" : "选择链接" }}
              </div>
              <div v-if="item.url && item.url.length != 0" class="decorate-view-link">
                已选链接：

                <span>
                  {{
                    ways.find((e) => {
                      return item.url?.___type === e.name;
                    })
                      ? ways.find((e) => {
                          return item.url?.___type === e.name;
                        })?.title
                      : "发现"
                  }}
                  -
                  <!-- 当选择完链接之后的专题名称 -->
                  <span v-if="item.url.pageType == 'special'">
                    {{ item.url.name }}
                  </span>
                  <!-- 当选择完链接之后的商品名称 -->
                  <span v-if="item.url.___type == 'goods'">
                    {{ item.url.goodsName }}
                  </span>
                  <!-- 当选择完链接之后的分类回调 -->
                  <span v-if="item.url.___type == 'category'">
                    {{ item.url.name }}
                  </span>
                  <!-- 当选择完链接之后的店铺回调 -->
                  <span v-if="item.url.___type == 'shops'">
                    {{ item.url.memberName }}
                  </span>
                  <!-- 当选择完链接之后的其他回调 -->
                  <span v-if="item.url.___type == 'other'">
                    {{ item.url.title }}
                  </span>

                  <!-- 当选择完活动之后的其他回调 -->
                  <span v-if="item.url.___type == 'marketing'">
                    <span v-if="item.url.___promotion == 'SECKILL'">秒杀</span>
                    <span
                      v-if="
                        item.url.___promotion == 'FULL_DISCOUNT' ||
                        item.url.___promotion == 'FULL_MINUS'
                      "
                    >
                      满减
                    </span>
                    <span v-if="item.url.___promotion == 'FULL_RATE'">满折</span>
                    <span v-if="item.url.___promotion == 'FULL_GIFT'">满赠</span>
                    <span v-if="item.url.___promotion == 'GROUP_BUY'">拼团</span>
                    {{ item.url.title || item.url.goodsName }}
                  </span>
                  <!-- 当选择完活动之后的其他回调 -->
                  <span v-if="item.url.___type == 'pages'">
                    {{ item.url.title }}
                  </span>
                </span>
              </div>
              <div>
                <el-button plain size="small" type="primary" @click="clickLink(item, index, res)">
                  {{ item.model === "hotzone" ? "绘制热区" : "选择链接" }}
                </el-button>
              </div>
            </div>
            <!-- 链接地址-->
            <div
              class="decorate-view"
              v-if="item.url && item.url.url !== undefined && item.url.___type == 'other'"
            >
              <div class="decorate-view-title">外部链接</div>
              <div>
                <el-input v-model="item.url.url" style="width: 200px" />
              </div>
            </div>

            <p v-if="item.url && item.url.url !== undefined && item.url.___type == 'other'">
              (如非同域名下，则在小程序与公众号中无效)
            </p>
          </div>
        </div>
      </div>

      <el-button
        v-if="
          res.type != 'tpl_ad_list' &&
          res.type != 'tpl_activity_list' &&
          !res.notAdd &&
          res.direction != 'horizontal'
        "
        type="primary"
        @click="addDecorate(res.type ?? '', res)"
        plain
      >
        添加
      </el-button>

      <breezeDialog
        ref="breezeDialogRef"
        @selectedLink="selectedLink"
        @selectedGoodsData="selectedGoodsData"
      ></breezeDialog>

      <el-dialog
        width="800px"
        title="选择分类"
        v-model="enableSelectCategory"
        append-to-body
        destroy-on-close
        :close-on-click-modal="false"
        @close="handleCancelCategoryModal"
      >
        <categoryTemplate v-if="enableSelectCategory" @selected="onCategorySelected" />
        <template #footer>
          <el-button @click="handleCancelCategoryModal">取消</el-button>
          <el-button type="primary" @click="handleConfirmCategoryModal">确定</el-button>
        </template>
      </el-dialog>

      <hotzone ref="hotzoneRef" @changeZone="changeZone"></hotzone>

      <el-dialog v-model="picModelFlag" width="1200px" append-to-body destroy-on-close>
        <ossManage
          @callback="callbackSelected"
          :is-component="true"
          :initialize="picModelFlag"
          :max-select="1"
          ref="ossManageRef"
        />
      </el-dialog>
    </template>
  </div>
</template>
<script setup lang="ts">
import { ref, watch, nextTick, computed } from "vue";
import { CircleClose } from "@element-plus/icons-vue";
import { Message } from "@/utils/message";
import ossManage from "@/views/sys/oss-manage/oss-manage.vue";
import { modelData } from "@/constants/decorate-wap";
import hotzone from "@/views/shop/hotzone";
import ways from "@/constants/link-categories";
import categoryTemplate from "@/views/breeze-dialog/template/category.vue";
import VideoConfig from "./video-config.vue";
import panelMap from "./config-panel";
import alignTextLeft from "@/assets/align-text-left.png";
import alignTextCenter from "@/assets/align-text-center.png";
// eslint-disable-next-line @typescript-eslint/no-unused-vars -- 模板里以 :src="alignTextRight" 使用（嵌套 template 中，eslint-plugin-vue 未识别）
import alignTextRight from "@/assets/align-text-right.png";

/** 装修列表项 */
/** 装修数据里被模板读取的链接对象（链接选择器回传） */
interface DecorateLink {
  ___type?: string;
  ___promotion?: string;
  pageType?: string;
  name?: string;
  goodsName?: string;
  memberName?: string;
  title?: string;
  url?: string;
  id?: string | number;
  [key: string]: unknown;
}

/** 已绑定的分类 */
interface BoundCategory {
  id?: string | number;
  name?: string;
  categoryIdWay?: string | number;
}

/** 一条公告 */
interface DecorateNoticeLine {
  context: string;
  url?: DecorateLink | "";
}

/**
 * 装修列表项：字段由用户在画布上自由组合，这里只声明模板实际读取的那些，
 * 其余保留索引签名。所有字段都是可选的，取值处按需兜底。
 */
interface DecorateItem {
  img?: string;
  url?: DecorateLink;
  /**
   * 标题有两种形态，模板按 `res.type` 分支使用：
   * - 菜单 / 标题组件：字符串，直接 `v-model` 绑定
   * - 公告组件：公告行数组（每行含 context 与可选链接）
   */
  title?: string | DecorateNoticeLine[];
  desc?: string;
  type?: string;
  model?: string;
  size?: string;
  link?: string;
  style?: Record<string, string>;
  zoneInfo?: unknown[];
  ___index?: number;
  bindCategory?: BoundCategory;
  options?: { list?: DecorateItem[]; [key: string]: unknown };
  titleWay?: DecorateItem[];
  listWay?: DecorateItem[];
  drawer?: boolean;
  drawerPromotions?: boolean;
  name?: string;
  bk_color?: string;
  color?: string;
  color1?: string;
  title1?: string;
  direction?: string;
  textAlign?: string;
  context?: string;
  [key: string]: unknown;
}

/** 已选链接对象 */
interface LinkPayload {
  url?: unknown;
  zoneInfo?: unknown[];
  model?: string;
  [key: string]: unknown;
}

/** breezeDialog 组件实例 */
interface BreezeDialogInstance {
  clearGoodsSelected: () => void;
  goodsFlag?: boolean;
  flag?: boolean;
}

/** 热区组件实例 */
interface HotzoneInstance {
  open: (val: DecorateItem) => void;
}

/** OSS 素材组件实例 */
interface OssManageInstance {
  selectImage?: boolean;
  fileType?: string;
  changeFileType?: () => void;
}

const props = defineProps<{ res: DecorateItem & { options: { list: DecorateItem[] } } }>();

const emit = defineEmits<{ handleDrawer: [item: DecorateItem] }>();

// alignTextLeft/alignTextCenter/alignTextRight、ways(选择链接的类型)、modelData(装修数据) 为 import 常量，模板中直接使用
const picModelFlag = ref(false); //图片选择器
const linkType = ref("goods"); // dialog弹窗口类型
const styleFlag = ref(false); //广告魔方开关
const textAlign = ref(props.res.options.list[0] ? props.res.options.list[0].textAlign : "center"); //文字对齐方式
const promotionsFlag = ref(false); //广告魔方开关
const selectedGoods = ref<DecorateItem>({}); // 已选商品
const selectedLinks = ref<LinkPayload>({}); // 已选链接
const enableSelectCategory = ref(false); //商品是否绑定分类
const pendingCategory = ref<DecorateItem[] | null>(null); // 选择分类弹窗草稿
const goodsSelectedIndex = ref(0); //绑定商品分类的索引
const pictureField = ref("img"); //图片选择器回写的字段

// 新组件按 type 分发到独立配置面板；老组件走下方遗留分支
const panelComponent = computed(() => {
  const type = props.res?.type;
  return type ? (panelMap as Record<string, unknown>)[type] || null : null;
});
// 面板声明 hideDecorateTitle 时，标题行由面板自己渲染
const hidePanelTitle = computed(() => {
  const panel = panelComponent.value as { hideDecorateTitle?: boolean } | null;
  return Boolean(panel?.hideDecorateTitle);
});
// hotzoneRef/ossManageRef：模板 ref 与组件 import 同名，改名避免互相覆盖
const breezeDialogRef = ref<BreezeDialogInstance | null>(null);

const hotzoneRef = ref<HotzoneInstance | null>(null);

const ossManageRef = ref<OssManageInstance | null>(null);

watch(
  () => props.res,
  () => {},
  { deep: true },
);

// 选择分类（弹窗内暂存，确定后写回）
function onCategorySelected(val: DecorateItem[]): void {
  pendingCategory.value = val;
}

function handleCancelCategoryModal(): void {
  pendingCategory.value = null;
  enableSelectCategory.value = false;
}

function handleConfirmCategoryModal(): void {
  if (pendingCategory.value?.length) {
    confirmCategory(pendingCategory.value);
  }
  pendingCategory.value = null;
  enableSelectCategory.value = false;
}

function confirmCategory(val: DecorateItem[]): void {
  const first = props.res.options.list[0];
  let data: DecorateItem = {
    ...(first.titleWay?.[goodsSelectedIndex.value] ?? {}),
  };
  const callback: BoundCategory = {
    id: val[0]?.id as string | number | undefined,
    name: val[0]?.name as string | undefined,
    categoryIdWay: val[0]?.id as string | number | undefined,
  };
  data = {
    ...data,
    bindCategory: callback,
  };
  first.listWay = (first.listWay ?? []).filter(
    (item) => item.___index !== goodsSelectedIndex.value,
  );
  if (!first.titleWay) first.titleWay = [];
  first.titleWay[goodsSelectedIndex.value] = data;
}
// 商品排序
function slotGoods(list: DecorateItem[], key: number, val: DecorateItem, _dir?: string): void {
  const newVal: DecorateItem[] = [];
  let newValIndex = 0;
  // 给当前点击的商品分组
  list.forEach((item, index) => {
    if (item.___index === key) {
      newVal.push(item);
    }
  });
  // 获得当前点击商品的索引
  newVal.forEach((item, index) => {
    if (item.id === val.id) {
      newValIndex = index;
    }
  });
  // 进行商品排序
  upData(newVal, newValIndex);
  if (list.length === newVal.length) {
    list = newVal;
  } else {
    let newList: DecorateItem[] = [];
    newVal.forEach((item) => {
      newList = list.filter((child) => child.id !== item.id && child.___index !== key);
    });
    list = [...newList, ...newVal];
  }

  props.res.options.list[0].listWay = list;
}

// 轮播图排序
function slotBanner(val: DecorateItem, _key: DecorateItem, index: number, down: string): void {
  const list = (val.options?.list ?? []) as DecorateItem[];
  if (down === "down") {
    downData(list, index);
  } else {
    upData(list, index);
  }
}

function upData(arr: DecorateItem[], index: number): DecorateItem[] {
  let newArr: DecorateItem[] = [];
  if (arr.length > 1 && index !== 0) {
    newArr = swapItems(arr, index, index - 1);
  }
  return newArr;
}

function swapItems(arr: DecorateItem[], index1: number, index2: number): DecorateItem[] {
  arr[index1] = arr.splice(index2, 1, arr[index1])[0];
  return arr;
}

function downData(arr: DecorateItem[], index: number): DecorateItem[] {
  let newArr: DecorateItem[] = [];
  if (arr.length > 1 && index !== arr.length - 1) {
    newArr = swapItems(arr, index, index + 1);
  }
  return newArr;
}
// 改变横纵切换title内容
function changeDirection(val: string, data: DecorateItem): void {
  if (val === "horizontal") {
    const snapshot = { ...data };
    const titles = (snapshot.title ?? []) as unknown[];
    data.title = [];
    (data.title as unknown[]).push(titles[0]);
  }
}
// 选择风格
function selectStyle(): void {
  styleFlag.value = !styleFlag.value;
}

function selectPromotions(): void {
  promotionsFlag.value = !promotionsFlag.value;
}
// 回调选择的链接
function selectedLink(val: LinkPayload): void {
  selectedLinks.value.zoneInfo = [];
  delete val.selected;
  delete val.intro;
  delete val.mobileIntro;
  selectedLinks.value.url = val;
}
// 回调的商品信息
function selectedGoodsData(val?: DecorateItem[] | null): void {
  if (!val) return;
  const data = val.map((item): DecorateItem => {
    delete item.selected;
    delete item.intro;
    delete item.mobileIntro;
    return {
      img: item.thumbnail as string | undefined,
      title: item.goodsName as string | undefined,
      type: selectedGoods.value.title as string | undefined,
      ___index: selectedGoods.value.___index,
      ...item,
    };
  });
  const first = props.res.options.list[0];
  if (!first.listWay) first.listWay = [];
  first.listWay.push(...data);
  // 清除已经绑定的分类
  const titleItem = first.titleWay?.[goodsSelectedIndex.value];
  if (titleItem) titleItem.bindCategory = undefined;
  linkType.value = "";
}
// 绑定商品
function bindGoodsId(val: DecorateItem, index: number): void {
  selectedGoods.value = val;
  goodsSelectedIndex.value = index;
  breezeDialogFlag(true);
}
// 绑定分类
function bindGoodsCategory(index: number, _key?: number): void {
  pendingCategory.value = null;
  enableSelectCategory.value = true;
  goodsSelectedIndex.value = index;
}
// 点击抽屉
function clickDrawer(item: DecorateItem, _index?: number): void {
  emit("handleDrawer", item);
  styleFlag.value = false;
  promotionsFlag.value = false;
}
// 打开图片选择器
function breezeDialogFlag(flag: boolean): void {
  const dialog = breezeDialogRef.value;
  if (!dialog) return;
  dialog.clearGoodsSelected();
  dialog.goodsFlag = flag;
  dialog.flag = true;
}

function changeTextAlign(val: string): void {
  props.res.options.list[0].textAlign = val;
  textAlign.value = val;
}
// 点击链接赋值一个唯一值，并将当前选择的模块赋值
function clickLink(val: DecorateItem, _index?: number, _oval?: unknown): void {
  selectedLinks.value = val;
  if (val.model === "hotzone") {
    if (!val.zoneInfo) {
      val.zoneInfo = [];
    }
    hotzoneRef.value?.open(val);
  } else {
    breezeDialogFlag(false);
  }
}

function changeZone(zoneInfo: unknown[]): void {
  selectedLinks.value.zoneInfo = zoneInfo;
}
//点击图片解析成base64
//添加设置
function addDecorate(type: string, data: DecorateItem): void {
  if (type === "notice") {
    if (data.options?.list?.[0]?.direction === "vertical") {
      noticeLines(props.res.options.list[0]).push({
        context: "",
      });
    } else {
      Message.error("仅纵向支持多添加");
    }
  } else {
    const way: DecorateItem = {
      img: "https://picsum.photos/id/264/200/200",
      title: "标题",
      link: "",
      url: { url: "" },
      size: props.res.options.list[0] ? props.res.options.list[0].size : "",
      model: "link",
    };
    props.res.options.list.push(way);
  }
}
// 图片选择器回显
function callbackSelected(val?: { url?: string }): void {
  picModelFlag.value = false;
  if (!val?.url) return;
  if (pictureField.value === "bgImage") {
    if (!selectedGoods.value.style) {
      selectedGoods.value.style = {};
    }
    selectedGoods.value.style.bgImage = val.url;
    return;
  }
  selectedGoods.value[pictureField.value] = val.url;
}
// 点击选择图片
function handleClickFile(item: DecorateItem, _index?: number, field = "img"): void {
  pictureField.value = field;
  selectedGoods.value = item;
  picModelFlag.value = true;
  nextTick(() => {
    const oss = ossManageRef.value;
    if (!oss) return;
    oss.selectImage = true;
    if (field === "videoUrl") {
      oss.fileType = "video";
    } else {
      oss.fileType = "pic";
    }
    oss.changeFileType?.();
  });
}
/** 菜单 / 标题组件的标题（公告组件里 title 是数组，这里返回空串） */
function menuTitle(item: DecorateItem | null | undefined): string {
  return typeof item?.title === "string" ? item.title : "";
}

function setMenuTitle(item: DecorateItem, value: string | number): void {
  item.title = String(value);
}

/** 公告行（仅公告组件才有；其它组件的 title 是字符串） */
function noticeLines(item: DecorateItem | null | undefined): DecorateNoticeLine[] {
  return item && Array.isArray(item.title) ? item.title : [];
}

function removeNotice(index: string | number): void {
  nextTick(() => {
    noticeLines(props.res.options.list[0]).splice(Number(index), 1);
  });
}
// 关闭
function closeDecorate(index: number): void {
  nextTick(() => {
    props.res.options.list.splice(index, 1);
  });
}
</script>
<style scoped lang="scss">
@import "./decorate.scss";
</style>
