/**
 * Convert defineComponent Options SFCs (seller decorate leftovers) to script setup.
 * Heuristic: data/methods/created/computed only; preserve props.res mutation.
 */
import fs from "fs";
import path from "path";

const files = process.argv.slice(2);
if (!files.length) {
  console.error("pass files");
  process.exit(1);
}

function convert(content, file) {
  const m = content.match(/<script[^>]*>([\s\S]*?)<\/script>/);
  if (!m) return null;
  const script = m[1];
  if (!script.includes("defineComponent")) return null;

  const imports = [...script.matchAll(/^import .+;$/gm)]
    .map((x) => x[0])
    .filter((line) => !line.includes("defineComponent"));
  // ensure vue imports
  let vueImports = new Set();
  const vueImport = script.match(/import\s*\{([^}]*)\}\s*from\s*["']vue["']/);
  if (vueImport) {
    vueImport[1].split(",").forEach((s) => {
      const n = s.trim();
      if (n && n !== "defineComponent") vueImports.add(n);
    });
  }

  const name = script.match(/name:\s*["']([^"']+)["']/)?.[1] || path.basename(file, ".vue");
  const hide = /hideDecorateTitle:\s*true/.test(script);
  const defaultsMatch = script.match(/const DEFAULTS\s*=\s*(\{[\s\S]*?\});/);
  const defaultsBlock = defaultsMatch ? `const DEFAULTS = ${defaultsMatch[1]};\n\n` : "";

  const dataMatch = script.match(/data\s*\(\s*\)\s*\{\s*return\s*\{([\s\S]*?)\}\s*;?\s*\},/);
  let dataDecls = "";
  if (dataMatch) {
    vueImports.add("ref");
    const body = dataMatch[1];
    // naive split by top-level commas is hard; handle common patterns
    if (/defaults\s*:\s*DEFAULTS/.test(body)) dataDecls += "const defaults = DEFAULTS;\n";
    // activeTab: "content"
    const active = body.match(/activeTab\s*:\s*["']([^"']+)["']/);
    if (active) dataDecls += `const activeTab = ref(${JSON.stringify(active[1])});\n`;
    // tabs: [ ... ]
    const tabs = body.match(/tabs\s*:\s*(\[[\s\S]*?\])/);
    if (tabs) dataDecls += `const tabs = ${tabs[1]};\n`;
    // other array/object constants
    for (const key of [
      "textStyleOptions",
      "lineStyleOptions",
      "layoutOptions",
      "sortOptions",
      "swiperStyleOptions",
    ]) {
      const re = new RegExp(`${key}\\s*:\\s*(\\[[\\s\\S]*?\\])`);
      const hit = body.match(re);
      if (hit) dataDecls += `const ${key} = ${hit[1]};\n`;
    }
    if (/legacy\s*:/.test(body)) dataDecls += "const legacy = ref(false);\n";
    if (/picModelFlag\s*:/.test(body)) dataDecls += "const picModelFlag = ref(false);\n";
    if (/categoryTree\s*:/.test(body)) dataDecls += "const categoryTree = ref([] as any[]);\n";
    if (/brandList\s*:/.test(body)) dataDecls += "const brandList = ref([] as any[]);\n";
    if (/cascaderProps\s*:/.test(body)) {
      const hit = body.match(/cascaderProps\s*:\s*(\{[\s\S]*?\})/);
      if (hit) dataDecls += `const cascaderProps = ${hit[1]};\n`;
    }
  }

  // methods block
  const methodsMatch = script.match(/methods\s*:\s*\{([\s\S]*?)\}\s*,?\s*(computed|watch|created|mounted|$)/);
  let methods = "";
  if (methodsMatch) {
    let mb = methodsMatch[1];
    // convert method(foo) { this.res -> props.res; this.x -> x.value for known refs
    mb = mb.replace(/this\.res/g, "props.res");
    mb = mb.replace(/this\.\$nextTick/g, "nextTick");
    if (mb.includes("nextTick")) vueImports.add("nextTick");
    mb = mb.replace(/this\.(activeTab|legacy|picModelFlag|categoryTree|brandList)/g, "$1.value");
    // method shorthand to function
    mb = mb.replace(/^\s*(\w+)\s*\(/gm, "function $1(");
    methods = "\n" + mb.trim() + "\n";
  }

  // computed
  const computedMatch = script.match(/computed\s*:\s*\{([\s\S]*?)\}\s*,?\s*(methods|watch|created|mounted|$)/);
  let computeds = "";
  if (computedMatch) {
    vueImports.add("computed");
    const fnRe = /(\w+)\s*\(\s*\)\s*\{([\s\S]*?)\}(?=\s*,?\s*(?:\w+\s*\(|$))/g;
    let cm;
    while ((cm = fnRe.exec(computedMatch[1]))) {
      let body = cm[2].replace(/this\.res/g, "props.res").replace(/this\./g, "");
      computeds += `\nconst ${cm[1]} = computed(() => {${body}});\n`;
    }
  }

  // created
  const createdMatch = script.match(/created\s*\(\s*\)\s*\{([\s\S]*?)\}\s*,/);
  let created = "";
  if (createdMatch) {
    created =
      "\n" +
      createdMatch[1]
        .replace(/this\.res/g, "props.res")
        .replace(/this\.(activeTab|legacy|picModelFlag|categoryTree|brandList)/g, "$1.value")
        .replace(/this\./g, "") +
      "\n";
  }

  const vueLine = `import { ${["ref", ...[...vueImports].filter((x) => x !== "ref")].join(", ")} } from "vue";`;
  const otherImports = imports.filter((l) => !l.includes('from "vue"') && !l.includes("from 'vue'"));

  const setup = `<script setup lang="ts">
${vueLine}
${otherImports.join("\n")}

${defaultsBlock}defineOptions({ name: ${JSON.stringify(name)}${hide ? ", hideDecorateTitle: true" : ""} });

const props = defineProps<{
  res: { name?: string; options?: Record<string, any>; [key: string]: any };
}>();

${dataDecls}${computeds}${methods}${created}</script>`;

  return content.replace(/<script[^>]*>[\s\S]*?<\/script>/, setup);
}

let ok = 0;
for (const file of files) {
  const content = fs.readFileSync(file, "utf8");
  const next = convert(content, file);
  if (!next) {
    console.log("FAIL", file);
    continue;
  }
  fs.writeFileSync(file, next, "utf8");
  console.log("OK", file);
  ok++;
}
console.log("done", ok);
