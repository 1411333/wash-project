# 若 build 仍报 logError 的说明

已在 package.json 将 vue 与 @vue/runtime-core 固定为 3.4.27。请按顺序执行：

1. 删除依赖与锁文件（在 frontend 目录下）：
   - 使用 pnpm：删除 `node_modules` 和 `pnpm-lock.yaml`
   - 使用 npm：删除 `node_modules` 和 `package-lock.json`

2. 重新安装：
   - pnpm install
   - 或 npm install

3. 再执行：
   - npm run build:mp-weixin

若仍报 "logError is not exported"，可在 package.json 的 "devDependencies" 中为 pnpm 增加 overrides（与顶层平级）：

  "pnpm": {
    "overrides": {
      "vue": "3.4.27",
      "@vue/runtime-core": "3.4.27"
    }
  }

保存后重新执行步骤 1～3。
