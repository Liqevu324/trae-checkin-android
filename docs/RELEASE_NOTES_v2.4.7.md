# Trae 签到助手 v2.4.7 Release Notes

## 更新内容

本版只修一处问题：**部分老机型（系统 WebView 为 Chrome 83 或更早）点「添加账号」时登录页一直黑屏转圈、按钮全部失效**。签到、设备号、积分、界面等其他功能与 2.4.6 完全一致。

**问题根因**
- 官方授权页是 React 应用，登录按钮依赖 JS 水合（hydrate）后才挂事件；旧内核（Chrome < 84）不支持类私有方法 `#x(){}`（报 `Unexpected token '('`）与 `??=`，页面脚本会整体 SyntaxError，卡在官方加载动画上。
- App 本来就有 JS 语法降级器，但它按**固定文件名** `/static/js/8049.` 匹配。官方前端重新打包后，含新语法的 chunk 改名为 `95025.*.js`、`19856.*.js`，降级器一个都没命中，于是旧内核上登录页彻底不可用。

**修复**
- 降级拦截从「固定文件名」改为「官方 CDN（`lf-cdn.trae.com.cn`）路径下所有 `/static/js/*.js` chunk」——官方以后再改 chunk 编号也不会漏。
- `downgradeJs` 沿用既有规则（私有成员 `#name` → `_$name`、`??=` 展开），已对官方当前 27 个 chunk 全量验证：两个含私有方法的 chunk（`95025` 35 处、`19856` 17 处）降级后残留均为 0。
- 第三方脚本（验证码 / secsdk 等）不拦截，避免增加下载失败面；下载失败一律回退到 WebView 原生加载，不会让页面更糟。
- 诊断信息里 `js_patch_urls` 上限从 2 提到 4，便于确认实际命中了哪些 chunk。

**未变更**
- 登录流程、设备号绑定、签到请求体、积分明细、保活、看门狗、设置与界面与 2.4.6 完全一致。
- 签名未轮换，可直接覆盖安装。

## 如果你仍然打不开登录页

1. 换一次网络（关 WiFi 用移动数据，或反过来）后点「重新发起登录」。
2. 到应用商店更新「Android System WebView」后重试（治本）。
3. 长按「重新发起登录」复制诊断信息反馈——若 `js_patch_urls` 为空且 `js_errors` 仍是私有方法报错，说明官方又换了 CDN 路径，需要再更新匹配规则。

## 安装

- 下载 `TraeCheckin-2.4.7.apk`，要求 Android 7.0+（minSdk 24）。
- 可直接覆盖 2.4.6 / 2.4.5 / 2.4.4 / 2.4.3 / 2.4.2 / 2.2.0：签名证书不变，账号、签到记录、
  手动设置的设备号与设置全部保留。

## 校验

```
APK SHA256:        94a38d115d57e86b2b0301601c79d37c01c323dc8dff088c9a29f43058a0d0eb
签名证书 SHA-256:  6f53acbfb3dc6723db5239232a1b039d003e30387727844956c6061882b824b3
versionName:       2.4.7
versionCode:       15
包名:              com.traecheckin.mobile
```
```bash
sha256sum TraeCheckin-2.4.7.apk
apksigner verify --print-certs TraeCheckin-2.4.7.apk
```

## 声明

本项目为独立开发的第三方辅助工具，与字节跳动 / Trae 官方无任何关联、未获授权；
仅供学习研究，使用风险自负。本项目有许多代码直接参考原版
[`wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)；
几乎所有代码由 hy4 与 DeepSeek V4.1 Flash 编写。MIT © 2026 辉夜彩叶一休尼、我是八千代的狗。
