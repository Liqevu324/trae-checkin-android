# Trae 签到助手（TraeCheckin）

> 手机上完成 Trae 每日签到积分的领取（额度以官方为准）：登录、一键签到、积分明细、签到日志、定时自动签到。
> 原生 Android 实现，零第三方依赖，凭据只保存在本机。

![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)
![minSdk 24](https://img.shields.io/badge/minSdk-24-green.svg)
![Java 8](https://img.shields.io/badge/Java-8-orange.svg)
![零第三方依赖](https://img.shields.io/badge/dependencies-none-brightgreen.svg)
![version 2.5.0](https://img.shields.io/badge/version-2.5.0-lightgrey.svg)
![Build](https://github.com/Liqevu324/trae-checkin-android/actions/workflows/build.yml/badge.svg)

> **重要声明（请务必先读）**
>
> 1. 本项目为**独立开发的第三方辅助工具**，与字节跳动 / Trae 官方**无任何关联、未获授权**，
>    仅供学习研究使用；因使用本软件产生的一切后果由使用者自行承担。
> 2. **本项目有大量代码直接参考了原版开源项目
>    [`Luckyboy-daidai/wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)**
>    ——包括设置页分组结构、界面配色、`Prefs` 静态方法 + `SharedPreferences` 的持久化写法、
>    开关状态回读逻辑，以及应用内文档与免责声明的框架。原项目版权行与 MIT 许可证全文已按
>    许可要求保留在 [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)。
> 3. **本项目几乎所有代码全部由 AI 编写：hy4 与 DeepSeek V4.1 Flash**（全部 Java 源码、
>    XML 布局与资源、构建脚本、文档文案）。人工负责需求、真机验证与发布；关键路径已经真机验证。
>    详见 [`AI-USAGE.md`](AI-USAGE.md)。

> **项目状态**：本项目最初仅为个人自用，后来整理开源；受官方接口与维护精力所限，后续大概率不会有功能性更新，现有版本按「现状」提供，不承诺固定响应时限或持续可用。

<p align="center">
  <img src="screenshots/main.jpg" width="200" alt="今日签到" />
  <img src="screenshots/credits.jpg" width="200" alt="积分明细" />
  <img src="screenshots/logs.jpg" width="200" alt="签到日志" />
  <img src="screenshots/settings.jpg" width="200" alt="设置" />
</p>

<p align="center"><sub>真机截图（1080×2340，Android 真机截取；账号昵称与积分为演示数据）</sub></p>

<p align="center"><a href="README.md">简体中文</a> · <a href="README.en.md">English</a></p>

<details>
<summary>目录</summary>

- [下载安装](#下载安装)
- [功能](#功能)
- [权限说明](#权限说明)
- [使用](#使用)
- [添加账号流程](#添加账号流程)
- [自动设备号](#自动设备号)
- [自动签到失败与补签](#自动签到失败与补签)
- [工作原理](#工作原理)
- [从源码构建](#从源码构建)
- [项目结构](#项目结构)
- [已知限制](#已知限制)
- [版本线](#版本线)
- [FAQ](#faq)
- [用户文档](#用户文档)
- [相关项目](#相关项目)
- [免责声明](#免责声明)
- [分发说明](#分发说明)
- [关于代码来源与 AI 编写](#about-ai)
- [致谢](#致谢)
- [License](#license)
- [English README](README.en.md)

</details>

## 下载安装

**最新版本 v2.5.0，安装即用。**

> 旧内核（Chrome 83/84）用户：登录页是给新内核写的现代前端，**建议先把「Android System WebView」更新到最新版**。内核升到 Chrome 85+ 后本 App 会自动关闭全部降级逻辑、原生加载官方页面，登录最稳定。

- [**下载 TraeCheckin-2.5.0.apk**](https://github.com/Liqevu324/trae-checkin-android/releases/latest)
- 要求 Android 7.0+（minSdk 24）。
- 可直接覆盖安装 v2.4.6 / 2.4.5 / 2.4.4 / 2.4.3 / 2.4.2 / 2.4.1 / 2.4.0 / 2.3.0 / 2.2.0：签名证书一致，账号、签到记录、
  手动设置的设备号与设置全部保留。
- 从源码自行构建的 APK 签名不同，需先卸载旧版（会清空本地数据）。
- 安装包 SHA256：`8753e66ea514ea01c5603fc3e3f740fa27aa56badffbd1bb103e051359e00059`
- 签名证书 SHA256：`6f53acbfb3dc6723db5239232a1b039d003e30387727844956c6061882b824b3`
- 历史版本 2.2.0–2.4.6 已同步发布在 [Releases](https://github.com/Liqevu324/trae-checkin-android/releases)；
  版本顺序、SHA256 与安装建议见 [`docs/APK-ARCHIVE.md`](docs/APK-ARCHIVE.md)。

```bash
sha256sum TraeCheckin-2.5.0.apk
apksigner verify --print-certs TraeCheckin-2.5.0.apk
```

更详细的校验值与签名信息见 [`docs/SHA256SUMS.txt`](docs/SHA256SUMS.txt) 与
[`docs/SIGNING-CERT.txt`](docs/SIGNING-CERT.txt)。

## 功能

- **添加账号**：内置 Trae 官方 SOLO OAuth 授权页，登录成功后自动回跳并读取凭证，无需电脑、无需手动复制 token
- **一键签到**：并发为全部账号领取当日积分，逐个账号实时刷新状态与进度环
- **多账号**：账号列表支持点击菜单（立即签到 / 查看积分 / 删除），长按快速删除
- **积分明细**：汇总所有账号的剩余积分，逐账号展示，支持手动刷新
- **签到日志**：按天分组展示签到记录，可一键清空；失败尝试也会记录并展示服务端原因；长按单条日志可复制完整报错与错误码（不含登录凭据）
- **每日定时签到**：系统闹钟（AlarmManager）到点自动签到，结果以通知汇报，重启后自动恢复
- **断网自动补签**：签到前预检网络，网络类失败（DNS / 连接 / 超时）按 15 / 30 / 60 分钟自动补签，最多 3 次；
  业务错误码不重试，已签到的账号不会重复领取
- **限流与并发保护**：定时 / 首开 / 手动 / 补签串行执行，单账号互斥；HTTP 408 / 429 / 5xx 做一次 20 秒退避，
  仍失败归为可重试并自动补签，避免 429 / 3004
- **首次打开自动签到**：作为定时任务被系统杀掉时的兜底
- **每日凭证保活**：每天 03:30 自动换新一次登录凭证；v2.4.6 起每天首次打开 App 也会静默换一次（移植自原版），
  两条通道都不弹通知
- **看门狗补跑**：主闹钟之后 15 分钟设一道独立闹钟，主闹钟被 ROM 丢弃时才补跑；正常时不重复签到、不产生第二条通知
- **签到配置**：自定义签到时间、随机延迟（避免固定时间集中请求）、按账号排除自动签到
- **账号导入 / 导出**：JSON 文本迁移账号，导入只追加不覆盖；导出前会给出凭据安全提示
- **内置文档**：使用说明书、隐私协议、用户协议与免责声明、开源许可与致谢，设置页可直接查看
- **关于信息**：开发者、版本号、MIT 许可证与页脚免责声明
- **界面动效**：页面切换淡入位移、底部 Tab 淡紫选中胶囊、卡片浮入动画
- **原生界面**：纯系统控件 + XML 布局，无 androidx / Material / 任何第三方库

最低支持 Android 7.0（minSdk 24，targetSdk 34）。

## 权限说明

| 权限 | 用途 | 拒绝后果 |
|---|---|---|
| `INTERNET` | 访问 `api.trae.cn` 与 `www.trae.cn` | 无法登录与签到 |
| `ACCESS_NETWORK_STATE` | 签到前判断网络是否可用（只读状态，不采集信息） | 无法预检，只能等请求超时 |
| `POST_NOTIFICATIONS`（Android 13+） | 推送签到结果通知 | 签到照常执行，只是没有通知 |
| `RECEIVE_BOOT_COMPLETED` | 开机后重新注册定时闹钟 | 重启后需手动打开一次 App |
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | 到点精确触发签到 | 退化为系统批量唤醒，可能延迟 |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | 引导加入电池优化白名单 | OPPO / 小米 / 华为可能杀掉定时任务 |
| `WAKE_LOCK` | 签到过程中保持唤醒 | 息屏时可能签到到一半被挂起 |

国产 ROM（OPPO / vivo / 小米 / 华为）还需在系统设置里允许「自启动」，App 的设置页提供了跳转入口。

## 使用

1. **首次添加账号**：点右上角「+」，按 [添加账号流程](#添加账号流程) 操作。
2. 之后可随时点「一键签到」；「设置」按分组提供自动任务、签到配置、后台权限、数据、帮助与协议
   - 自动任务：每日自动签到 / 凭证保活 / 首次打开自动签到 / 通知提醒
   - 签到配置：管理签到时间（默认 09:00）、随机延迟、勾选不参与自动签到的账号
   - 数据：导入 / 导出账号（JSON）、清除日志
   - 帮助与协议：四份内置文档，以及开发者、版本与免责声明
3. token 过期时 App 会自动用保存的 `refreshToken` 续期；若提示「需重新登录」，点开账号菜单选「重新登录」再授权一次即可
4. **从 2.2.0 及更早版本升级的用户：请把每个账号都重新登录一次。** 旧版本授权链接的
   `machine_id` / 请求头指纹与官方契约不一致，会让上游设备校验持续返回 `9074`。
   2.4.4 起重新登录会自动沿用旧设备号，不会再换号。
5. **若重新登录后仍报 `9074`**：点账号卡片 →「设置设备号」，手动指定一个 12~20 位纯数字的
   设备标识。**只需设置一次**，之后每天签到全程在手机完成，不需要电脑、也不需要服务器。
   请确认你的使用方式符合 Trae 官方服务条款；多个账号请分别使用各自的号码。
   更多排障见 [排障手册](docs/TROUBLESHOOTING.md#9074)。

## 添加账号流程

1. 打开 App，在「今日签到」页点右上角「+」（见下方步骤 1 截图）。
2. 在官方授权页按正常流程用手机号 + 验证码登录。登录检测器响应可能稍慢，请耐心等待；如果长时间没有反应，换一个更稳定的网络（例如移动数据）再试。
3. 登录完成后，页面会弹出「登录以使用 TraeWork」，点击绿色的 **「登录并打开 TraeWork」**（见下方步骤 3 截图）。
4. 上游自动回跳，App 读取凭证并把账号加入列表；首次添加会自动完成当天签到。

> 不要点「使用其他账号登录」或「取消」；如果误点，重新发起登录即可。

| 步骤 1：点右上角「+」 | 步骤 3：点「登录并打开 TraeWork」 |
|---|---|
| <img src="screenshots/add-account-entry.jpg" width="240" alt="今日签到页右上角加号" /> | <img src="screenshots/add-account-traework.jpg" width="240" alt="登录并打开 TraeWork" /> |
| <sub>从「今日签到」页右上角开始添加。</sub> | <sub>登录完成后点绿色按钮，不要点「取消」。</sub> |

### 自动设备号

自动设备号是默认路径，日常使用**不需要电脑**：

1. 首次登录新账号时生成唯一 12~20 位纯数字设备号，随授权链接注册给上游；
2. 第一次成功领取积分后标记为已验证，之后锁定这个号；
3. 重新登录会原样沿用旧号，不会重新随机；
4. 已验证号 / 手动号遇到 `9074` 不自动换号，避免把能用的绑定换掉；
5. 未验证的新号遇到 `9074`，24 小时内最多自动换一次，仍失败才提示手动设置。

手动设置设备号只是上游拒绝自动号时的兜底，不是日常必需。只有历史账号重新登录换号、或上游拒绝某个自动号时才会用到。

## 自动签到失败与补签

自动签到失败分两层处理：

1. **原地重试**（2.4.5 起）：网络错误、HTTP `408 / 429 / 5xx` 最多 2 次尝试，间隔 20 秒 + 抖动。
2. **补签阶梯**：仍失败时按 **15 分钟 → 30 分钟 → 60 分钟** 补签，最多 3 次，覆盖约 1 小时 45 分钟。

补签是独立闹钟（请求码 `1003`），不会覆盖第二天的正常签到；触发时先查 `status`，已签到不会重复领取。成功一次就取消后续补签；3 次仍失败则停止并通知「已达补签上限」。

`9074`、`9095`、`9004`、`1001` 等业务错误不走补签：分别需要设置设备号、等明日、重新登录、重新登录。

## 工作原理

> 完整的模块图、数据流、网络特征、错误码、已知限制与合规风险见
> [`ARCHITECTURE.md`](ARCHITECTURE.md)；本节为摘要。

### 登录：官方 SOLO OAuth（全程手机端，无需电脑）

网页版 `/login` + cookie 换短期 JWT 的旧链路会被签到接口判成「设备校验未通过」，稳定返回
`9074 当前参与用户太多，请稍后再试`（该提示与人数无关，实际是设备校验未通过）。官方桌面客户端走的是另一套
SOLO 谱系，本项目在手机 WebView 内复刻了它：

1. `LoginActivity` 生成 **12~20 位纯数字 `device_id`**（避开已有账号，一个设备号一天只能签一个账号），
   `machine_id` 为**独立的 32 位 hex**，`login_trace_id` 为 16 位 hex（仅用于回调比对），然后打开官方授权页
   `https://www.trae.cn/authorization`，把这些设备参数一并注册给上游。
   重新登录时若账号已有手动设置的设备号，会**原样沿用**，不会被随机生成的设备号覆盖。
2. 用户完成手机号 + 验证码登录后，上游回跳 `http://127.0.0.1:18080/authorize?...`。
   App 在 `shouldOverrideUrlLoading` / `onPageStarted` / `onReceivedError` 三处截住该 URL，
   **不会真的访问本地端口**，也就不需要电脑或任何本地服务。明文 loopback 由
   `res/xml/network_security_config.xml` 单独放行，其余域名仍强制 HTTPS。
3. 回调里的 `refreshToken` / `userJwt` / `userInfo` 解析后，调
   `POST https://api.trae.com.cn/cloudide/api/v3/trae/oauth/ExchangeToken` 换长期访问凭证，
   用**同一个设备号**调 `status` 校验，再把 `token / refreshToken / expiresAt / deviceId / machineId / uid`
   整份写入应用私有 `SharedPreferences`（`AccountStore`）。
4. 授权页入口 `www.trae.cn/authorization` 会跳转到 `accounts.doubao.com/authorize`，页面是 React + Modern.js 的 SSR 输出，
   按钮交互依赖 bundle hydrate。项目**不修改页面 DOM、不写入用户数据**，唯一的 `HYDRATE_JS` 是只读探针。
   内核 < Chrome 85 时，`downgradeJs()` 在 `shouldInterceptRequest` 里对官方 CDN 下所有 `/static/js/*.js`
   做只读语法兼容改写（私有字段词法降级、`??=` 展开、补 CORS 头）；内核 ≥ 85 时完全不介入，原生加载。

### 签到：对齐客户端请求契约

- `POST https://api.trae.cn/trae/api/v2/ug/checkin_credits/status` 查状态
- `POST https://api.trae.cn/trae/api/v2/ug/checkin_credits/claim` 领取积分
- `POST https://api.trae.cn/trae/api/v2/pay/ide_user_ent_usage` 查余额
- 请求体统一 `{"req_source":2}`（旧网页谱系的 `req_source=1` 会触发 9074）
- 请求头严格对齐官方 `ug_request` 最小集合：`Authorization: Cloud-IDE-JWT <token>`、
  `X-Device-Id`、`X-User-Region: CN`、`Content-Type`、`Accept`、`User-Agent: Trae/0.1.43`。
  **不额外发送** `x-device-brand` 等设备指纹头：授权链接声明的是 `PC/1.0`，
  再补一套 `Windows/10.0.22631` 会自相矛盾，被上游判为伪造指纹。
- 积分口径为服务端账本 `usage_summary.total_amount - consumed_amount`，即 Trae 客户端显示的可用余额

**错误码处理**：

| code | 含义 | 处理 |
|---|---|---|
| `0` | 领取请求被接受 | **回查 `status.checked_in`**，确认为 true 才记成功，避免 HTTP 200 假成功 |
| `1001` / HTTP 401 | 登录过期 | 用 `refreshToken` 换 token 后重试一次；旧账号回落到 cookie |
| `9004` | 设备未注册 | 提示重新登录完成设备绑定 |
| `9074` | 设备校验未通过 | 手动设备号**原样保留、不轮换**；自动号 24 小时内最多换一次重试；仍失败引导「设置设备号」 |
| `9095` | 当前设备今日已签到 | 终局失败，不重试（多账号必须分配不同设备号） |

> **9074 与登录无关**：用无效 token 实测上游 `claim` 一律返回 `1001`，不返回 `9074`；
> 而 `status` / `ide_user_ent_usage` 在 9074 时仍能正常读到余额。也就是说凭证是有效的，
> 9074 是上游对 `X-Device-Id` 的**独立设备校验**，反复重新登录并不能解决。

定时签到由 `AlarmManager` 触发 `CheckinReceiver`，执行完立即重排下一天。

凭据与记录不上传任何第三方服务器；`android:allowBackup="false"`，不参与系统云备份。

## 从源码构建

依赖：JDK 17+、Android SDK（`build-tools;34.0.0` 与 `platforms;android-34`）。

```bash
ANDROID_SDK=/opt/android-sdk bash build.sh
```

无 Gradle 的轻量构建链：`aapt2 compile/link → javac --release 8 → d8 → zip 塞入 classes.dex → zipalign → apksigner`。
签名凭据通过 `SIGNING_KEYSTORE` / `SIGNING_STORE_PASS` / `SIGNING_KEY_PASS` 环境变量提供，
脚本内不含明文口令；未配置时只生成一次性调试密钥，产物不可用于发布或覆盖安装。
**后续升级务必复用同一把私钥**，否则无法覆盖安装。

## 项目结构

```
trae-checkin-android/
├── AndroidManifest.xml
├── build.sh                       # 一键构建脚本
├── TraeCheckin.apk                # 本地构建产物，不入库；从 Releases 下载
├── .github/                       # Issue / PR 模板、CI（build.yml）、CODEOWNERS
├── docs/                          # Release Notes、排障/迁移/兼容性、APK 校验值、签名证书
├── screenshots/                   # 真机截图（含添加账号流程）
├── CODE_OF_CONDUCT.md
├── LICENSE
├── README.md
├── README.en.md
├── res/
│   ├── layout/                    # 原生 XML 布局（主界面 / 登录 / 积分 / 日志 / 设置 / 文档 + 列表项）
│   ├── drawable/                  # 纯 shape / vector 资源
│   ├── mipmap-*/                  # 启动图标
│   ├── values/                    # colors / dimens / strings / themes（含设置页分组样式）
│   ├── anim/                      # 页面转场动画（淡入 + 轻微位移）
│   ├── raw/                       # 4 份中文文档（说明书 / 隐私 / 用户协议 / 开源许可）
│   └── xml/                       # network_security_config（只放行 loopback 回调）
└── src/com/traecheckin/mobile/
    ├── MainActivity.java          # 账号列表 + Hero 卡 + 一键签到
    ├── LoginActivity.java         # SOLO OAuth 授权 + 回调截获 + 凭证落库 + JS 语法降级
    ├── CreditsActivity.java       # 积分明细
    ├── LogsActivity.java          # 签到日志（长按复制完整报错）
    ├── SettingsActivity.java      # 分组式设置 + 文档入口 + 导入导出 + 关于
    ├── DocsActivity.java          # 通用文档页（Spannable 渲染纯文本）
    ├── NavHelper.java             # 底部 Tab 统一高亮（淡紫胶囊）+ 切换动画
    ├── Anim.java                  # 轻量浮入动画工具
    ├── Notice.java                # 系统通知统一出口
    ├── AutoScheduler.java         # AlarmManager 定时调度（签到 + 凭证保活 + 补签）
    ├── CheckinReceiver.java       # 定时签到执行（goAsync + 补签）+ 通知
    ├── KeepAliveHelper.java       # 首开静默凭证保活（移植自原版）+ 闹钟完整性自检
    ├── MaintenanceReceiver.java   # 每日 03:30 凭证保活（兜底）
    ├── BootReceiver.java          # 开机 / 更新后恢复闹钟
    ├── CheckinEngine.java         # 签到执行引擎（换号重试 / 回查确认 / 网络补签）
    ├── CheckinResult.java         # 纯 Java 成功判据（便于真值表测试）
    ├── NetHelper.java             # 网络预检与网络错误判定
    ├── TraeApi.java               # SOLO 接口封装 + ExchangeToken
    ├── AccountStore.java          # 多账号 / 历史 / 设备号迁移 / 导入导出（SharedPreferences + JSON）
    ├── Prefs.java                 # 设置持久化（含新增开关与排除账号）
    └── App.java                   # 通知渠道
```

## 已知限制

- **定时任务可能被 ROM 中断**：`CheckinReceiver` 采用「BroadcastReceiver + goAsync() + 后台线程 + WakeLock」执行签到，
  未走 JobScheduler/WorkManager（无第三方依赖的约束下成本较高）。国产 ROM 需手动允许「自启动 / 后台运行 /
  关闭电池优化」，否则到点签到可能被系统杀掉；App 会把设置页的权限引导作为兜底。
- **底部 Tab 切换是 Activity 级跳转**：四个 Tab 各自是独立 Activity，切换用 `startActivity + finish()`
  （不堆栈）。v2.4.0 起由主题 `PageAnimation` 提供统一的淡入 + 轻微位移转场（240ms），
  配合页面内容浮入与 Tab 胶囊缩放动画；无需引入 Fragment 即可获得顺滑观感。
- **上游对设备号有独立校验（9074 的根因）**：`device_id` 是 12~20 位纯数字、每个账号互不相同，
  并随授权页注册给上游。但上游还会校验该号是否「客户端真实注册、已被账号绑定」，
  手机端自动生成的号**可能不被认可** —— 这是上游风控，不是登录或网络问题。
  此时点账号卡片 →「设置设备号」手动指定设备标识即可
  （一次性操作，见「使用」第 5 条）。手动号会被标记为「手动设置」；成功领取过的号会被标记为已验证；
  两类号在 9074 时都**不会自动轮换**。
  一个设备号一天只能签一个账号，第二个账号用同号会返回 `9095`（保存时会检测撞号）。
- **`9004`（设备未注册）/ `9074`（设备校验未通过）**：账号仍会保存并显示具体原因，
  日志长按可复制完整报错，含 `device_id` / `device_src` / `device_verified` / `req_source`，便于定位；
  日志**不含 token、refreshToken、cookie 或完整响应体**。
- **refreshToken 也可能失效**：用户在 Trae 侧退出登录、修改密码或长期不使用时，
  `ExchangeToken` 会被拒，此时账号标记「需重新登录」，重新授权一次即可。
- **导入 / 导出账号包含完整登录凭据**：导出的 JSON 等同于账号登录状态，
  App 在复制前会给出安全提示；请勿上传到公开仓库、网盘分享或聊天群。
  导入只追加账号、按 token / uid 去重，不会覆盖已有数据。
- **旧版 WebView 内核兼容性**：登录页是 React 应用，官方 JS 已用到 Chrome 85+ 的运行时 API
  （`structuredClone` / `Array.at` / `Promise.any` / `Object.hasOwn` 等），语法降级补不了。
  App 对 Chrome 83/84 保留了兜底降级（`#name` 词法扫描 + `??=` 展开 + CORS 头 + 禁用缓存，
  见「工作原理」第 1 条），但不保证一定成功；最彻底的办法是把「Android System WebView」
  更新到最新版，内核到 Chrome 85+ 后 App 会自动关闭全部降级、原生加载官方页面。
  仍失败时**长按「重新发起登录」按钮**复制诊断信息（含 `js_patch` 与报错位置）反馈。
- **第三方登录走 `window.open`**：抖音 / 苹果 / 企业账号登录会弹出授权页，App 用
  1×1 的隐藏 WebView 承接弹窗、并把首跳 URL 立刻转交主 WebView 展示；若某些机型上仍无法完成，
  建议使用手机号 + 验证码登录。

> 遇到 9074 / 9095 / 1001 / 断网 / 通知 / 定时不执行，先看 [排障手册](docs/TROUBLESHOOTING.md)；
> 不同 ROM 的后台设置见 [兼容性说明](docs/COMPATIBILITY.md)。

## 版本线

| 版本 | versionCode | 核心变化 |
|---|---:|---|
| 1.0.0 | 1 | 初版：双 WebView + JSBridge + HTML 界面，完成多账号登录、`AccountStore`、`TraeApi`、JWT 别名解析、定时签到、签到历史、通知与免责声明 |
| 2.0.0 | 2 | 推倒重做：移除 WebView / JSBridge / HTML，改为纯 Java + XML 原生四 Tab（签到 / 积分 / 日志 / 设置）；新增 `Prefs`、`AutoScheduler`、42 个 drawable、5 档原生图标；`BootReceiver` 支持应用更新后恢复排程；APK 约 137 KB |
| 2.1.0 | 3 | 修复登录：改用官方 `/login`，移除 JSBridge 改 Cookie 探针换 token，修复添加账号黑屏、Chrome/83 的 ES2022 语法兼容、第三方登录弹窗、OPPO 通知权限与开关回弹 |
| 2.1.1 | 4 | 修复「假成功」：新增 `CheckinResult`，只有 `checked_in=true` 才记成功；失败尝试也写入历史 |
| 2.1.2 | 5 | 长按日志可复制完整报错（`app_version / account / time / result / code / remaining`），不再被省略号截断 |
| 2.2.0 | 6 | 登录链路改为官方 SOLO OAuth（`/authorization` + `RefreshToken → ExchangeToken`）；`device_id` 改为 12~20 位纯数字、`req_source=2`、积分改读服务端账本、`code=0` 后回查 `checked_in`，补齐 `9074 / 9095 / 1001` 处理 |
| 2.3.0 | 7 | 让纯手机签到真正跑通：去掉与授权页矛盾的 `x-device-brand=Windows` 等请求头、`machine_id` 改为独立 32 位 hex、新增「设置设备号」、手动设备号不轮换、`9074` 自动换号限频、日志增加 `device_id / device_src / req_source` 诊断字段 |
| 2.4.0 | 8 | 界面与设置大升级：5 组分组式设置、每日 03:30 凭证保活、积分到期提醒、排除账号、账号 JSON 导入导出、4 份内置中文文档、关于区、全局转场动画、配色对齐参考项目 |
| 2.4.1 | 9 | 开发者改为双署名；移除积分到期提醒（积分 30 天才过期，提醒意义不大）；补齐开源声明材料 |
| 2.4.2 | 10 | 开源前合规与文档修订：移除文档中的 `storage.json` 提取教程、移除与 MIT 冲突的「禁止商用」、补齐参考项目许可证列、语气中性化、换真机截图、整理为完整开源仓库；零业务逻辑改动，签名未轮换 |
| 2.4.3 | 11 | 修「断网漏签」：`NetHelper` 网络预检、网络错误 3 次退避重试、失败后 15 / 30 / 60 分钟自动补签（最多 3 次）、多账号断网统一交给补签、`CheckinReceiver` 改 `goAsync()` + 20 分钟 WakeLock、修复 `thread interrupted`、日志区分网络 / 业务错误；新增 `ACCESS_NETWORK_STATE` |
| 2.4.4 | 12 | 修「重新登录后 9074」：重新登录原样沿用旧 `device_id` / `machine_id`（手动、自动都沿用），只有新账号才生成新号；新增 `device_id_verified`，成功领取后锁定设备号；已验证号 / 手动号遇 9074 不再自动换号；设备号变化强制清零；新增/导入避免非法号和撞号；日志新增 `device_verified` |
| 2.4.5 | 13 | 修「自动签到偶发 429/3004」：全局签到轮互斥 + 单账号 RUNNING，定时 / 首开 / 手动 / 补签不再并发重复 claim；HTTP 408/429/5xx 与网络错误改为 2 次尝试、20 秒退避；429/3004/拥塞文案归为可重试并自动补签；通知区分「网络或限流异常」 |
| 2.4.6 | 14 | 保活增强：移植原版「首开静默换凭证」；网络等待改 NetworkCallback；新增看门狗闹钟（主闹钟被吞才补跑，正常时不重复通知）+ 开 App 闹钟自检 + 时间/时区变更重排；零第三方依赖，无前台服务 / 常驻通知 |
| 2.4.7 | 15 | 修老机型登录页黑屏：JS 降级拦截从固定文件名改为官方 CDN 下所有 `/static/js/*.js`，应对官方 chunk 改名（95025 / 19856）；全量验证 27 个 chunk，私有方法语法残留归零；未改动签到与其他功能 |
| 2.5.0 | 18 | 修登录页降级两处缺陷：私有字段降级改词法扫描（不再误伤 XState 状态 ID，修「下一步没反应」）+ 拦截 chunk 补回 CORS 头（修 SSR 黑屏）+ 禁用缓存。旧内核建议更新系统 WebView |

> 1.0.0 / 2.0.0 据早期构建记录补充，未写入正式 `CHANGELOG.md`；2.1.0 起来自 `CHANGELOG.md`。
> 2.2.0 到 2.5.0 使用同一把签名私钥，可直接覆盖安装；1.0.0 / 2.0.0 / 2.1.x 的 APK 未保留。

主线：1.0 验证想法（WebView / HTML）→ 2.0 重写原生 → 2.1.x 修登录、假成功与日志 → 2.2.0 换官方 SOLO OAuth → 2.3.0 攻克 9074 → 2.4.0 做好界面与设置 → 2.4.1 / 2.4.2 精简与开源收尾 → 2.4.3 补网络容错与自动补签 → 2.4.4 修设备号绑定 → 2.4.5 修并发与 429 限流 → 2.4.6 增强保活（首开凭证保活 / 看门狗 / 闹钟自检）→ 2.4.7 修老机型登录页黑屏 → 2.5.0 修降级误伤与 CORS 回归。

### v2.4.3 更新详情

- **断网预检**：`NetHelper` 在签到前检查网络，断网最多等 15 秒；预检只决定「要不要等」，成败仍以服务器返回为准。
- **有限重试**：`status` / `claim` 遇 DNS、连接失败、超时最多 3 次（退避 3s / 8s）；9074 / 9095 / 1001 等业务错误不重试。
- **失败自动补签**：定时签到网络失败后，按 15 → 30 → 60 分钟补签，最多 3 次，覆盖约 1 小时 45 分；独立 action / 请求码 1003，不覆盖次日闹钟；补签前先查 `status`，已签到不重复领取。
- **多账号**：首个账号判定断网后，其余账号不再逐个空等，统一交给补签处理。
- **后台稳定**：`CheckinReceiver` 改 `goAsync()` + 20 分钟 `PARTIAL_WAKE_LOCK`；退出页面不再 `shutdownNow()` 中断联网线程。
- **错误归类**：网络错误日志带 `net` 标记；`claim` 成功但回查断网记「待回查」；通知区分「网络异常，签到待补」「第 n/3 次补签」「已达补签上限」。
- **权限**：新增 `ACCESS_NETWORK_STATE`，只读取网络状态，不采集信息。

### v2.4.4 更新详情

- **问题根因**：2.4.3 及更早版本重新登录时会重新生成自动设备号，把账号原来绑定的可用号换掉；新号不被上游认可，`claim` 返回 `9074`。没重新登录的旧账号不受影响。
- **重新登录沿用旧号**：重新登录时原样使用账号已有的 `device_id` 与 `machine_id`，不再重新随机；只有新账号才生成新号。
- **设备号锁定**：新增 `device_id_verified`；第一次成功领取后把当前号标记为已验证，之后遇到 `9074` 绝不自动换号，改为提示用户设置设备号。
- **首次安装**：第一次登录生成唯一 12~20 位数字设备号；第一次成功领取后锁定。之后重新登录、定时签到、补签都继续用这个号。
- **旧账号兼容**：旧版 JSON 没有 `device_id_verified` 时，合法设备号视为已验证，避免升级后第一次 `9074` 就把可用号换掉。
- **写库不变量**：`AccountStore.update` 在设备号变化时强制清零 `device_id_verified`；新增/导入账号只接受合法且不撞号的设备号，避免 `9095`。
- **日志**：新增 `device_verified` 字段，方便判断当前号是否已经成功领取过。

### v2.4.5 更新详情

- **问题根因**：自动签到、首次打开、手动签到或补签可能在同一天同一时刻并发运行，同一账号被重复 `claim`；上游按账号/IP 限流，返回 `HTTP 429` / `code=3004`。原版客户端用全局签到锁 + 单账号 RUNNING 防止重复，并对 429/5xx 做退避重试。
- **全局轮锁**：`CheckinEngine.beginRound()` 让定时、补签、首开、手动同一时间只允许一轮；手动抢不到锁会提示「签到进行中」，定时抢不到会顺延并保留下一天的闹钟。
- **单账号锁**：`CheckinEngine` 为每个账号加 RUNNING 互斥，同一账号不会同时被两个入口领取。
- **瞬时错误退避**：网络错误与 HTTP 408/429/5xx 改为最多 2 次尝试，间隔 20 秒 + 抖动；不再做 3 次密集重试，避免加深限流窗口。
- **可重试归类**：429 / 3004 / 「当前参与用户太多 / 频繁 / 限流」不再记终局失败，而是标记 `retryable`，交给 15 / 30 / 60 分钟补签；通知区分「网络或限流异常」。
- **未变**：登录、设备号、签到请求体、积分、日志、设置与界面保持 2.4.4 行为。

### v2.4.6 更新详情

- **问题背景**：原版 v1.5.1 用 WorkManager 的唯一任务 + 网络约束 + APPEND 续排保障定时任务不中断；
  国产 ROM 的后台定时并不可靠，本项目坚持零第三方依赖，需在 AlarmManager 上做等价增强。
  完整逐项对照见 [保活研究报告](docs/KEEPALIVE-RESEARCH.md)。
- **首开静默凭证保活**（移植原版）：每天首次打开 App 时静默换一次凭证，专用单线程保证「先换凭证、再首开签到」，
  不弹 Toast / 系统框；03:30 的 `MaintenanceReceiver` 保留为兜底。
- **网络等待改 NetworkCallback**：网络恢复的瞬间继续等待中的签到，15 秒上限与老设备轮询兜底保留，等价原版网络约束。
- **看门狗闹钟**：主闹钟（含随机延迟）后 15 分钟触发，独立请求码 `1004`；主闹钟当天已跑过就直接退出，
  不重复签到、不产生第二条通知，只有主闹钟被 ROM 丢弃时才补跑。
- **闹钟完整性自检**：开 App 时发现预计触发时刻已过去 5 分钟以上且当天无执行标记，判定被吞并强制重排。
- **时间 / 时区变更重排**：`BootReceiver` 增加 `TIME_SET` / `TIMEZONE_CHANGED`。
- **无新增打扰**：无前台服务、无常驻通知、无悬浮窗、无 `setAlarmClock` 常驻图标；未改动登录、签到、设备号、积分与界面；
  签名证书不变，**可直接覆盖 2.4.5 及更低版本**。

### v2.4.7 更新详情

- **问题根因**：老机型系统 WebView 是 Chrome 83，不支持类私有方法 `#x(){}`（报 `Unexpected token '('`）与 `??=`；
  官方授权页是 React 应用，脚本整体 SyntaxError 导致按钮事件挂不上，页面一直卡在加载动画。
  App 原有的降级器只认固定文件名 `/static/js/8049.`，官方改版把 chunk 改名为 `95025.*.js` / `19856.*.js` 后全部漏拦。
- **修复**：降级拦截改为「官方 CDN（`lf-cdn.trae.com.cn`）路径下所有 `/static/js/*.js`」，按路径而非文件名匹配，
  官方以后再改 chunk 编号也不会漏；第三方脚本不拦截，下载失败回退 WebView 原生加载。
- **验证**：对官方当前 27 个 chunk 全量测试，两个含私有方法的 chunk（35 / 17 处）降级后残留均为 0。
- **诊断**：`js_patch_urls` 上限从 2 提到 4，便于确认实际命中；若仍打不开，长按「重新发起登录」复制诊断信息反馈。
- **未变**：签到、设备号、积分、保活、界面全部与 2.4.6 一致；签名证书不变，**可直接覆盖 2.4.6**。

### v2.5.0 更新详情

- **症状**：登录页能显示、能输入，但点「下一步」一直转圈最后报网络错误；或页面停在骨架全黑。
- **根因一（下一步没反应）**：旧降级器用正则把源码里所有 `#name` 改成 `_$name`，但官方页面的 `#` 多是 XState 状态 ID（`"#sso-login.xxx"`）、颜色、SVG 引用，被误改后状态机跳转失败。本版改为词法扫描，跳过字符串/模板/注释/正则，只在代码位置降级私有字段（8049 的 398 处真私有字段仍全降级，7199 的状态 ID 0 误伤）。
- **根因二（SSR 黑屏）**：拦截的 module script 没带 CORS 头，被浏览器 `blocked by CORS policy` 拒收。本版补回 `Access-Control-Allow-Origin` 等头。
- **根因三（旧污染残留）**：缓存了旧版改写坏的 JS。本版加 `Cache-Control: no-store`、改 `LOAD_NO_CACHE` 并启动清缓存。
- **最重要的建议**：官方登录页用了大量 Chrome 85+ 运行时 API（`structuredClone` / `Array.at` / `Promise.any` / `Object.hasOwn` 等），语法降级补不了。**旧内核用户请更新「Android System WebView」**，升到 Chrome 85+ 后本 App 自动关闭全部降级、原生加载，登录最稳。
- **未变**：签到、设备号、积分、保活、界面全部与 2.4.7 一致；签名证书不变，**可直接覆盖 2.4.7**。

## FAQ

**Q：自动签到提示 429 / 3004 怎么办？**
A：升级到 2.4.5。2.4.5 会串行化签到轮，避免并发重复领取，并对 429/5xx 做一次 20 秒退避；仍失败会自动补签。如果当天已经失败，可以稍后手动「一键签到」。

**Q：重新登录后提示 9074 怎么办？**
A：先升级到 2.4.5。2.4.4 起重新登录会自动沿用旧设备号，不会换号。如果已经从 2.4.3 中招：在账号菜单「设置设备号」填入重新登录前的旧设备号，保存为手动号，再重新登录一次。

**Q：2.4.3 和 2.4.2 有什么区别？**
A：只修网络容错与自动补签；登录、签到、设备号校验、积分明细、日志、设置与界面全部不变，签名一致，可直接覆盖安装。

**Q：支持哪些登录方式？**
A：取决于 Trae 官方授权页；建议使用手机号 + 验证码登录。

**Q：定时签到到点没执行？**
A：检查系统是否允许自启动、后台运行与电池优化白名单；被系统推迟的任务会在下次打开 App 时补签。

**Q：token 会过期吗？**
A：应用会自动用 `refreshToken` 续期；续期失败时账号会标记「需重新登录」，重新授权一次即可。

**Q：卸载会丢失什么？**
A：账号、签到日志与设置都保存在应用私有目录，卸载即全部清除。换机或卸载前请先导出账号，步骤见 [迁移与备份](docs/MIGRATION.md)。

**Q：支持多账号吗？**
A：支持个人多账号管理；不支持代签、批量注册、多租户或任何违反平台规则的用法。

**Q：为什么安装包只有约 200 KB？**
A：项目不使用 androidx / Material / 任何第三方库，纯 Android SDK 实现，所以 APK 很小。

**Q：v2.4.6 的「看门狗」会让我收到两条签到通知吗？**
A：不会。看门狗只是保险：主闹钟当天已执行过就直接退出，不重复签到、不发第二条通知；
只有主闹钟被系统丢弃时才会补跑一次。

**Q：从 v2.4.7 升级到 v2.5.0 会丢账号吗？**
A：不会。两者签名证书完全一致（SHA-256 `6f53acbf…824b3`），versionCode 由 15 升到 18，
可直接覆盖安装，账号、日志、设备号与设置全部保留。

**Q：点「添加账号」一直黑屏转圈、按钮点不动？**
A：多为老机型 WebView 内核过旧（Chrome 83）遇到官方登录页改版。先换一次网络并点「重新发起登录」；
若仍不行，**到应用商店把「Android System WebView」更新到最新版**——这是最彻底的办法：官方登录页用了大量
Chrome 85+ 的运行时 API，内核升上去后本 App 会自动关闭全部降级、原生加载，登录即可正常完成（v2.5.0 也修了
降级器误伤状态 ID、CORS 头、缓存污染等旧内核兜底问题）。仍失败请长按「重新发起登录」复制诊断信息反馈。

## 用户文档

- [排障手册](docs/TROUBLESHOOTING.md)：9074 / 9095 / 1001 / 9004、登录弹窗、WebView、断网补签、通知、定时任务。
- [迁移与备份](docs/MIGRATION.md)：导出 / 导入账号、换机、卸载前备份、设备号保留。
- [兼容性说明](docs/COMPATIBILITY.md)：Android 版本、国产 ROM 后台设置、WebView 要求。
- [APK 归档与校验](docs/APK-ARCHIVE.md)：2.2.0 → 2.5.0 的 SHA256、签名、安装顺序。
- [English README](README.en.md)：English overview and download.

## 相关项目

| 项目 | 形态 | 与本项目的差异 |
|---|---|---|
| [Luckyboy-daidai/wb-checkin-android](https://github.com/Luckyboy-daidai/wb-checkin-android) | Android / WorkBuddy | 本项目的参考项目；本项目在 SOLO OAuth、设备号与 9074、自动补签上做了独立实现 |
| [ggzhzc/workbuddy-trae-checkin](https://github.com/ggzhzc/workbuddy-trae-checkin) | Cloudflare Worker | 云端托管，不需要安装 App；适合有 Cloudflare 账号的用户 |
| [Maquer/trae-signin](https://github.com/Maquer/trae-signin) | GitHub Actions / CLI | 纯签到脚本 + 定时工作流；适合桌面或服务器 |
| [xiaoyinge/trae-signin-gui](https://github.com/xiaoyinge/trae-signin-gui) | Windows 桌面 | Tauri 2 + Rust 单 exe；适合 Windows 用户 |

> 以上仅为同类项目索引，不是背书；请自行评估各项目的许可证、安全性与合规风险。

## 免责声明

本项目为个人独立开发的**第三方工具**，与字节跳动 / Trae 及其关联方**无任何隶属、合作或授权关系**，
不是 Trae 官方客户端。本项目按「现状」提供，不提供任何明示或默示担保；因使用或无法使用本项目
造成的任何直接或间接损失，由使用者自行承担。

请遵守 Trae 的服务协议与当地法律法规：自动化操作可能带来账号风控、限流或封禁风险，请自行评估。
本项目仅操作使用者自己的账号，不提供批量 / 多租户 / 代签服务；
是否属于平台允许的使用方式，请以 Trae 官方服务条款为准；
**请勿用于批量账号、刷量或任何违反平台规则的行为**。

签到接口行为来自社区公开调研，不是 Trae 官方公开 API，可能随官方版本变更而部分或全部失效，
本项目不承诺持续可用或及时更新；积分政策（每日奖励额度等）以 Trae 官方为准。
如平台提出要求，本项目可随时停止分发。

> 说明：本项目采用 MIT 许可证，**MIT 允许商业使用**，因此此处不写「禁止商用」；
> 下面约束的是「未经授权的收费售卖 / 官方背书」，不是许可证限制。

## 分发说明

本应用通过 GitHub Releases 等免费渠道分发，**本人未授权任何个人或机构收费售卖**；从第三方付费购得的
版本均非开发者提供，其安全性无法保证，请只从官方 Release 渠道获取更新。
本应用未上架任何应用商店，不含广告、统计与推送 SDK。

<a id="about-ai"></a>

## 关于代码来源与 AI 编写

- **原版项目**：[`Luckyboy-daidai/wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)
  （MIT，Copyright (c) 2026 闪光男孩小志）。**本项目有许多代码直接参考了它**：界面结构与配色、
  设置页分组、卡片式开关行、`Prefs` 的静态方法 + `SharedPreferences` 写法与状态回读约束、
  应用内文档章节框架、免责声明与分发说明的措辞骨架。业务层 Java 类因技术栈不同
  （本项目零 Gradle / 零 AndroidX）由 AI 对照参考重新实现。
  版权行与 MIT 全文见 [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)。
- **AI 编写**：本项目几乎所有代码全部由 **hy4** 与 **DeepSeek V4.1 Flash** 编写，
  详见 [`AI-USAGE.md`](AI-USAGE.md)。
- **引用链**：原版项目 → `changexbc/workbuddy-switch`（MIT，Copyright (c) 2026 wb-switch），
  本项目为间接参考；另参考了 `Maquer/trae-signin`、`xiaoyinge/trae-signin-gui`、
  `cowpy/TRAE-Automatic-sign-in` 的公开接口契约与错误码语义（未复制其代码）。
- **依赖库**：无第三方依赖，纯 Android SDK 原生实现，故无依赖许可证需要声明。

## 致谢

感谢原版项目 [`wb-checkin-android`](https://github.com/Luckyboy-daidai/wb-checkin-android)
提供的产品形态、界面组织与设置项参考，以及上述开源项目对登录链路、设备号形态、
`req_source=2` 与服务端账本口径的公开调研。所有第三方版权与许可证声明见
[`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)。

## License

[MIT](LICENSE) © 2026 辉夜彩叶一休尼、我是八千代的狗

完整文档索引：[原理与架构](ARCHITECTURE.md) · [隐私说明](PRIVACY.md) ·
[第三方声明](THIRD-PARTY-NOTICES.md) · [AI 使用声明](AI-USAGE.md) ·
[安全政策](SECURITY.md) · [贡献指南](CONTRIBUTING.md) · [更新日志](CHANGELOG.md) ·
[排障手册](docs/TROUBLESHOOTING.md) · [迁移与备份](docs/MIGRATION.md) ·
[兼容性说明](docs/COMPATIBILITY.md) · [Release Notes](docs/RELEASE_NOTES_v2.5.0.md) ·
[行为准则](CODE_OF_CONDUCT.md) · [APK 归档与校验](docs/APK-ARCHIVE.md) · [English](README.en.md)
