/**
 * Convert seller Options API decorate SFCs to <script setup lang="ts">,
 * preserving mutate-res.options behavior (do NOT switch to manager emit pattern).
 */
import fs from "fs";
import path from "path";

const files = [
  "apps/seller/src/views/shop/wap/controls/gradient-field.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-blank.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-line.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-search.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-flex-one.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-rich-text.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-ad-cube.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-carousel.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-coupon.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-goods.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-notice.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-page-setting.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-title.vue",
  "apps/seller/src/views/shop/wap/config-panel/panel-video.vue",
  "apps/seller/src/views/shop/wap/template/tpl_blank.vue",
  "apps/seller/src/views/shop/wap/template/tpl_line.vue",
  "apps/seller/src/views/shop/wap/template/tpl_rich_text.vue",
  "apps/seller/src/views/shop/wap/template/tpl_article.vue",
  "apps/seller/src/views/shop/wap/template/tpl_coupon.vue",
  "apps/seller/src/views/shop/wap/template/tpl_goods.vue",
  "apps/seller/src/views/shop/wap/template/tpl_shop.vue",
];

function convertGradient(content) {
  return content.replace(
    /<script[^>]*>[\s\S]*?<\/script>/,
    `<script setup lang="ts">
defineOptions({ name: "GradientField" });

withDefaults(
  defineProps<{
    start?: string;
    end?: string;
    defaultStart?: string;
    defaultEnd?: string;
    label?: string;
  }>(),
  {
    start: "",
    end: "",
    defaultStart: "",
    defaultEnd: "",
    label: "背景颜色",
  }
);

defineEmits<{
  (e: "update:start", value: string): void;
  (e: "update:end", value: string): void;
}>();
</script>`
  );
}

function convertSimpleCreatedPanel(content) {
  const scriptMatch = content.match(/<script[^>]*>([\s\S]*?)<\/script>/);
  if (!scriptMatch) return null;
  const script = scriptMatch[1];
  if (/methods\s*:|computed\s*:|watch\s*:/.test(script)) return null;

  const imports = [...script.matchAll(/^import .+;$/gm)].map((m) => m[0]);
  const name = script.match(/name:\s*["']([^"']+)["']/)?.[1] || "Panel";
  const hide = /hideDecorateTitle:\s*true/.test(script);
  const defaultsMatch = script.match(/const DEFAULTS\s*=\s*(\{[\s\S]*?\});/);
  if (!defaultsMatch) return null;

  // data() fields besides defaults
  const dataMatch = script.match(/data\s*\(\s*\)\s*\{\s*return\s*\{([\s\S]*?)\}\s*;?\s*\}/);
  let extra = "";
  if (dataMatch) {
    const body = dataMatch[1];
    if (/defaults\s*:/.test(body)) extra += "const defaults = DEFAULTS;\n";
    const re = /(\w+)\s*:\s*(\[[\s\S]*?\]|\{[\s\S]*?\})/g;
    let m;
    while ((m = re.exec(body))) {
      if (m[1] === "defaults") continue;
      extra += `const ${m[1]} = ${m[2]};\n`;
    }
  }

  const setup = `<script setup lang="ts">
${imports.join("\n")}${imports.length ? "\n\n" : ""}const DEFAULTS = ${defaultsMatch[1]};

defineOptions({ name: ${JSON.stringify(name)}${hide ? ", hideDecorateTitle: true" : ""} });

const props = defineProps<{
  res: { name?: string; options?: Record<string, any>; [key: string]: any };
}>();

${extra}props.res.options = Object.assign({}, DEFAULTS, props.res.options ?? {});
</script>`;

  return content.replace(/<script[^>]*>[\s\S]*?<\/script>/, setup);
}

function convertTplSimple(content, file) {
  const scriptMatch = content.match(/<script[^>]*>([\s\S]*?)<\/script>/);
  if (!scriptMatch) return null;
  const script = scriptMatch[1];
  const name = script.match(/name:\s*["']([^"']+)["']/)?.[1] || path.basename(file, ".vue");
  const before = script.split(/export\s+default/)[0].trim();

  // tpl_blank style
  if (file.endsWith("tpl_blank.vue")) {
    return content.replace(
      /<script[^>]*>[\s\S]*?<\/script>/,
      `<script setup lang="ts">
import { computed } from "vue";

const px = (v: unknown) => \`\${(Number(v) || 0) / 2}px\`;

defineOptions({ name: "tpl_blank" });

const props = withDefaults(defineProps<{ res?: Record<string, any> }>(), {
  res: () => ({}),
});

const blankBg = computed(() => {
  const res = props.res || {};
  if (res.bgColor1 !== undefined) {
    return !res.bgColor2 || res.bgColor1 === res.bgColor2
      ? res.bgColor1
      : \`linear-gradient(180deg, \${res.bgColor1}, \${res.bgColor2})\`;
  }
  return res.bgColor || "#f5f5f5";
});
</script>`
    );
  }

  // Only props + methods that re-export helpers / simple computed on this.res
  if (/watch\s*:/.test(script)) return null;

  let body = "";
  if (before) body += before + "\n\n";
  body += `defineOptions({ name: ${JSON.stringify(name)} });\n\n`;
  body += `const props = withDefaults(defineProps<{ res?: Record<string, any> }>(), { res: () => ({}) });\n`;

  const computedMatch = script.match(/computed\s*:\s*\{([\s\S]*?)\}\s*,?\s*(methods|props|name|watch|$)/);
  if (computedMatch) {
    body = `import { computed } from "vue";\n` + body;
    const fnRe = /(\w+)\s*\(\s*\)\s*\{([\s\S]*?)\}(?=\s*,?\s*(?:\w+\s*\(|$))/g;
    let m;
    let any = false;
    while ((m = fnRe.exec(computedMatch[1]))) {
      any = true;
      const fnBody = m[2].replace(/this\.res/g, "props.res");
      if (/this\./.test(fnBody)) return null;
      body += `\nconst ${m[1]} = computed(() => {${fnBody}});\n`;
    }
    if (!any) return null;
  }

  // methods that are just shorthand for top-level helpers — already in scope
  if (/methods\s*:/.test(script) && !computedMatch && !/methods\s*:\s*\{[\s\S]*?\w+\s*\(/.test(script)) {
    // methods: { px } style
  } else if (/methods\s*:/.test(script) && /methods\s*:\s*\{[\s\S]*?\w+\s*\(/.test(script)) {
    // has method functions — skip for now
    if (!computedMatch) return null;
  }

  return content.replace(
    /<script[^>]*>[\s\S]*?<\/script>/,
    `<script setup lang="ts">\n${body}</script>`
  );
}

/** Fallback: keep Options API but as defineComponent under script setup is invalid.
 *  Use <script lang="ts"> with defineComponent for complex files — still typed.
 *  For plan S3 we need script setup; mark complex for manual.
 */
function wrapDefineComponent(content) {
  const scriptMatch = content.match(/<script[^>]*>([\s\S]*?)<\/script>/);
  if (!scriptMatch) return null;
  let script = scriptMatch[1];
  if (!/export\s+default\s*\{/.test(script)) return null;
  if (script.includes("defineComponent")) return null;
  script = script.replace(
    /export\s+default\s*\{/,
    "export default defineComponent({"
  );
  if (!script.includes('from "vue"') && !script.includes("from 'vue'")) {
    script = `import { defineComponent } from "vue";\n` + script;
  } else {
    script = script.replace(
      /import\s*\{([^}]*)\}\s*from\s*["']vue["']/,
      (full, inner) => {
        if (inner.includes("defineComponent")) return full;
        return `import { defineComponent, ${inner.trim()} } from "vue"`;
      }
    );
  }
  // close defineComponent(
  script = script.replace(/\};\s*$/, "});\n");
  return content.replace(
    /<script[^>]*>[\s\S]*?<\/script>/,
    `<script lang="ts">\n${script}\n</script>`
  );
}

let ok = 0;
let wrapped = 0;
let skip = 0;
for (const file of files) {
  if (!fs.existsSync(file)) {
    console.log("missing", file);
    skip++;
    continue;
  }
  let content = fs.readFileSync(file, "utf8");
  if (content.includes("<script setup")) {
    console.log("already setup", file);
    continue;
  }
  let next = null;
  if (file.endsWith("gradient-field.vue")) next = convertGradient(content);
  else if (file.includes("config-panel")) next = convertSimpleCreatedPanel(content);
  else next = convertTplSimple(content, file);

  if (!next) {
    next = wrapDefineComponent(content);
    if (next) {
      fs.writeFileSync(file, next, "utf8");
      console.log("WRAP", file);
      wrapped++;
      continue;
    }
    console.log("SKIP", file);
    skip++;
    continue;
  }
  fs.writeFileSync(file, next, "utf8");
  console.log("OK", file);
  ok++;
}
console.log({ ok, wrapped, skip });
