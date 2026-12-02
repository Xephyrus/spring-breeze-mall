<template>

  <div class="row-wrapper" :style="rowWrapperStyle">

    <div class="row-inner-flex" :style="rowInnerFlexStyle">

      <div

        v-for="comp in row.components"

        :key="comp.id"

        class="component-cell"

        :style="getComponentCellStyle(comp.componentStyle, row.rowStyle, row.components ? row.components.length : 1, comp.type)"

      >

        <component

          :is="resolveComponent(comp.type)"

          v-if="resolveComponent(comp.type)"
          :component="comp"

          :options="comp.options || {}"

          :component-style="comp.componentStyle || {}"

          :row-style="row.rowStyle || {}"

        />

        <div v-else class="unknown-component-placeholder">

          未知组件: {{ comp.type }}

        </div>

      </div>

    </div>

  </div>

</template>



<script setup lang="ts">
import { computed } from 'vue';
import type { CSSProperties } from 'vue';

import { resolveComponent } from './registry.js';
import { asArray, asNumber, asString } from '@/types/vo/common';

/** 自动高度组件：行高只作 min-height，实际高度由内容撑开 */
const AUTO_HEIGHT_TYPES = [
  'goodsGrid',
  'gridFloor',
  'bannerFloor',
  'goodsBar',
  'channelFloor',
  'goodsList',
  'recommendFeed',
  'articleContent',
  'brandWall',
  'channelGrid',
  'couponList',
];

/** 装修行内的组件节点：id/type 定位组件，options 与 componentStyle 来自后端装修配置 */
interface RowComponentNode {
  id?: string | number;
  type?: string;
  options?: Record<string, unknown>;
  componentStyle?: Record<string, unknown>;
}

/** 装修行：components 为行内组件，rowStyle 为行级样式（字段宽松，用到时逐项收窄） */
interface DecoratedRow {
  components?: RowComponentNode[];
  rowStyle?: Record<string, unknown>;
}

const props = defineProps<{ row: DecoratedRow }>();

const hasAutoComp = computed(() => {
  const components = props.row.components ?? [];
  return components.some((c) => AUTO_HEIGHT_TYPES.includes(asString(c.type)));
});

const rowWrapperStyle = computed<CSSProperties>(() => {
  const s = props.row.rowStyle ?? {};
  const style: CSSProperties = {};

  // 宽度 (width)
  if (s.width !== undefined && s.width !== '') {
    const w = asString(s.width).trim();
    if (w && w !== '100%') {
      const num = parseInt(w, 10);
      if (!isNaN(num) && num >= 1920 && !w.endsWith('%')) {
        style.width = '100%';
      } else {
        style.width = /^\d+$/.test(w) ? `${w}px` : w;
        style.maxWidth = '100%';
      }
    } else {
      style.width = '100%';
    }
  } else {
    style.width = '100%';
  }

  // 高度 (height)
  if (s.height !== undefined && s.height !== '') {
    const h = asString(s.height).trim();
    if (h && Number(h) > 0) {
      const hVal = /^\d+$/.test(h) ? `${h}px` : h;
      if (hasAutoComp.value) {
        style.minHeight = hVal;
      } else {
        style.height = hVal;
        style.minHeight = hVal;
      }
    }
  }

  // 外边距 (margin)
  const isNarrow = style.width !== '100%';
  if (Array.isArray(s.margin)) {
    const margin = asArray<number>(s.margin);
    style.marginTop = `${margin[0] || 0}px`;
    style.marginRight = margin[1] ? `${margin[1]}px` : (isNarrow ? 'auto' : '0px');
    style.marginBottom = `${margin[2] || 0}px`;
    style.marginLeft = margin[3] ? `${margin[3]}px` : (isNarrow ? 'auto' : '0px');
  } else if (isNarrow) {
    style.marginLeft = 'auto';
    style.marginRight = 'auto';
  }

  // 内边距 (padding)
  if (Array.isArray(s.padding)) {
    const padding = asArray<number>(s.padding);
    style.paddingTop = `${padding[0] || 0}px`;
    style.paddingRight = `${padding[1] || 0}px`;
    style.paddingBottom = `${padding[2] || 0}px`;
    style.paddingLeft = `${padding[3] || 0}px`;
  }

  // 圆角 (radius)
  if (Array.isArray(s.radius)) {
    const radius = asArray<number>(s.radius);
    style.borderTopLeftRadius = `${radius[0] || 0}px`;
    style.borderTopRightRadius = `${radius[1] || 0}px`;
    style.borderBottomRightRadius = `${radius[2] || 0}px`;
    style.borderBottomLeftRadius = `${radius[3] || 0}px`;
  }

// 行背景由各组件配置统一管理

  return style;
});



const rowInnerFlexStyle = computed<CSSProperties>(() => {

  const s = props.row.rowStyle ?? {};

  const styleObj: CSSProperties = {

    display: 'flex',

    flexDirection: 'row',

    flexWrap: 'nowrap',

    alignItems: asString(s.alignItems) || 'stretch',

    justifyContent: asString(s.justifyContent) || 'flex-start',

    width: '100%',

    height: '100%',

    gap: `${asNumber(s.gap, 0)}px`

  };

  if (s.height !== undefined && s.height !== '') {
    const h = asString(s.height).trim();
    if (h && Number(h) > 0) {
      const hVal = /^\d+$/.test(h) ? `${h}px` : h;
      if (hasAutoComp.value) {
        styleObj.minHeight = hVal;
      } else {
        styleObj.height = hVal;
        styleObj.minHeight = hVal;
      }
    }
  }

  return styleObj;

});



function getComponentCellStyle(style: Record<string, unknown> | undefined, rowStyle: Record<string, unknown> = {}, totalComps = 1, compType = ''): CSSProperties {
  const isAutoHeightComp = AUTO_HEIGHT_TYPES.includes(compType);

  if (!style) return { flex: '1 1 0%' };

  const s: CSSProperties = {};

  if (rowStyle.height !== undefined && rowStyle.height !== '') {
    const rh = asString(rowStyle.height).trim();
    if (rh && Number(rh) > 0) {
      const rhVal = /^\d+$/.test(rh) ? `${rh}px` : rh;
      if (isAutoHeightComp) {
        s.minHeight = rhVal;
      } else {
        s.height = rhVal;
        s.minHeight = rhVal;
      }
    }
  }
  const gap = Number(rowStyle.gap) || 0;
  const totalGap = (totalComps > 1 && gap > 0) ? gap * (totalComps - 1) : 0;

  const widthRatio = asString(style.widthRatio);
  if (widthRatio && widthRatio !== 'auto') {
    let w = widthRatio;
    if (w === '16.67%' || w === '16.6%' || w === '16.7%') {
      w = totalGap > 0 ? `calc((100% - ${totalGap}px) / 6)` : 'calc(100% / 6)';
    } else if (w === '66.67%' || w === '66.6%' || w === '66.7%') {
      w = totalGap > 0 ? `calc((100% - ${totalGap}px) * 2 / 3)` : 'calc(100% * 2 / 3)';
    } else if (w === '33.33%' || w === '33.3%') {
      w = totalGap > 0 ? `calc((100% - ${totalGap}px) / 3)` : 'calc(100% / 3)';
    } else if (w === '50%') {
      w = totalGap > 0 ? `calc((100% - ${totalGap}px) / 2)` : '50%';
    }
    s.flex = `0 0 ${w}`;

    s.width = w;

    s.maxWidth = w;

    s.minWidth = '0';

  } else {

    s.flex = '1 1 0%';

    s.minWidth = '0';

  }



  if (Array.isArray(style.padding)) {

    const padding = asArray<number>(style.padding);

    s.paddingTop = `${padding[0] || 0}px`;

    s.paddingRight = `${padding[1] || 0}px`;

    s.paddingBottom = `${padding[2] || 0}px`;

    s.paddingLeft = `${padding[3] || 0}px`;

  }



  if (Array.isArray(style.radius)) {

    const radius = asArray<number>(style.radius);

    s.borderTopLeftRadius = `${radius[0] || 0}px`;

    s.borderTopRightRadius = `${radius[1] || 0}px`;

    s.borderBottomRightRadius = `${radius[2] || 0}px`;

    s.borderBottomLeftRadius = `${radius[3] || 0}px`;

  }



  if (Array.isArray(style.margin)) {

    const margin = asArray<number>(style.margin);

    s.marginTop = `${margin[0] || 0}px`;

    s.marginRight = `${margin[1] || 0}px`;

    s.marginBottom = `${margin[2] || 0}px`;

    s.marginLeft = `${margin[3] || 0}px`;

  }



  const bgRaw = asString(style.backgroundColor);
  if (bgRaw && bgRaw !== 'transparent') {
    let bg = bgRaw;
    if (/^rgba\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*0\s*\)$/.test(bg.trim())) {
      bg = bg.trim().replace(/,\s*0\s*\)$/, ', 1)');
    }
    s.backgroundColor = bg;
  }



  const bgImage = asString(style.backgroundImage);
  if (bgImage) {

    s.backgroundImage = `url(${bgImage})`;

    s.backgroundSize = 'cover';

    s.backgroundRepeat = 'no-repeat';

    s.backgroundPosition = 'center';

  }



  return s;

}

</script>



<style lang="scss" scoped>

.row-wrapper {

  box-sizing: border-box;

  display: flex;

  flex-direction: column;



  .row-inner-flex {

    box-sizing: border-box;

    flex: 1;

    height: 100%;

    min-height: 0;



    .component-cell {

      box-sizing: border-box;

      min-width: 0;

      display: flex;

      flex-direction: column;

      height: 100%;

      > * {
        flex: 1;
        height: 100%;
        width: 100%;
        box-sizing: border-box;
      }

    }

  }

}



.unknown-component-placeholder {

  padding: 20px;

  background: #fef2f2;

  border: 1px dashed #f87171;

  color: #dc2626;

  text-align: center;

  font-size: 13px;

  border-radius: 6px;

}

</style>

