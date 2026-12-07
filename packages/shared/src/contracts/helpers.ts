/**
 * 契约类型的小工具。
 *
 * 后端所有接口都返回 `ResultMessage<T>`（`success` / `code` / `message` / `result`），
 * 前端 axios 封装 `getRequest<T>` 又把这个包装层还给你，所以调用方总要再取一次 `result`。
 * 与其每处手写「取 200 响应 → 取 content → 取 result」的索引类型，不如在这里收口。
 *
 * 注意：别在注释里写 content 的通配媒体类型字面量——它含有块注释的结束标记。
 */

/** 从 `ResultMessage<T>` 形状里取出 `T`（结果段非空） */
export type ApiResult<T> = T extends { result?: infer R } ? NonNullable<R> : never;

/** 取某路径 + 方法的 200 响应体类型（含 `ResultMessage` 包装） */
export type PathResponse<Paths, Path extends keyof Paths, Method extends keyof Paths[Path]> =
  Paths[Path][Method] extends { responses: infer R }
    ? R extends { 200: { content: infer C } }
      ? C extends Record<string, infer Body>
        ? Body
        : never
      : never
    : never;
