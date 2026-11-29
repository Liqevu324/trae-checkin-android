# APK 归档与校验（2.2.0 → 2.5.0）

> 历史版本仅归档 APK 与更新说明；1.0.0 / 2.0.0 / 2.1.x 的 APK 未保留。
> 仓库源码以当前 `main` 为准，旧版本源码未单独归档。

## 版本总览

| 版本 | versionCode | 大小 | SHA256 | Release |
|---|---:|---:|---|---|
| 2.2.0 | 6 | 157 KB | `da0ea7ac3bd406c6fa4e9e48e5320bc54a503e3678ab7d3fe50173fe2e62e518` | [v2.2.0](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.2.0) |
| 2.3.0 | 7 | 161 KB | `93ab74df9d6c686001358dcaa909601079f84f35cc35f458789f63fe6f12eb55` | [v2.3.0](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.3.0) |
| 2.4.0 | 8 | 194 KB | `b637ce1b0c2c6dc760719cbf6c51c05c7a0454b8ea4778a3d7816ae7579ca717` | [v2.4.0](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.0) |
| 2.4.1 | 9 | 194 KB | `3c5addfb55a92df2bc9bec3f50501ac780588b0e1b3c765ec8ae181090cb77b4` | [v2.4.1](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.1) |
| 2.4.2 | 10 | 194 KB | `48a74c12d81bfa86e6e1f78b429cd256ee5a968ef3e7827f654dac24066e7e5d` | [v2.4.2](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.2) |
| 2.4.3 | 11 | 198 KB | `849abc9e8873006ce008ce70fd42a9c713da69dc108d6dbdac824dde6622323a` | [v2.4.3](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.3) |
| 2.4.4 | 12 | 198 KB | `747e1e656fd88d903e236a53e76813b101962e74d7972bfe01d84bb1914f1d61` | [v2.4.4](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.4) |
| 2.4.5 | 13 | 198 KB | `63c898fc3a7a8d2f6caabd6f7c4070e8596dfe5a3fe5f7763105bd56f20140ca` | [v2.4.5](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.5) |
| 2.4.6 | 14 | 202 KB | `e2c42c1197a760ca47a980881fabf45810add4c49cc53216644e59673bb1be64` | [v2.4.6](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.6) |
| 2.4.7 | 15 | 202 KB | `94a38d115d57e86b2b0301601c79d37c01c323dc8dff088c9a29f43058a0d0eb` | [v2.4.7](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.4.7) |
| 2.5.0 | 18 | 202 KB | `8753e66ea514ea01c5603fc3e3f740fa27aa56badffbd1bb103e051359e00059` | [v2.5.0](https://github.com/Liqevu324/trae-checkin-android/releases/tag/v2.5.0) |

## 签名

11 个 APK 使用同一把签名私钥，证书 SHA-256 均为：

```text
6f53acbfb3dc6723db5239232a1b039d003e30387727844956c6061882b824b3
CN=TraeCheckin, O=Personal, C=CN / RSA 2048 / 别名 trae
```

因此 2.2.0 → 2.5.0 可以逐个覆盖安装，账号、签到记录、手动设置的设备号与设置都会保留。
2.4.4 修复了重新登录换设备号导致的 `9074`；2.4.5 修复了并发签到触发的 `429/3004`；
2.4.6 增强保活（首开凭证保活 / 看门狗 / 闹钟自检）；2.4.7 修老机型登录页黑屏；签名证书始终未变。

## 安装建议

- 只想用最新版：安装 `TraeCheckin-2.5.0.apk`。
- 想体验版本差异：从低到高依次覆盖安装即可；**不建议从高版本降级**，Android 会拒绝 `versionCode` 更低的包。
- 卸载会清空本地账号、日志与设置；卸载前请先在 App 内导出账号。
- 从源码自行构建、且未使用原私钥签名的 APK 签名不同，必须先卸载旧版再安装。

## 校验

```bash
sha256sum TraeCheckin-2.5.0.apk
apksigner verify --print-certs TraeCheckin-2.5.0.apk
```

完整 SHA256 列表见 [`SHA256SUMS.txt`](SHA256SUMS.txt)，证书信息见 [`SIGNING-CERT.txt`](SIGNING-CERT.txt)。
