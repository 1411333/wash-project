// 在插件加载前设置 UNI_PLATFORM，否则会默认打成 H5
const modeIdx = process.argv.indexOf("--mode");
if (modeIdx !== -1 && process.argv[modeIdx + 1] === "mp-weixin") {
  process.env.UNI_PLATFORM = "mp-weixin";
}

import { defineConfig } from "vite";
import uni from "@dcloudio/vite-plugin-uni";

/** 为 uni-h5-vue 的 vue.runtime.esm.js 注入缺失的 logError 导出，避免 4080 系列与 Vue 运行时版本不一致报错 */
function patchUniH5VueRuntime() {
  return {
    name: "patch-uni-h5-vue-logError",
    transform(code: string, id: string) {
      if (
        id.includes("@dcloudio/uni-h5-vue") &&
        id.includes("vue.runtime.esm.js")
      ) {
        if (code.includes("logError")) return null;
        return {
          code: code.trimEnd() + "\nexport function logError() {}",
          map: null
        };
      }
      return null;
    }
  };
}

export default defineConfig({
  plugins: [patchUniH5VueRuntime(), uni()],
  build: {
    sourcemap: true
  }
});

