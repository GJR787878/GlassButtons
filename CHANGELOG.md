# 更新日志

## v1.0.0 — 2026-12-10

首个正式版：液态玻璃组件库 + 全 Compose 演示。

### 组件库 `:glassbutton`（纯 Java，无 androidx / Compose 依赖）
- `GlassCapsuleButton`：胶囊按钮（玻璃底、描边、按压反馈）
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`：单选、底部导航、玻璃弹窗

### 液态玻璃底栏 `:liquid-compose`
- AppMarket（Apache-2.0）液态玻璃底部导航栏原样移植：`FloatingBottomBar` / `FloatingBottomBarItem`
- 绘制与动效全部沿用上游：`liquid/{Lens,InnerShadow,Vibrancy,CombinedBackdrop}`、`animation/{DampedDragAnimation,InteractiveHighlight}`
- 底层依赖 `io.github.suqi8.coui.kmp:coui-blur:2.1.0`（Maven Central）

### 演示 App `:demo`
- 全 Compose 三页演示（导航一 10 项 / 导航二 20 开关 / 导航三 10 组），二级全屏页
- 文案走内置三语表，可点击循环切换简体 / English / 繁體
- 底栏即原版 `FloatingBottomBar`，页面内容作为其 backdrop 采样源

### 工具链
- AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1
- `:glassbutton` minSdk 26；`:liquid-compose`、`:demo` minSdk 33
