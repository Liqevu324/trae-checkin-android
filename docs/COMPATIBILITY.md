# 兼容性说明

## 系统要求

- Android 7.0+（minSdk 24，targetSdk 34）。
- 推荐 Android System WebView / Chrome 85+；Chrome 83/84 有内置语法降级兜底，但官方登录页依赖新内核运行时 API，仍建议更新。
- 不需要 root、LSPosed、Xposed，也不需要电脑或本地服务器。

## 已验证范围

- Android 真机（1080×2340）验证：添加账号、登录回跳、一键签到、定时签到、通知、账号导入 / 导出。
- 仓库不逐条声明具体机型与 ROM 的测试结果；下面「国产 ROM 设置」是通用路径，实际名称以系统为准。
- 如果你在某机型上遇到问题，欢迎在 Issues 中附：版本号、Android 版本、ROM、错误码与日志。

## 国产 ROM 后台设置

| ROM | 自启动 / 后台 | 电池优化 | 备注 |
|---|---|---|---|
| ColorOS / OPPO | 设置 → 应用 → 自启动 / 关联启动 | 电池 → 更多 → 睡眠待机优化 → 允许后台 | 同时允许通知 |
| OriginOS / vivo | i 管家 → 应用管理 → 自启动 | 电池 → 后台耗电管理 → 允许 | 建议锁定后台 |
| HyperOS / MIUI | 设置 → 应用设置 → 授权管理 → 自启动 | 电池 → 无限制 | 建议锁定后台 |
| EMUI / HarmonyOS | 手机管家 → 应用启动管理 → 手动管理 | 电池 → 更多 → 睡眠待机优化 | 允许自启动 / 关联启动 |
| 原生 Android | 设置 → 应用 → 电池 → 无限制 | 电池优化 → 不优化 | 允许后台运行 |

> 不同系统版本的菜单名称可能不同；找不到时在设置里搜索「自启动」「电池优化」「后台运行」。

## WebView

- 登录页是 React 应用，官方 JS 已使用 Chrome 85+ 的运行时 API（`structuredClone`、`Array.at`、`Promise.any`、`Object.hasOwn` 等），语法降级与 polyfill 都无法完整补齐。
- App 对 Chrome 83/84 保留兜底降级：按官方 CDN 全量匹配 `/static/js/*.js`，私有字段走词法扫描、逻辑赋值展开，并补 CORS 头、禁用缓存；但不保证一定成功。
- 遇到「点下一步一直转圈 / 网络错误」「页面能看能输入、按钮点不动」或「网页脚本未能运行」：**先把 Android System WebView 更新到最新版**（应用商店或系统设置里的 WebView 实现），内核升到 Chrome 85+ 后 App 自动关闭降级、原生加载。
- 更新后重启 App 再试；仍不行时长按「重新发起登录」复制诊断信息（含 `webview_core`、`js_patch` 与报错位置）反馈。

## 网络

- 需要能访问 `api.trae.cn` 与 `www.trae.cn`；企业网络、代理、VPN、私人 DNS 可能拦截。
- App 不绕过 DNS 劫持 / 上游故障；某个网络长期解析失败时，换网络即可。
- 深度休眠（Doze）会限制后台网络；把 App 加入电池优化白名单可提高定时签到成功率。

## 相关文档

- [排障手册](TROUBLESHOOTING.md)
- [迁移与备份](MIGRATION.md)
- [APK 归档与校验](APK-ARCHIVE.md)
