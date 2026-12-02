/**
 * `v-hotzone-resize`：拖拽热区四角 / 四边的控制点改变尺寸。
 *
 * 控制点通过 `data-pointer` 标记（dealTL / dealTC / dealTR / dealCL / dealCR / dealBL / dealBC / dealBR），
 * 计算过程与新增热区一致：先用对应方向函数算增量，再做边界与重叠修正。
 */
import type { ObjectDirective } from "vue";
import hotzone, { type Rect } from "@/utils/hotzone-geometry";
import type { HotzoneDirectiveContext } from "@/types/hotzone";

/** 控制点 → 计算函数（dealTL 等） */
const POINTER_HANDLERS: Record<
  string,
  (item: Rect, moveX: number, moveY: number) => Partial<Rect>
> = {
  dealTL: hotzone.dealTL,
  dealTC: hotzone.dealTC,
  dealTR: hotzone.dealTR,
  dealCL: hotzone.dealCL,
  dealCR: hotzone.dealCR,
  dealBL: hotzone.dealBL,
  dealBC: hotzone.dealBC,
  dealBR: hotzone.dealBR,
};

const vHotzoneResize: ObjectDirective<HTMLElement, unknown> = {
  mounted(el, binding) {
    const handleMouseDown = (e: MouseEvent) => {
      const ctx = binding.instance as unknown as HotzoneDirectiveContext | null;
      if (!ctx) return;

      const pointer = (e.target as HTMLElement).dataset.pointer;
      const handler = pointer ? POINTER_HANDLERS[pointer] : undefined;
      if (!handler) return;

      e.stopPropagation();

      const zone = el.parentElement as HTMLElement;
      const setting = ctx.setting;
      const currentIndex = ctx.index;
      const container = hotzone.getOffset(zone.parentElement as HTMLElement);
      let itemInfo: Rect = {
        width: hotzone.getOffset(zone).width,
        height: hotzone.getOffset(zone).height,
        top: (setting.topPer || 0) * container.height,
        left: (setting.leftPer || 0) * container.width,
      };
      let preX = hotzone.getPageX(e);
      let preY = hotzone.getPageY(e);
      let moved = false;

      ctx.handlehideZone(true);

      const handleChange = (ev: MouseEvent) => {
        ev.preventDefault();
        moved = true;

        const moveX = hotzone.getPageX(ev) - preX;
        const moveY = hotzone.getPageY(ev) - preY;

        preX = hotzone.getPageX(ev);
        preY = hotzone.getPageY(ev);

        const styleInfo = handler(itemInfo, moveX, moveY);
        itemInfo = hotzone.dealEdgeValue(
          itemInfo,
          styleInfo,
          container,
          ctx.$parent.zones,
          currentIndex,
        );

        Object.assign(zone.style, {
          top: `${itemInfo.top}px`,
          left: `${itemInfo.left}px`,
          width: `${itemInfo.width}px`,
          height: `${itemInfo.height}px`,
        });
      };

      const handleMouseUp = () => {
        if (moved) {
          moved = false;
          ctx.changeInfo({
            topPer: hotzone.decimalPoint(itemInfo.top / container.height),
            leftPer: hotzone.decimalPoint(itemInfo.left / container.width),
            widthPer: hotzone.decimalPoint(itemInfo.width / container.width),
            heightPer: hotzone.decimalPoint(itemInfo.height / container.height),
          });

          Object.assign(zone.style, {
            top: `${itemInfo.top}px`,
            left: `${itemInfo.left}px`,
            width: `${itemInfo.width}px`,
            height: `${itemInfo.height}px`,
          });
        }
        ctx.handlehideZone(false);

        window.removeEventListener("mousemove", handleChange);
        window.removeEventListener("mouseup", handleMouseUp);
      };

      window.addEventListener("mousemove", handleChange, { passive: false });
      window.addEventListener("mouseup", handleMouseUp, { passive: false });
    };

    el.__hotzoneResizeDestroy = () => el.removeEventListener("mousedown", handleMouseDown);
    el.addEventListener("mousedown", handleMouseDown, { passive: false });
  },
  beforeUnmount(el) {
    el.__hotzoneResizeDestroy?.();
  },
};

export default vHotzoneResize;
