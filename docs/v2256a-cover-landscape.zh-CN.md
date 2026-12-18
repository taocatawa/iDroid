# FlipIdroid v977：vivo V2256A 外侧盖屏横屏使用指南

本指南面向桃绿发布的 FlipIdroid v977 最终版，说明如何为 vivo V2256A 外侧盖屏启用 macOS 横屏控制。

## 适用范围与安全边界

- v977 发布 APK 包含“外侧盖屏横屏”设置；如果设置页没有对应开关，请确认安装的是下方链接的 FlipIdroid v977。
- 仅当程序运行时确认目标为内置外侧盖屏、且 macOS 正在该屏运行时，才会尝试锁定该盖屏横屏。
- 内屏、USB-C 外接显示器和 Presentation 显示不会作为目标。离开已验证的盖屏后，会恢复原有方向策略。
- 该功能使用 Shizuku 执行显示方向策略，不要求 root。
- **目前尚未在 vivo V2256A 实机上验证。** 请把它视为待实机验证的功能。

## 安装与版本

- 从 [FlipIdroid v977 最终版发布页](https://github.com/taocatawa/iDroid/releases/tag/flipidroid-v977)下载 [`FlipIdroid-v977.apk`](https://github.com/taocatawa/iDroid/releases/download/flipidroid-v977/FlipIdroid-v977.apk)。本指南只针对此最终版。
- 应用包名为 `me.taoawa.flipidroid`，version code 为 `977`，version name 为 `0.10-flipidroid-977`。APK SHA-256：`742b41438307aaad7b8246c80cc6e3a78714bd8c6f70b7ed614108502802ac7c`。
- 签名证书 SHA-256：`7cf338d900a63ac7751c97af8ebc9218f707e1a100952a1db0fea2f746e804f4`。Android 仅允许使用相同签名证书更新同包名应用。
- 安装后先完成应用内的设备检查和系统准备，再进行下方设置。

## 准备 Shizuku

如果使用无线调试启动 Shizuku，需要 Android 11 或更新版本。请按 [Shizuku 官方设置指南](https://shizuku.rikka.app/guide/setup/) 中的 “Start via wireless debugging” 完成配对并启动 Shizuku；Android 重启后需要再次启动服务。

开始前请确认 Shizuku 首页显示服务正在运行。

## 启用外侧盖屏横屏

1. 打开 iDroid **设置 → 电脑桌面模式**。
2. 开启 **macOS 在外侧盖屏运行时强制横屏**。
3. 在同一页面的 **Shizuku 授权诊断** 区域，点 **请求 Shizuku 授权**，并在 Shizuku 中允许 iDroid。
4. 让 macOS 在 vivo V2256A 的外侧盖屏上运行。方向控制只会在该显示屏通过运行时校验后触发。
5. 在诊断区域查看盖屏方向读回与横屏控制状态；成功状态应表明盖屏命令和方向读回均已确认。

## 故障排查

- **提示 Shizuku 未运行：** 回到 Shizuku 启动服务，再返回 iDroid 请求授权。无线调试启动在重启后需要重新启动。
- **开关存在但没有横屏：** 确认 macOS Activity 正运行在外侧盖屏，而不是内屏、外接显示器或 Presentation 显示；同时确认 Shizuku 仍在运行且已允许 iDroid。
- **出现方向命令错误或状态未确认：** 在 **Shizuku 授权诊断** 中点 **导出 Shizuku 诊断日志**，并连同设备型号、Android 版本和复现步骤提交问题反馈。
- **恢复原方向：** 关闭该开关，或将 macOS 移出已验证的外侧盖屏；功能离开适用条件后会恢复原有方向策略。
