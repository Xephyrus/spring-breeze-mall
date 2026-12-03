import { INVOICE_PRINT_STYLES } from "./print-invoice-styles";

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

/**
 * 打印指定 DOM 区域（支持标准 A4 纵向与完整打印样式隔离）
 */
export function printElement(elementId: string, title: string = "打印发货单") {
  const el = document.getElementById(elementId);
  if (!el) {
    return;
  }
  const iframe = document.createElement("iframe");
  iframe.style.cssText = "position:fixed;right:0;bottom:0;width:0;height:0;border:0";
  document.body.appendChild(iframe);
  const doc = iframe.contentWindow!.document!;
  doc.open();
  doc.write(
    `<!DOCTYPE html><html><head><title>${escapeHtml(title)}</title><style>${INVOICE_PRINT_STYLES}</style></head><body>${el.innerHTML}</body></html>`,
  );
  doc.close();
  iframe.contentWindow!.focus();
  setTimeout(() => {
    iframe.contentWindow!.print();
    setTimeout(() => {
      if (document.body.contains(iframe)) {
        document.body.removeChild(iframe);
      }
    }, 1500);
  }, 100);
}
