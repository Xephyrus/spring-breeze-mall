/**
 * 全局边界类型（ambient）：字段由后端契约决定、且会随后端扩容的对象。
 *
 * 为什么放在 .d.ts 里做**全局声明**：
 * - `src/types/*.d.ts` 里有若干**环境声明**（`declare module 'dplayer'` 等），
 *   一旦在里面 `import`，文件就从「环境声明」变成「模块」，原声明会失效；
 * - 装修 / 订单等 40 个文件都要用这几个类型，逐个加 import 既噪音大、也容易插错位置。
 *
 * 语义与取舍见 `src/types/loose.ts` 的说明（原本散落 67 处显式 any 的边界收口）。
 * 新代码不要引入这几个类型 —— 应当直接写具体 interface。
 */

/** 动态字段的值类型 */
// eslint-disable-next-line @typescript-eslint/no-explicit-any
declare type LooseValue = any;

/** 字段由后端契约决定的对象（替代 `Record<string, any>`） */
declare type LooseRecord = Record<string, LooseValue>;

/** 动态数组（替代 `any[]`） */
declare type LooseArray = LooseValue[];
