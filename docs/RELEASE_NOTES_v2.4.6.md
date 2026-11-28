# Trae 签到助手 v2.4.6 Release Notes

## 更新内容

本版不碰签到协议与界面，只提升「闹钟到点真的能跑」的概率，并且不增加常驻通知。

**移植自原版**
- 对照原版 [`wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android) v1.5.1 的可靠性设计做了逐项研究，
  完整报告见 `docs/KEEPALIVE-RESEARCH.md`
- 原版 v1.4.9 起把 token 保活从后台定时改为「每天首次打开触发」——国产 ROM 的定时任务不可靠。
  本版移植这一策略：`MainActivity.onResume()` 静默换一次凭证，专用单线程保证**先换凭证再首开签到**；
  不弹 Toast、不弹系统框。03:30 的 `MaintenanceReceiver` 保留为兜底
- 原版用 WorkManager 的 `NetworkType.CONNECTED` 约束等网络；本项目坚持零第三方依赖，
  改用 `ConnectivityManager.NetworkCallback` 在网络恢复的瞬间继续等待中的签到，
  15 秒上限与老设备轮询兜底均保留

**本版另加**
- 看门狗闹钟：主闹钟（含随机延迟）之后 15 分钟触发，独立请求码 1004。
  主闹钟当天已经启动过一轮时直接退出，**不重复签到、不发第二条通知**；
  只有主闹钟被 ROM 丢弃时才补跑
- 闹钟完整性自检：每次开 App 比较上次记录的预计触发时刻；已过去 5 分钟以上且当天没有执行标记，
  判定闹钟被吞并强制重排
- `BootReceiver` 增加 `TIME_SET` / `TIMEZONE_CHANGED`，用户改系统时间后自动校准闹钟

**未变更**
- 登录、设备号绑定、签到请求体、积分明细、设置、界面与 2.4.5 完全一致
- 签名未轮换，可直接覆盖安装

## 已知限制

- force-stop（强制停止）后 Android 不再投递任何闹钟 / 广播，任何纯 SDK 方案都无解，需重新打开 App
- Doze 深度休眠时网络仍可能不可用；看门狗能唤醒进程，但联网要等系统放行，超时后沿用 15/30/60 分钟补签
- 国产 ROM 的「自启动 / 后台运行」仍需用户授权；App 只在打开自动签到开关时弹一次白名单申请

## 安装

- 下载 `TraeCheckin-2.4.6.apk`，要求 Android 7.0+（minSdk 24）。
- 可直接覆盖 2.4.5 / 2.4.4 / 2.4.3 / 2.4.2 / 2.2.0：签名证书不变，账号、签到记录、
  手动设置的设备号与设置全部保留。

## 校验

```
APK SHA256:        e2c42c1197a760ca47a980881fabf45810add4c49cc53216644e59673bb1be64
签名证书 SHA-256:  6f53acbfb3dc6723db5239232a1b039d003e30387727844956c6061882b824b3
versionName:       2.4.6
versionCode:       14
包名:              com.traecheckin.mobile
```
```bash
sha256sum TraeCheckin-2.4.6.apk
apksigner verify --print-certs TraeCheckin-2.4.6.apk
```

## 声明

本项目为独立开发的第三方辅助工具，与字节跳动 / Trae 官方无任何关联、未获授权；
仅供学习研究，使用风险自负。本项目有许多代码直接参考原版
[`wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)；
几乎所有代码由 hy4 与 DeepSeek V4.1 Flash 编写。MIT © 2026 辉夜彩叶一休尼、我是八千代的狗。
