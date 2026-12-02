/**
 * `v-hotzone-add`：在画布空白处按住拖动，拖出一个新热区。
 *
 * 按下时记录起点，拖动过程中用 `dealBR` 计算宽高并做边界修正；
 * 松开鼠标时按「是否超过最小尺寸」决定新增还是丢弃。
 */
import type { ObjectDirective } from "vue";
import hotzone from "@/utils/hotzone-geometry";
import type { HotzoneDirectiveContext } from "@/types/hotzone";

const vHotzoneAdd: ObjectDirective<HTMLElement, unknown> = {
  mounted(el, binding) {
    const handleMouseDown = (e: MouseEvent) => {
      const ctx = binding.instance as unknown as HotzoneDirectiveContext | null;
      if (!ctx) return;

      e.preventDefault();

      let itemInfo = {
        top: hotzone.getDistanceY(e, el),
        left: hotzone.getDistanceX(e, el),
        width: 0,
        height: 0,
      };
      const container = hotzone.getOffset(el);

      const setting: Record<string, number> = {
        topPer: hotzone.decimalPoint(itemInfo.top / container.height),
        leftPer: hotzone.decimalPoint(itemInfo.left / container.width),
        widthPer: 0,
        heightPer: 0,
      };
      let preX = hotzone.getPageX(e);
      let preY = hotzone.getPageY(e);

      ctx.addItem(setting);

      const handleChange = (ev: MouseEvent) => {
        ev.preventDefault();

        const moveX = hotzone.getPageX(ev) - preX;
        const moveY = hotzone.getPageY(ev) - preY;
        preX = hotzone.getPageX(ev);
        preY = hotzone.getPageY(ev);

        // 新建时不做最小尺寸限制
        const styleInfo = hotzone.dealBR(itemInfo, moveX, moveY, 0);

        itemInfo = hotzone.dealEdgeValue(itemInfo, styleInfo, container, ctx.zones);

        const preview = el.lastElementChild as HTMLElement | null;
        if (preview) {
          Object.assign(preview.style, {
            top: `${itemInfo.top}px`,
            left: `${itemInfo.left}px`,
            width: `${itemInfo.width}px`,
            height: `${itemInfo.height}px`,
          });
        }
      };

      const handleMouseUp = () => {
        const perInfo: Record<string, number | string> = {
          topPer: hotzone.decimalPoint(itemInfo.top / container.height),
          leftPer: hotzone.decimalPoint(itemInfo.left / container.width),
          widthPer: hotzone.decimalPoint(itemInfo.width / container.width),
          heightPer: hotzone.decimalPoint(itemInfo.height / container.height),
          img: "",
          link: "",
          type: "",
          title: "",
        };

        if (ctx.isOverRange()) {
          ctx.overRange();
        } else if (container.height < hotzone.MIN_LIMIT && itemInfo.width > hotzone.MIN_LIMIT) {
          // 画布太矮：整行铺满
          ctx.changeItem({ ...perInfo, topPer: 0, heightPer: 1 }, true);
        } else if (container.width < hotzone.MIN_LIMIT && itemInfo.height > hotzone.MIN_LIMIT) {
          // 画布太窄：整列铺满
          ctx.changeItem({ ...perInfo, leftPer: 0, widthPer: 1 }, true);
        } else if (itemInfo.width > hotzone.MIN_LIMIT && itemInfo.height > hotzone.MIN_LIMIT) {
          ctx.changeItem(perInfo, true);
        } else {
          ctx.eraseItem();
        }

        window.removeEventListener("mousemove", handleChange);
        window.removeEventListener("mouseup", handleMouseUp);
      };

      window.addEventListener("mousemove", handleChange, { passive: false });
      window.addEventListener("mouseup", handleMouseUp, { passive: false });
    };

    el.__hotzoneAddDestroy = () => el.removeEventListener("mousedown", handleMouseDown);
    el.addEventListener("mousedown", handleMouseDown, { passive: false });
  },
  beforeUnmount(el) {
    el.__hotzoneAddDestroy?.();
  },
};

export default vHotzoneAdd;
