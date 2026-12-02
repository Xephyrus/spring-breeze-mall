/**
 * `v-hotzone-drag`：拖动热区整体移动。
 *
 * 移动时用 CSS transform 做跟手预览（不改布局），松开鼠标再写回百分比坐标；
 * 拖动过程中若与其它热区碰撞，则本次移动不生效。
 */
import type { ObjectDirective } from "vue";
import hotzone from "@/utils/hotzone-geometry";
import type { HotzoneDirectiveContext } from "@/types/hotzone";

const vHotzoneDrag: ObjectDirective<HTMLElement, unknown> = {
  mounted(el, binding) {
    let collision = false;

    const handleMouseDown = (e: MouseEvent) => {
      const ctx = binding.instance as unknown as HotzoneDirectiveContext | null;
      if (!ctx) return;

      e.stopPropagation();
      const container = hotzone.getOffset(el.parentElement as HTMLElement);
      const preX = hotzone.getPageX(e);
      const preY = hotzone.getPageY(e);
      let topPer = 0;
      let leftPer = 0;
      let moved = false;

      const handleChange = (ev: MouseEvent) => {
        ev.preventDefault();
        moved = true;
        collision = false;
        ctx.handlehideZone(true);

        const setting = ctx.setting;
        const currentIndex = ctx.index;
        let moveX = hotzone.getPageX(ev) - preX;
        let moveY = hotzone.getPageY(ev) - preY;

        setting.topPer = setting.topPer || 0;
        setting.leftPer = setting.leftPer || 0;
        topPer = hotzone.decimalPoint(moveY / container.height + setting.topPer);
        leftPer = hotzone.decimalPoint(moveX / container.width + setting.leftPer);

        // 左/上越界：贴边
        if (topPer < 0) {
          topPer = 0;
          moveY = -container.height * setting.topPer;
        }
        if (leftPer < 0) {
          leftPer = 0;
          moveX = -container.width * setting.leftPer;
        }

        // 右/下越界：贴边
        if (topPer + setting.heightPer > 1) {
          topPer = 1 - setting.heightPer;
          moveY = container.height * (topPer - setting.topPer);
        }
        if (leftPer + setting.widthPer > 1) {
          leftPer = 1 - setting.widthPer;
          moveX = container.width * (leftPer - setting.leftPer);
        }

        // 与其它热区碰撞检测
        if (ctx.$parent.zones.length > 1) {
          const currentZones = ctx.$parent.zones.map((zone) => ({
            left: (zone.leftPer || 0) * container.width,
            top: (zone.topPer || 0) * container.height,
            width: (zone.widthPer || 0) * container.width,
            height: (zone.heightPer || 0) * container.height,
          }));
          const changeSetting = {
            left: setting.leftPer * container.width + moveX,
            top: setting.topPer * container.height + moveY,
            width: setting.widthPer * container.width,
            height: setting.heightPer * container.height,
          };
          for (let i = 0; i < currentZones.length; i++) {
            if (
              currentIndex !== i &&
              hotzone.handleEgdeCollisions(currentZones[i], changeSetting)
            ) {
              collision = true;
              break;
            }
          }
        }
        el.style.transform = `translate(${moveX}px, ${moveY}px)`;
      };

      const handleMouseUp = () => {
        if (moved) {
          moved = false;
          el.style.transform = "translate(0, 0)";
          if (!collision) {
            ctx.changeInfo({ topPer, leftPer });
          }
        }

        ctx.handlehideZone(false);

        window.removeEventListener("mousemove", handleChange);
        window.removeEventListener("mouseup", handleMouseUp);
      };

      window.addEventListener("mousemove", handleChange, { passive: false });
      window.addEventListener("mouseup", handleMouseUp, { passive: false });
    };

    el.__hotzoneDragDestroy = () => el.removeEventListener("mousedown", handleMouseDown);
    el.addEventListener("mousedown", handleMouseDown);
  },
  beforeUnmount(el) {
    el.__hotzoneDragDestroy?.();
  },
};

export default vHotzoneDrag;
