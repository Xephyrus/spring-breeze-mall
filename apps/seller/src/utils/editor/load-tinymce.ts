/**
 * 按需加载 TinyMCE：只有用到富文本编辑器的页面才注入脚本，避免首屏全量加载。
 *
 * TinyMCE 由 public/tinymce 提供（`packages/shared/scripts/sync-tinymce.mjs` 同步），
 * 不是 npm 依赖，所以这里通过 <script> 注入并缓存 Promise。
 */
let loadingPromise: Promise<void> | null = null;

export function loadTinymce(): Promise<void> {
  if (window.tinymce) {
    return Promise.resolve();
  }
  if (!loadingPromise) {
    loadingPromise = new Promise<void>((resolve, reject) => {
      const script = document.createElement("script");
      script.src = window.location.origin + import.meta.env.BASE_URL + "tinymce/tinymce.min.js";
      script.onload = () => resolve();
      script.onerror = () => {
        loadingPromise = null;
        reject(new Error("tinymce 加载失败"));
      };
      document.head.appendChild(script);
    });
  }
  return loadingPromise;
}
