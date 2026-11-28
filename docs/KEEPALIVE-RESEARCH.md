# 原版保活机制研究 & 向本项目移植的报告

> 研究日期：2026-11-28
> 原版：[`Luckyboy-daidai/wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)，HEAD `463416ca`，v1.5.1（versionCode 39，minSdk 26，依赖 WorkManager 2.9.0）
> 本项目：[`Liqevu324/trae-checkin-android`](https://github.com/Liqevu324/trae-checkin-android)，基线 v2.4.5（versionCode 13），本地改造版 v2.4.6（versionCode 14）

## 一、原版是怎么做「保活」的

原版并没有使用常驻前台服务、悬浮窗或无法关闭的通知。它的可靠性来自五处设计：

### 1. WorkManager 唯一任务 + 三种不同的排程策略

`app/src/main/java/com/wbswitch/mobile/AutoScheduler.java`：

| 入口 | 策略 | 含义 |
|---|---|---|
| `scheduleNext()`（开 App / 开机） | `ExistingWorkPolicy.KEEP` | 已有任务在队就绝不替换。**尤其不能把已经到点、即将执行的任务改成明天**，否则当天漏签 |
| `rescheduleNow()`（用户改设置） | `REPLACE` | 新时间立即生效 |
| `scheduleAfterCurrent()`（Worker 自己排下一天） | `APPEND` | 把下一天的任务挂在当前任务之后。**若用 KEEP，同名任务处于 RUNNING 时新请求会被整个丢弃**，自动签到跑一次就断链 |

这是原版最关键的一条经验：**同一个唯一任务名，在不同语义下必须用不同的替换策略**。它对应到 AlarmManager 就是「被动校准要幂等、执行完重排要强制、改设置要覆盖」——本项目 2.4.5 已经用 `hasPendingAlarm()` + `rescheduleForce()` 实现了等价语义。

### 2. 任务链不允许被异常打断

`CheckinWorker.doWork()` 中，签到逻辑整体 try/catch，异常不外抛，`finally` 里必定调用 `AutoScheduler.scheduleAfterCurrent(ctx)`，最后固定 `return Result.success()`。注释写得很直白：WorkManager 的 APPEND 链上，父任务失败会把挂着的下一天任务一起取消，自动签到从此断链。

本项目对应实现在 `CheckinReceiver` 的 `finally` 中调用 `rescheduleForce()`，即使签到过程抛异常也会重排下一天——这一点在 2.4.3 之后已经具备。

### 3. 网络约束前置

`AutoScheduler.schedule()` 给任务加了 `Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)`：WorkManager 会等网络恢复后再运行，而不是到点发现断网就判失败。

本项目此前用 `NetHelper` 每 2 秒轮询最多 15 秒来近似，属于「时间等价」但不够灵敏。**本版改为 `ConnectivityManager.NetworkCallback`，网络恢复的瞬间即唤醒等待线程**，保留了 15 秒上限与轮询兜底，不引入 androidx。

### 4. token 保活从定时任务改为「每天首次打开触发」

原版提交 `b235a39e`（v1.4.9）明确写了：**token 保活改为每日首次打开触发，停用全部定时排程**。原因是国产 ROM 的后台定时普遍不可靠，定时换凭证经常不执行，反而导致签到时 token 过期。

相关落地：
- `MainActivity.onResume()` → `maybeFirstOpenKeepAlive()`，在首开签到**之前**提交（单线程池保证顺序），静默执行、不弹 Toast；
- `TokenKeepAlive.runOnce()` 遍历全部账号，跳过没有 refreshToken 的账号，每个账号独立 try/catch；
- `TokenKeepAliveScheduler` / `TokenKeepAliveWorker` 只保留下来清理历史遗留的定时排程（`cancelUniqueWork`），BootReceiver 与 MainActivity 启动时各调一次；
- 03:30 的定时保活不再存在。

本项目的 `MaintenanceReceiver` 仍然是 03:30 定时换凭证。**本版移植原版策略**：在 `MainActivity.onResume()` 增加首开静默保活，使用专用单线程保证「先换凭证、再首开签到」；03:30 闹钟保留作为兜底（不删既有能力）。

### 5. 白名单引导时机

`SettingsActivity` 在用户打开「每日自动签到」开关的那一刻调用 `requestIgnoreBatteryOptimizationsIfNeeded()`；如果已经在白名单里或 ROM 没有该入口就直接返回，不弹任何东西。README 则明确告诉用户国产 ROM 要开「自启动 / 无限制」。

本项目 2.4.5 已经在同一个时机调用 `ensureBatteryWhitelist()` + `ensureExactAlarm()`，等价能力已具备，**无需移植**。

### 6. 开机兜底重排

`BootReceiver` 在 `BOOT_COMPLETED` 时 `AutoScheduler.scheduleNext()`，并顺手取消历史遗留的 token 保活任务。本项目 `BootReceiver` 已有开机 + 应用更新重排，本版再补上**时间/时区被手动修改**后的重排。

---

## 二、逐项对照

| 原版能力 | 本项目 2.4.5 状态 | 本版处理 |
|---|---|---|
| 唯一 WorkManager 任务的 KEEP / REPLACE / APPEND 语义 | AlarmManager 幂等短路 + 强制重排，语义已等价 | 增加「预计触发时刻」自检，ROM 吞闹钟后开 App 自动重排 |
| Worker 异常也继续排下一天 | `CheckinReceiver.finally` 已实现 | 保持 |
| NetworkType.CONNECTED 约束 | 2 秒轮询等网络，最多 15 秒 | 换成 NetworkCallback 即时等待 + 轮询兜底 |
| 首开 token 保活（原版 v1.4.9 起） | 仅 03:30 定时 | 新增首开静默保活，专用单线程，先于首开签到 |
| 03:30 定时 token 保活 | 有 | 保留为兜底（原版已删除，本项目选择双保险） |
| 开启自动签到时申请电池白名单 | 已有 | 保持 |
| 开机重排 | 已有 | 增加时间/时区变更重排 |
| —（原版没有） | — | 新增**看门狗闹钟**：主闹钟之后 15 分钟，仅当主闹钟今天没跑时补跑 |

---

## 三、本版新增的「其他方法」（原版没有）

### 看门狗闹钟（低打扰的第二道保险）

- 独立请求码 `1004`、独立 action `com.traecheckin.mobile.action.WATCHDOG`；
- 触发时刻 = 主闹钟计划时刻（含 jitter）+ 15 分钟，一定排在主闹钟后面；
- 若 `Prefs.lastScheduledRunDate == 今天`（主闹钟已启动过一轮），看门狗**直接退出，不签到、不发通知**，只排下一次；
- 若主闹钟被 ROM 丢弃，看门狗补跑一轮并复用现有的全局轮锁与补签逻辑；
- 不会产生常驻通知、悬浮窗或前台服务，系统里只是多一个闹钟。

### 闹钟完整性自检

每次开 App 校准闹钟时，比较「上次记录的预计触发时刻」与当前时间：若预计时刻已过去 5 分钟以上、而当天没有任何执行标记，就判定 ROM 吞掉了闹钟，立即强制重排主闹钟和看门狗。

### 时间/时区变更重排

用户手动改系统时间或时区会让原闹钟错位，`BootReceiver` 现在也接收 `TIME_SET` / `TIMEZONE_CHANGED` 并重新校准。

---

## 四、明确没有移植的东西及原因

| 方案 | 为什么不用 |
|---|---|
| WorkManager / androidx | 本项目硬约束是「零第三方依赖」，且 minSdk 24 与现有构建链（aapt2 + javac --release 8 + d8）不含 Gradle |
| 常驻前台服务 + 常驻通知 | 用户明确要求不要「永远消不掉的通知」；且启动前台服务需要常驻通知，付出的打扰大于收益 |
| 悬浮窗 / 自绘浮层 | 同样属于持续打扰，且需要 SYSTEM_ALERT_WINDOW 权限，容易被用户拒绝 |
| `setAlarmClock()` | 会常驻显示系统闹钟图标，属于持续可见的状态栏提示；本版仍用 `setExactAndAllowWhileIdle` |
| 进程互相拉起 / 双进程守护 | 现代 Android 已基本失效，且显著增加耗电与被系统清理的概率 |

---

## 五、仍然存在的客观限制

1. **用户级 force-stop 无法自救**：Android 在强制停止后不再投递任何闹钟、广播，任何纯 SDK 方案都无解，只能等用户重新打开 App。
2. **Doze 深度休眠期间网络受限**：看门狗能唤醒进程，但唤醒那一刻是否已有网络取决于系统；本版用 NetworkCallback 在 15 秒内等待，超时交给 15/30/60 分钟补签。
3. **国产 ROM 的自启动策略**：仍需用户手动允许「自启动 / 后台运行」，本项目只在开关打开时弹一次系统白名单申请，不反复打扰。
4. **无法真机验证的部分**：本次改造完成了编译、签名与静态路径检查，但没有真机做「ROM 吞闹钟」的端到端复现；看门狗属于保险机制，不以牺牲日常体验为代价。

## 六、验证建议

1. 覆盖安装 2.4.6，确认账号、日志、设置、手动设备号保留；
2. 开启自动签到，把时间设在当前时间之后 3~5 分钟，观察主闹钟是否触发；
3. 在开发者选项中「暂停应用」或直接 force-stop，等过设定时间后重新打开 App，确认自检能重排闹钟；
4. 观察看门狗：主闹钟正常执行时，不应收到第二条签到通知。
