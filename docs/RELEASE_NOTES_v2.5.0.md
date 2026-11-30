# Trae 签到助手 v2.5.0 Release Notes

## 更新内容

本版修复登录页在旧内核（Chrome 83/84）上的两处降级缺陷，并改进缓存策略。签到、设备号、积分、保活、界面等其他功能与 2.4.7 一致。

> **给旧内核用户的重要提示**：官方登录页已升级为现代前端，大量使用 Chrome 85+ 的运行时 API（`structuredClone`、`Array.prototype.at`、`Promise.any`、`Object.hasOwn`、`findLast`、`replaceAll`、`crypto.randomUUID` 等）。这些 API 缺失属于「运行时」问题，任何语法降级或 polyfill 都无法可靠补齐。
>
> **如果你在登录页遇到「点下一步一直转圈 → 网络错误」或按钮无反应，最彻底的办法是更新系统的「Android System WebView」**（应用商店搜索更新，或系统设置 → 应用 → Android System WebView → 更新）。内核升到 Chrome 85 以上后，本 App 会自动关闭全部降级逻辑、原生加载官方页面，登录即可正常完成。本版的降级修复只是给暂时无法更新内核的老设备留一个「尽量能用、且不会更糟」的兜底。

## 本版修复

**1. 私有字段降级不再误伤字符串里的 `#`（修「点下一步没反应」）**

- 旧版用正则把源码里**所有** `#name` 改成 `_$name`，但官方登录页的 `#` 绝大多数不是私有字段，而是 XState 状态机状态 ID（`"#sso-login.larkLoginFlow"`）、颜色值（`"#0068FF"`）、SVG 引用（`"url(#white-loading_svg__a)"`）。被误改后状态机找不到目标状态，点击「下一步」无法跳转。
- 本版改为**词法扫描**：跳过字符串、模板串、注释、正则字面量，只在真正的代码位置降级私有字段。
  - 已验证：`8049.*.js` 的 398 处真私有字段全部正确降级；`7199.*.js` 的 XState 状态 ID / 颜色 / SVG 引用 0 处误伤。

**2. 拦截降级的 chunk 补回 CORS 响应头（修此前降级实现的 SSR 黑屏）**

- 官方 chunk 以 `<script type="module">` 加载，Chromium 会做 CORS 检查。旧版拦截后用不带响应头的方式返回，丢失了 CDN 原生的 `Access-Control-Allow-Origin: *`，脚本被 `blocked by CORS policy` 拒收，页面停在 SSR 骨架。
- 本版补回 `Access-Control-Allow-Origin`（有 Origin 则反射并允许凭证，否则 `*`）、`Access-Control-Allow-Methods`、`Access-Control-Allow-Headers`。

**3. 禁用缓存，避免旧版污染的脚本继续生效**

- 拦截响应加 `Cache-Control: no-store`；WebView 缓存模式改为 `LOAD_NO_CACHE`，并在启动时清一次历史缓存。避免升级后仍读到被旧版改写坏的 JS（如 `_$sso-login`）。

**4. 诊断信息更完整**

- 新增 `cors:on` 标记，可直接确认 CORS 补头是否生效；`js_patch_urls` 记录上限 4 → 12，便于确认实际命中的 chunk。

## 验证

- 用官方真实 chunk 实测：私有字段扫描器在 `8049`（398 处）与 `7199`（XState/颜色/SVG）上均正确，`#sso-login` 状态 ID 原样保留。
- 实测 CDN 原生响应确认带 `access-control-allow-origin: *`，据此确定补头策略。
- 签名证书未轮换，versionCode 15 → 18，可直接覆盖 2.4.7。

## 安装

- 下载 `TraeCheckin-2.5.0.apk`，要求 Android 7.0+（minSdk 24）。
- 可直接覆盖 2.4.7 / 2.4.6 / 2.4.5 / 2.4.4 / 2.4.3 / 2.4.2 / 2.2.0：签名证书不变，账号、签到记录、手动设置的设备号与设置全部保留。
- **建议同时把「Android System WebView」更新到最新版**，这是登录页正常工作的最佳保障。

## 校验

```
APK SHA256:        8753e66ea514ea01c5603fc3e3f740fa27aa56badffbd1bb103e051359e00059
签名证书 SHA-256:  6f53acbfb3dc6723db5239232a1b039d003e30387727844956c6061882b824b3
versionName:       2.5.0
versionCode:       18
包名:              com.traecheckin.mobile
```
```bash
sha256sum TraeCheckin-2.5.0.apk
apksigner verify --print-certs TraeCheckin-2.5.0.apk
```

## 声明

本项目为独立开发的第三方辅助工具，与字节跳动 / Trae 官方无任何关联、未获授权；
仅供学习研究，使用风险自负。本项目有许多代码直接参考原版
[`wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)；
几乎所有代码由 hy4 与 DeepSeek V4.1 Flash 编写。MIT © 2026 辉夜彩叶一休尼、我是八千代的狗。
