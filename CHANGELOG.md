# 更新日志

## 未发布

### 文档
- README 拆分为 8 种语言：English（默认）/ 简体中文 / Русский / Français / Deutsch / Español / Português / हिन्दी，顶部语言栏直达
- 补充 GitHub topics、模块表中新增 `:sample`

### `:sample`（Glass UI Demo）
- 独立参考 App，只调用 `:liquid-compose` 公开 API，从零实现，不依赖 `:demo`
- 8 语言文案表，默认英语，语言按钮按 English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी 循环
- 手机底栏与宽屏侧栏共用一份 tab 列表；折叠屏展开自动切侧栏

## v1.0.0 — 2026-12-10

首个正式版：液态玻璃导航栏（手机底栏 + 平板/折叠屏侧栏）+ 演示 App。

### `:liquid-compose`
- `FloatingBottomBar` / `FloatingBottomBarItem`：AppMarket（Apache-2.0）液态玻璃底栏原样移植，含 `liquid/{Lens,InnerShadow,Vibrancy,CombinedBackdrop}`、`animation/{DampedDragAnimation,InteractiveHighlight}`
- `LiquidNavigationRail`：宽屏侧边栏，收起 78dp / 展开 178dp，图标与文字坐标按 `LinearEasing` 线性插值，点顶部按钮切换
- `rememberIsWideScreenLayout()`：窗口宽 ≥ 600dp、折叠屏展开（`FoldingFeature` FLAT / HALF_OPENED）、`sw600dp` 任一命中走侧栏
- `rememberBottomBarItemWidth()`：按窗口宽算底栏每项宽度，3 / 4 / 5 / N 项自动等分
- 底层依赖 `io.github.suqi8.coui.kmp:coui-blur / coui-ui:2.1.0`（Maven Central）与 `androidx.window:window:1.5.0`

### `:glassbutton`
- 纯 Java 玻璃组件：`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`，不依赖 androidx

### `:demo`
- Compose 三页演示（导航一 10 项 / 导航二 20 开关 / 导航三 10 组）+ 全屏二级页
- 导航一顶部可即时切换底栏 3 / 4 / 5 项
- 内置三语表，可循环切简体 / English / 繁體
- release 开 R8 + 资源裁剪：27.6MB → 2.2MB

### 工具链
- AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1
