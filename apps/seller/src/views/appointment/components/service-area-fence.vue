<template>
  <div class="fence">
    <div class="fence-toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索地点，定位后再绘制"
        clearable
        @keyup.enter="search"
      />
      <el-button @click="search">搜索</el-button>
      <el-button
        :type="mode === 'draw' ? 'primary' : ''"
        @click="drawing && pointCount ? finishDraw() : startDraw()"
      >
        {{ drawing && pointCount ? "完成绘制" : "绘制模式" }}
      </el-button>
      <el-button :type="mode === 'edit' ? 'primary' : ''" @click="startEdit">编辑模式</el-button>
      <el-button :disabled="mode !== 'edit'" @click="deleteSelected">删除选中</el-button>
    </div>
    <ul v-if="tips.length" class="fence-tips">
      <li v-for="(tip, index) in tips" :key="index" @click="selectTip(tip)">
        <p>{{ tip.name }}</p>
        <p>{{ tip.address }}</p>
      </li>
    </ul>
    <div ref="mapEl" class="fence-map"></div>
    <div v-if="drawing && pointCount" class="fence-hint">当前图形 {{ pointCount }} 个顶点。</div>
    <div v-else-if="areaCount" class="fence-hint">已绘制 {{ areaCount }} 个区域。</div>
    <ul class="fence-desc">
      <li>
        <span>绘制模式</span>
        鼠标左键点击及移动即可绘制图形，双击结束绘制。可以绘制多个区域
      </li>
      <li>
        <span>编辑模式</span>
        可以拖拽顶点调整多边形形状，点击边线添加新顶点，地图会自动定位到绘制区域中心
      </li>
      <li>
        <span>删除功能</span>
        编辑模式下选中多边形后点击「删除选中」删除指定区域
      </li>
      <li>
        <span>多区域支持</span>
        支持绘制和编辑多个独立的服务区域，每个区域可以单独编辑和删除
      </li>
      <li>
        <span>其他操作</span>
        ESC 键中断绘制，Ctrl+Z 撤销操作，右键撤销绘制点
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { markRaw, nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
import config from "@/config/index";
import { Message } from "@/utils/message";

const OVERLAY_ID = "polygon";

defineOptions({ name: "ServiceAreaFence" });

/** 经纬度点 */
interface FencePoint {
  lat: number;
  lng: number;
}

/** 搜索联想项 */
interface FenceTip {
  name?: string;
  address?: string;
  location?: unknown;
}

/** 已提交的围栏区域 */
interface FenceArea {
  id?: string | number;
  ring: FencePoint[];
  [key: string]: unknown;
}

/** TMap 事件对象（只用到这两个方法 + 坐标） */
interface TMapEvent {
  latLng?: unknown;
  latlng?: unknown;
  preventDefault?: () => void;
  stopPropagation?: () => void;
  [key: string]: unknown;
}

/** TMap 地图实例 */
interface TMapMap {
  on: (event: string, handler: (evt: TMapEvent) => void) => void;
  setCenter: (center: unknown) => void;
  setZoom: (zoom: number) => void;
  resize?: () => void;
  setDoubleClickZoom?: (enable: boolean) => void;
  getCenter?: () => unknown;
  fitBounds?: (bounds: unknown, options?: Record<string, unknown>) => void;
  destroy?: () => void;
  [key: string]: unknown;
}

/** TMap 几何编辑器 */
interface TMapGeometryEditor {
  on: (event: string, handler: (payload: unknown) => void) => void;
  undo?: () => void;
  setActiveOverlay?: (id: string) => void;
  setSelectable?: (enable: boolean) => void;
  setActionMode?: (mode: unknown) => void;
  getSelectedList?: () => Array<{ id?: string | number }>;
  delete?: () => void;
  setSnapPolyStartPointOnDrawing?: (enable: boolean) => void;
  setUndoDrawEnable?: (enable: boolean) => void;
  setKeyboardEscEnable?: (enable: boolean) => void;
  [key: string]: unknown;
}

/** TMap 多边形图层 */
interface TMapMultiPolygon {
  setGeometries: (geometries: unknown[]) => void;
  getGeometries?: () => unknown[];
  [key: string]: unknown;
}

/** TMap 地址联想服务 */
interface TMapSuggestion {
  getSuggestions: (params: { keyword: string }) => Promise<{
    data?: Array<{ location?: unknown; title?: string; address?: string }>;
  }>;
}

/** TMap SDK 命名空间（按需 new，类型库未提供，这里只声明用到的构造器） */
type TMapCtor = new (...args: unknown[]) => unknown;

interface TMapSdk {
  Map: TMapCtor;
  MultiPolygon: TMapCtor;
  PolygonStyle: TMapCtor;
  LatLng: TMapCtor;
  LatLngBounds: TMapCtor;
  tools: {
    GeometryEditor: TMapCtor;
    constants: { EDITOR_ACTION: Record<string, string | number> };
  };
  service: { Suggestion: TMapCtor };
  [key: string]: unknown;
}

const props = defineProps<{
  modelValue?: string;
  visible?: boolean;
}>();

const emit = defineEmits(["update:modelValue"]);

const keyword = ref("");

const tips = ref<FenceTip[]>([]);

const pointCount = ref(0);

const areaCount = ref(0);

const drawing = ref(false);

const mode = ref("edit");

const ready = ref(false);

// 模板 ref（原 this.$refs.mapEl），与顶层变量无同名冲突，保持原名
const mapEl = ref<HTMLElement | null>(null);

// 以下字段原本未在 data 声明、直接挂 this 上（created/mounted/方法内赋值），
// 非响应式实例字段，这里补声明为普通变量，避免 script setup 严格模式 ReferenceError
let map: TMapMap | null = null;
let editor: TMapGeometryEditor | null = null;
let polygon: TMapMultiPolygon | null = null;
let suggestion: TMapSuggestion | null = null;
let TMap: TMapSdk | null = null;
let draftRing: FencePoint[] = [];
let clickRing: FencePoint[] = [];
let areas: FenceArea[] = [];

let booting = false;

let alive = true;
let observer: ResizeObserver | null = null;
let mapBox: HTMLElement | null = null;
let onMapDblClick: ((event: MouseEvent) => void) | null = null;
let onMapContextMenu: ((event: MouseEvent) => void) | null = null;
let pendingRing: FencePoint[] | null = null;

let committedJson = "";
/** loadTMap 的加载中 Promise（原来挂在函数属性上） */
let tmapPending: Promise<TMapSdk> | null = null;

watch(
  () => props.visible,
  (val) => {
    if (!val) {
      destroyMap();
      return;
    }
    nextTick(() => scheduleInit());
  },
);

watch(
  () => props.modelValue,
  (val) => {
    if (!ready.value || val === currentJson()) {
      return;
    }
    renderPolygons(parsePolygons(val));
  },
);

onMounted(() => {
  observer = new ResizeObserver(() => {
    if (map) {
      resizeMap();
      return;
    }
    scheduleInit();
  });
  if (mapEl.value) {
    observer.observe(mapEl.value);
  }
  scheduleInit();
});

onBeforeUnmount(() => {
  alive = false;
  if (observer) {
    observer.disconnect();
  }
  destroyMap();
});

function scheduleInit(): void {
  if (map || booting || !props.visible || !alive) {
    return;
  }
  const el = mapEl.value;
  if (!el || el.clientWidth < 10 || el.clientHeight < 10) {
    return;
  }
  initMap();
}

/** 创建地图实例并绑定基础交互；TMap / map 是模块级状态，在这里统一赋值 */
function createMapInstance(sdk: TMapSdk, box: HTMLElement): TMapMap {
  const mapInstance = markRaw(
    new sdk.Map(box, {
      zoom: 11,
      center: new sdk.LatLng(39.90923, 116.397428),
      doubleClickZoom: false,
    }) as TMapMap,
  );
  map = mapInstance;
  if (typeof mapInstance.setDoubleClickZoom === "function") {
    mapInstance.setDoubleClickZoom(false);
  }
  bindFinishGesture(box);

  return map as TMapMap;
}

function initMap(): void {
  if (!config.tMapKey) {
    // 原代码写作 this.$message，但全局只注册了 $Message（小写笔误），此处按作者意图使用 Message
    Message.error("未配置腾讯地图 Key");
    return;
  }
  const el = mapEl.value;
  if (!el || el.clientWidth < 10 || el.clientHeight < 10) {
    return;
  }
  booting = true;
  loadTMap(config.tMapKey)
    .then((tmap: TMapSdk) => {
      if (!alive || !props.visible) {
        booting = false;
        return;
      }
      const box = mapEl.value;
      if (!box || box.clientWidth < 10 || box.clientHeight < 10) {
        booting = false;
        return;
      }
      const sdk = markRaw(tmap);
      TMap = sdk;
      const mapInstance = createMapInstance(sdk, box);
      const polygonStyle = new sdk.PolygonStyle({
        color: "rgba(64,158,255,0.25)",
        showBorder: true,
        borderColor: "#409EFF",
        borderWidth: 2,
      });
      const polygonInstance = markRaw(
        new sdk.MultiPolygon({
          map: mapInstance,
          styles: {
            default: polygonStyle,
            highlight: polygonStyle,
          },
          geometries: [],
        }) as TMapMultiPolygon,
      );
      polygon = polygonInstance;
      const editorInstance = markRaw(
        new sdk.tools.GeometryEditor({
          map: mapInstance,
          overlayList: [
            {
              id: OVERLAY_ID,
              overlay: polygonInstance,
              drawingStyleId: "highlight",
              selectedStyleId: "highlight",
            },
          ],
          actionMode: sdk.tools.constants.EDITOR_ACTION.INTERACT,
          activeOverlayId: OVERLAY_ID,
          selectable: true,
          snappable: true,
          enableKeyboardEsc: true,
          enableUndoDraw: true,
        }) as TMapGeometryEditor,
      );
      editor = editorInstance;
      if (typeof editorInstance.setSnapPolyStartPointOnDrawing === "function") {
        editorInstance.setSnapPolyStartPointOnDrawing(true);
      }
      if (typeof editorInstance.setUndoDrawEnable === "function") {
        editorInstance.setUndoDrawEnable(true);
      }
      if (typeof editorInstance.setKeyboardEscEnable === "function") {
        editorInstance.setKeyboardEscEnable(true);
      }
      mapInstance.on("click", (event) => onMapClick(event));
      editorInstance.on("drawing", (evt) => onDrawing(evt));
      editorInstance.on("draw_complete", (geometry) => onDrawComplete(geometry));
      editorInstance.on("draw_error", () => {
        Message.warning("围栏不能自相交，请调整顶点后再结束");
      });
      editorInstance.on("adjust_complete", (geometry) => onAdjustComplete(geometry));
      editorInstance.on("delete_complete", (list) => onDeleteComplete(list as unknown[]));
      suggestion = markRaw(new sdk.service.Suggestion({ pageSize: 8 }) as TMapSuggestion);
      ready.value = true;
      booting = false;
      renderPolygons(parsePolygons(props.modelValue));
      nextTick(() => resizeMap());
    })

    .catch((error: unknown) => {
      destroyMap();
      const text = String(error instanceof Error ? error.message : error);
      if (text.includes("far <= 0") || text.includes("near <= 0")) {
        return;
      }
      Message.error("腾讯地图加载失败，请检查 Key 是否开通 JavaScript API GL");
    });
}

function resizeMap(): void {
  const el = mapEl.value;
  if (!map || !el || el.clientWidth < 10 || el.clientHeight < 10) {
    return;
  }
  if (typeof map.resize === "function") {
    map.resize();
  }
}

function search(): void {
  const kw = (keyword.value || "").trim();
  if (!suggestion || !kw) {
    tips.value = [];
    return;
  }
  suggestion
    .getSuggestions({ keyword: kw })
    .then((result) => {
      tips.value = (result.data || [])
        .filter((item) => item.location)
        .map((item) => ({
          name: item.title,
          address: item.address || "",
          location: item.location,
        }));
    })
    .catch(() => {
      tips.value = [];
    });
}

function selectTip(tip: FenceTip): void {
  if (!tip || !tip.location || !map) {
    return;
  }
  map.setCenter(tip.location);
  map.setZoom(15);
  tips.value = [];
}

function bindFinishGesture(box: HTMLElement): void {
  unbindFinishGesture();
  mapBox = box;
  onMapDblClick = (event) => {
    if (!drawing.value || pickedCount() < 3) {
      return;
    }
    event.preventDefault();
    event.stopPropagation();
    finishDraw();
  };
  onMapContextMenu = (event) => {
    if (mode.value !== "draw") {
      return;
    }
    event.preventDefault();
    event.stopPropagation();
    undoDrawPoint();
  };
  box.addEventListener("dblclick", onMapDblClick, true);
  box.addEventListener("contextmenu", onMapContextMenu, true);
}

function unbindFinishGesture(): void {
  if (mapBox && onMapDblClick) {
    mapBox.removeEventListener("dblclick", onMapDblClick, true);
  }
  if (mapBox && onMapContextMenu) {
    mapBox.removeEventListener("contextmenu", onMapContextMenu, true);
  }
  mapBox = null;
  onMapDblClick = null;
  onMapContextMenu = null;
}

function undoDrawPoint(): void {
  if (!editor) {
    return;
  }
  if (typeof editor.undo === "function") {
    editor.undo();
    return;
  }
  const event = new KeyboardEvent("keydown", {
    key: "z",
    code: "KeyZ",
    ctrlKey: true,
    bubbles: true,
    cancelable: true,
  });
  if (mapBox) {
    mapBox.dispatchEvent(event);
  }
  document.dispatchEvent(event);
}

function onMapClick(event: TMapEvent): void {
  if (!drawing.value) {
    return;
  }
  const point = latLngOf(event && (event.latLng || event.latlng));
  if (!point) {
    return;
  }
  clickRing = dedupeRing((clickRing || []).concat([point]));
  pointCount.value = pickedCount();
}

function onDrawing(evt: unknown): void {
  const payload = evt as { geometry?: { paths?: unknown } } | null;
  const ring = dedupeRing(ringFromPaths(payload?.geometry?.paths));
  if (!ring.length) {
    return;
  }
  draftRing = ring;
  pointCount.value = pickedCount();
}

function pickedCount() {
  return Math.max((draftRing || []).length, (clickRing || []).length);
}

function pickedRing() {
  const editorRing = dedupeRing(draftRing || []);
  const clickRingDeduped = dedupeRing(clickRing || []);
  if (clickRingDeduped.length >= 3) {
    return clickRingDeduped;
  }
  return editorRing.length >= clickRingDeduped.length ? editorRing : clickRingDeduped;
}

function startDraw() {
  if (!editor || !polygon) {
    return;
  }
  mode.value = "draw";
  drawing.value = true;
  pointCount.value = 0;
  draftRing = [];
  clickRing = [];
  pendingRing = null;
  editor.setActiveOverlay?.(OVERLAY_ID);
  if (editor.setSelectable) {
    editor.setSelectable(false);
  }
  if (TMap) editor.setActionMode?.(TMap.tools.constants.EDITOR_ACTION.DRAW);
}

function startEdit() {
  if (!editor) {
    return;
  }
  if (drawing.value && pickedCount() >= 3) {
    finishDraw();
  } else if (typeof editor.stop === "function") {
    try {
      editor.stop();
    } catch (e) {
      // 没有进行中的绘制时停止会抛错
    }
  }
  mode.value = "edit";
  drawing.value = false;
  pointCount.value = 0;
  draftRing = [];
  clickRing = [];
  pendingRing = null;
  if (editor.setSelectable) {
    editor.setSelectable(true);
  }
  if (TMap) editor.setActionMode?.(TMap.tools.constants.EDITOR_ACTION.INTERACT);
  fitAll();
}

function finishDraw() {
  if (!editor || !polygon || !drawing.value) {
    return;
  }
  const ring = pickedRing();
  if (ring.length < 3) {
    Message.warning("至少点击 3 个顶点后再结束");
    return;
  }
  pendingRing = ring;
  const before = (areas || []).length;
  if (typeof editor.stop === "function") {
    try {
      editor.stop();
    } catch (e) {
      // 编辑器中断绘制时可能抛错，随后用已选顶点落图
    }
  }
  if ((areas || []).length === before && pendingRing) {
    appendArea("fence-" + Date.now(), pendingRing);
  }
  pendingRing = null;
}

function deleteSelected() {
  if (!editor || mode.value !== "edit") {
    Message.warning("请先进入编辑模式并选中区域");
    return;
  }
  const selected = editor.getSelectedList?.() ?? [];
  if (!selected.length) {
    Message.warning("请先选中要删除的区域");
    return;
  }
  const ids = selected.map((item) => item?.id).filter(Boolean);
  if (editor.delete) {
    editor.delete();
  }
  areas = (areas || []).filter((area) => !ids.includes(area.id));
  redrawAreas();
  publishAreas();
}

function onDrawComplete(geometry: unknown): void {
  if (!polygon) {
    return;
  }
  let ring = ringFromGeometry(geometry);
  if (ring.length < 3) {
    ring = pendingRing || pickedRing();
  }
  pendingRing = null;
  if (ring.length < 3) {
    return;
  }
  const geo = geometry as { id?: string | number } | null;
  appendArea(geo?.id || "fence-" + Date.now(), ring);
}

function onAdjustComplete(geometry: unknown): void {
  const ring = ringFromGeometry(geometry);
  const id = (geometry as { id?: string | number } | null)?.id;
  if (!id || ring.length < 3) {
    return;
  }
  const list = (areas || []).slice();
  const index = list.findIndex((item) => item.id === id);
  if (index >= 0) {
    list[index] = { id, ring };
  } else {
    list.push({ id, ring });
  }
  areas = list;
  publishAreas();
}

function onDeleteComplete(list?: unknown[] | null): void {
  const ids = (list ?? [])
    .map((item) => (item as { id?: string | number } | null)?.id)
    .filter(Boolean);
  if (!ids.length) {
    return;
  }
  areas = (areas || []).filter((area) => !ids.includes(area.id));
  publishAreas();
}

function appendArea(id: string | number, ring?: FencePoint[]): void {
  const clean = dedupeRing(ring || []);
  if (clean.length < 3) {
    return;
  }
  const list = (areas || []).filter((area) => area.id !== id);
  list.push({ id, ring: clean });
  areas = list;
  redrawAreas();
  publishAreas();
  draftRing = [];
  clickRing = [];
  pointCount.value = 0;
  fitAll();
  if (mode.value === "draw" && editor && TMap) {
    drawing.value = true;
    if (editor.setSelectable) {
      editor.setSelectable(false);
    }
    editor.setActionMode?.(TMap.tools.constants.EDITOR_ACTION.DRAW);
  }
}

function redrawAreas(): void {
  const sdk = TMap;
  if (!polygon || !sdk) {
    return;
  }
  polygon.setGeometries(
    (areas || []).map((area) => ({
      id: area.id,
      styleId: "highlight",
      paths: area.ring.map((point) => new sdk.LatLng(point.lat, point.lng)),
    })),
  );
}

function publishAreas() {
  const list = areas || [];
  areaCount.value = list.length;
  if (!list.length) {
    committedJson = "";
    if (props.modelValue) {
      emit("update:modelValue", "");
    }
    return;
  }
  const json = JSON.stringify({
    paths: list.map((area) =>
      area.ring.map((point) => [
        Number(Number(point.lng).toFixed(6)),
        Number(Number(point.lat).toFixed(6)),
      ]),
    ),
  });
  committedJson = json;
  if (json !== (props.modelValue || "")) {
    emit("update:modelValue", json);
  }
}

function renderPolygons(polygons?: unknown): void {
  if (!polygon || !TMap || !editor) {
    return;
  }
  if (typeof editor.stop === "function") {
    try {
      editor.stop();
    } catch (e) {
      // 初始化时没有进行中的绘制
    }
  }
  areas = (Array.isArray(polygons) ? polygons : []).map((ring, index) => ({
    id: "fence-" + index,
    ring: ring as FencePoint[],
  }));
  redrawAreas();
  areaCount.value = areas.length;
  committedJson = props.modelValue || "";
  mode.value = "edit";
  drawing.value = false;
  pointCount.value = 0;
  editor.setActiveOverlay?.(OVERLAY_ID);
  if (editor.setSelectable) {
    editor.setSelectable(true);
  }
  if (TMap) editor.setActionMode?.(TMap.tools.constants.EDITOR_ACTION.INTERACT);
  fitAll();
}

function fitAll(): void {
  const sdk = TMap;
  const mapInstance = map;
  if (!mapInstance || !sdk) {
    return;
  }
  const points: FencePoint[] = [];
  (areas || []).forEach((area) => {
    (area.ring || []).forEach((point) => points.push(point));
  });
  if (points.length < 2) {
    return;
  }
  const bounds = new sdk.LatLngBounds() as {
    extend: (point: unknown) => void;
  };
  points.forEach((point) => bounds.extend(new sdk.LatLng(point.lat, point.lng)));
  mapInstance.fitBounds?.(bounds, { padding: 48 });
}

function currentJson() {
  return committedJson || "";
}

function destroyMap() {
  ready.value = false;
  booting = false;
  drawing.value = false;
  unbindFinishGesture();
  const oldEditor = editor;
  const oldMap = map;
  editor = null;
  map = null;
  polygon = null;
  suggestion = null;
  try {
    if (oldEditor && typeof oldEditor.destroy === "function") {
      oldEditor.destroy();
    }
  } catch (e) {
    // 容器已隐藏时，腾讯地图会在销毁过程中抛 far <= 0
  }
  try {
    if (oldMap && typeof oldMap.destroy === "function") {
      oldMap.destroy();
    }
  } catch (e) {
    // 同上
  }
}

/** 腾讯地图脚本需要 window.process（浏览器里没有） */
interface WindowWithTMap extends Window {
  TMap?: TMapSdk;
  process?: {
    env?: Record<string, string>;
    browser?: boolean;
    stderr?: { isTTY: boolean };
    emitWarning?: () => void;
  };
}

function fenceWindow(): WindowWithTMap {
  return window as unknown as WindowWithTMap;
}

function ensureProcessShim(): void {
  const current = fenceWindow().process;
  if (!current || typeof current !== "object") {
    fenceWindow().process = {
      env: { NODE_ENV: "production" },
      browser: true,
      stderr: { isTTY: false },
      emitWarning() {},
    };
    return;
  }
  if (!current.env) {
    current.env = { NODE_ENV: "production" };
  }
  if (!current.stderr) {
    current.stderr = { isTTY: false };
  }
  if (typeof current.emitWarning !== "function") {
    current.emitWarning = function () {};
  }
}

function loadTMap(key: string): Promise<TMapSdk> {
  const sdk = fenceWindow().TMap;
  if (sdk?.tools && sdk?.service) {
    return Promise.resolve(sdk);
  }
  if (!tmapPending) {
    tmapPending = new Promise<TMapSdk>((resolve, reject) => {
      ensureProcessShim();
      const script = document.createElement("script");
      script.charset = "utf-8";
      script.async = false;
      script.src =
        "https://map.qq.com/api/gljs?v=1.exp&libraries=tools,service&key=" +
        encodeURIComponent(key);
      script.onload = () => {
        const loaded = fenceWindow().TMap;
        if (loaded) {
          resolve(loaded);
        } else {
          reject(new Error("TMap missing"));
        }
      };
      script.onerror = () => reject(new Error("TMap load failed"));
      document.head.appendChild(script);
    });
  }
  return tmapPending;
}

function dedupeRing(ring?: FencePoint[] | null): FencePoint[] {
  const result: FencePoint[] = [];
  (ring ?? []).forEach((point) => {
    const last = result[result.length - 1];
    if (last && Math.abs(last.lat - point.lat) < 1e-6 && Math.abs(last.lng - point.lng) < 1e-6) {
      return;
    }
    result.push(point);
  });
  if (result.length > 3) {
    const first = result[0];
    const end = result[result.length - 1];
    if (Math.abs(first.lat - end.lat) < 1e-6 && Math.abs(first.lng - end.lng) < 1e-6) {
      result.pop();
    }
  }
  return result;
}

function asArray(value: unknown): unknown[] {
  if (!value) {
    return [];
  }
  if (Array.isArray(value)) {
    return value;
  }
  const list = value as { getLength?: () => number; getAt?: (i: number) => unknown };
  if (typeof list.getLength === "function" && typeof list.getAt === "function") {
    const out: unknown[] = [];
    const size = list.getLength();
    for (let i = 0; i < size; i += 1) {
      out.push(list.getAt(i));
    }
    return out;
  }
  return [];
}

function ringFromGeometry(geometry: unknown): FencePoint[] {
  if (!geometry) {
    return [];
  }
  const geo = geometry as {
    paths?: unknown;
    path?: unknown;
    points?: unknown;
  };
  const ring = longestRing(geo.paths || geo.path || geo.points || geometry);
  return dedupeRing(ring);
}

function longestRing(value: unknown, depth = 0): FencePoint[] {
  if (!value || depth > 5) {
    return [];
  }
  const point = latLngOf(value);
  if (point) {
    return [point];
  }
  const list = asArray(value);
  if (list.length) {
    const flat = list
      .map((item) => latLngOf(item))
      .filter((item): item is FencePoint => item !== null);
    if (flat.length >= 3) {
      return flat;
    }
    let best: FencePoint[] = flat;
    list.forEach((item) => {
      const nested = longestRing(item, (depth || 0) + 1);
      if (nested.length > best.length) {
        best = nested;
      }
    });
    return best;
  }
  if (typeof value === "object") {
    const obj = value as { paths?: unknown; path?: unknown; points?: unknown };
    return longestRing(obj.paths || obj.path || obj.points, depth + 1);
  }
  return [];
}

function ringFromPaths(paths: unknown): FencePoint[] {
  return dedupeRing(longestRing(paths, 0));
}

function latLngOf(point: unknown): FencePoint | null {
  if (!point || typeof point !== "object") {
    return null;
  }
  if (Array.isArray(point)) {
    return latLngFromPair(point[0], point[1]);
  }
  const record = point as Record<string, unknown>;
  const lat = readNumber(record, ["getLat", "getLatitude"], ["lat", "latitude"]);
  const lng = readNumber(record, ["getLng", "getLongitude"], ["lng", "longitude"]);
  if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
    return null;
  }
  return { lat, lng };
}

function latLngFromPair(first: unknown, second: unknown): FencePoint | null {
  const a = Number(first);
  const b = Number(second);
  if (!Number.isFinite(a) || !Number.isFinite(b)) {
    return null;
  }
  if (Math.abs(a) > 90 && Math.abs(b) <= 90) {
    return { lng: a, lat: b };
  }
  if (Math.abs(b) > 90 && Math.abs(a) <= 90) {
    return { lng: b, lat: a };
  }
  return { lng: a, lat: b };
}

function readNumber(point: Record<string, unknown>, methods: string[], fields: string[]): number {
  for (let i = 0; i < methods.length; i += 1) {
    const name = methods[i];
    if (typeof point[name] === "function") {
      const value = Number(point[name]());
      if (Number.isFinite(value)) {
        return value;
      }
    }
  }
  for (let i = 0; i < fields.length; i += 1) {
    const value = Number(point[fields[i]]);
    if (Number.isFinite(value)) {
      return value;
    }
  }
  return NaN;
}

function parsePolygons(raw?: string | null): FencePoint[][] {
  if (!raw) {
    return [];
  }
  try {
    const data = typeof raw === "string" ? JSON.parse(raw) : raw;
    if (!data) {
      return [];
    }
    const parsed = data as { paths?: unknown; path?: unknown };
    const source: unknown[] = Array.isArray(parsed.paths)
      ? parsed.paths
      : Array.isArray(parsed.path)
        ? [parsed.path]
        : [];
    return source.map((item) => readRing(item)).filter((ring) => ring.length >= 3);
  } catch (e) {
    return [];
  }
}

function readRing(path: unknown): FencePoint[] {
  if (!Array.isArray(path)) {
    return [];
  }
  return dedupeRing(
    (path as unknown[][])
      .map((point): FencePoint | null => {
        if (!Array.isArray(point) || point.length < 2) {
          return null;
        }
        const lng = Number(point[0]);
        const lat = Number(point[1]);
        if (!Number.isFinite(lng) || !Number.isFinite(lat)) {
          return null;
        }
        return { lng, lat };
      })
      .filter((item): item is FencePoint => item !== null),
  );
}
</script>

<style scoped>
.fence {
  position: relative;
  width: 720px;
  max-width: 100%;
}
.fence-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}
.fence-toolbar .el-input {
  width: 280px;
}
.fence-tips {
  position: absolute;
  z-index: 1001;
  left: 0;
  top: 40px;
  width: 280px;
  max-height: 240px;
  overflow: auto;
  margin: 0;
  padding: 0;
  list-style: none;
  background: #fff;
  border: 1px solid #e4e7ed;
}
.fence-tips li {
  padding: 6px 10px;
  cursor: pointer;
}
.fence-tips li:hover {
  background: #f5f7fa;
}
.fence-tips p {
  margin: 0;
}
.fence-tips p:last-child {
  color: #909399;
  font-size: 12px;
}
.fence-map {
  width: 100%;
  height: 480px;
  border: 1px solid #e4e7ed;
}
.fence-hint {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
  line-height: 1.6;
}
.fence-desc {
  margin: 8px 0 0;
  padding: 0;
  list-style: none;
  color: #909399;
  font-size: 12px;
  line-height: 1.7;
}
.fence-desc span {
  margin-right: 6px;
  color: #606266;
}
</style>
