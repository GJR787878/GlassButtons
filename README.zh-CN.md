# GlassButtons

[English](README.md) · **简体中文** · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> 需 `355b98c` 及之后的提交：更早的版本在侧栏把选中项滚入视野时调用 `ScrollState.animateScrollTo`，release + R8 下会抛 `Float cannot be cast to kotlin.Unit` 崩溃。

Android / Jetpack Compose 的**液态玻璃导航**组件库：手机上是会折射页面内容的玻璃底栏，平板与折叠屏展开后自动换成可展开的侧边栏。另附一套纯 Java 的玻璃拟态按钮组件。

底栏的绘制与动效**原样移植自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)**（Apache-2.0），没有自造着色器，也没有重写手势。

![自适应导航：手机 / 折叠屏 / 平板](docs/images/adaptive-navigation.png)

## 特性

- **手机底栏** `FloatingBottomBar`：玻璃底板 + 放大折射胶囊 + 拖动回弹 + 设备倾斜高光，底层走 COUI 的 backdrop / AGSL 着色器
- **平板 / 折叠屏侧栏** `LiquidNavigationRail`：一个按钮在窄栏（图标在上、文字在下）与宽栏（图标在左、文字在右）之间切换，栏宽与每个坐标都做线性插值
- **自适应判定** `rememberIsWideScreenLayout()`：窗口宽 ≥ 600dp、折叠屏已展开（`FoldingFeature` FLAT / HALF_OPENED）、`smallestScreenWidthDp ≥ 600dp`，任一命中即走侧栏
- **任意项数**：3 / 4 / 5 / N 项自动等分，只要 `tabsCount` 与实际 item 数一致；`rememberBottomBarItemWidth()` 按窗口宽算每项宽度
- **纯 Java 组件**：`:glassbutton` 提供玻璃胶囊按钮、单选、弹窗、导航栏，不依赖 androidx 与 Compose
- **示例 App** `Glass UI Demo`：三页内容，8 种语言（默认英语），顶部可即时切 3 / 4 / 5 项

## 模块结构

![模块依赖](docs/images/modules.png)

| 模块 | 内容 | 依赖 |
| --- | --- | --- |
| `:glassbutton` | 纯 Java 玻璃组件（`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`） | 无 androidx |
| `:liquid-compose` | `FloatingBottomBar`、`LiquidNavigationRail`、`rememberIsWideScreenLayout()`、`rememberBottomBarItemWidth()` | COUI 2.1.0、Compose、androidx.window |
| `:sample` | **Glass UI Demo**，本文档的参考实现 | `:liquid-compose` |

工具链：AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1。
`:glassbutton` minSdk 26；`:liquid-compose`、`:sample` minSdk 33（COUI 与 `RuntimeShader` 的下限）。

## 组件目录

- **[按 UI 类型索引的组件目录](docs/components.md)**：想做什么 → 用哪个组件，每条都给可直接复制的最小调用。
- **[API 参考](docs/api.md)**：每个公开符号、参数语义与反例。
- **[AGENTS.md](AGENTS.md)**：仓库地图、不变量与验证清单，给 AI Agent 看。

## 快速开始

组件库未发布到 Maven，直接引入模块：

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### 手机：液态玻璃底栏

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // 底板采样到的底色
    drawContent()                 // 页面内容一起进入 backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // 必须挂上，否则没有可折射的内容
            .verticalScroll(rememberScrollState()),
    ) { /* 页面内容 */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // 必须等于 item 数
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // 用 COUI 的同名 CompositionLocal，Material 的不生效
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### 平板 / 折叠屏：可展开侧栏

```kotlin
var expanded by rememberSaveable { mutableStateOf(false) }

LiquidNavigationRail(
    items = tabs.map { LiquidNavItem(it.icon, it.label) },
    selectedIndex = selected,
    onSelected = { selected = it },
    expanded = expanded,
    onExpandedChange = { expanded = it },
)
```

### 自适应：同一份 tab 列表

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* 同上 */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* 同上 */)
    }
}
```

## 参数

### `FloatingBottomBar`

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `selectedIndex` | `Int` | 当前项，越界会被夹到 `0..tabsCount-1` |
| `onSelected` | `(Int) -> Unit` | 点击 / 拖拽结束回调 |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`，页面内容作为采样源 |
| `tabsCount` | `Int` | **必须等于 item 数**；决定胶囊宽度与拖动范围，变化时 `key(tabsCount)` 重建手势 |
| `modifier` | `Modifier` | 位置、外边距 |
| `isBlurEnabled` | `Boolean` | `false` 退化为实心胶囊，不采样背景 |

### `LiquidNavigationRail`

| 参数 | 默认值 | 说明 |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`，数量不限 |
| `selectedIndex` / `onSelected` | — | 选中项与点击回调 |
| `expanded` / `onExpandedChange` | — | 展开态与顶部按钮回调 |
| `collapsedWidth` | `78.dp` | 收起宽度 |
| `expandedWidth` | `178.dp` | 展开宽度 |
| `itemHeight` | `64.dp` | 单项高度 |
| `animationDurationMillis` | `280` | 展开 / 收起时长，`LinearEasing` |
| `showDivider` | `true` | 右侧 1dp 分隔线 |

### 辅助方法

| 方法 | 说明 |
| --- | --- |
| `rememberIsWideScreenLayout()` | 是否走宽屏导航（600dp / `FoldingFeature` / sw600dp） |
| `rememberBottomBarItemWidth(tabsCount, …)` | 每项推荐宽度 = `(窗口宽 - 20dp - 8dp) / tabsCount`，不小于 48dp |

## 设计细节

![底栏几何](docs/images/bottom-bar-metrics.png)

- 底板宽度 = 各项宽度之和（内部是 `Modifier.width(IntrinsicSize.Min)`，**不会**自动拉伸到屏宽），项宽用 `rememberBottomBarItemWidth()` 或自己的算法补齐
- 胶囊宽 = `(底板宽 - 8dp) / tabsCount`，拖动范围 `0..tabsCount-1`，松手按 `round()` 吸附
- 底栏高 64dp、内部 padding 4dp，底板与胶囊均为 `CircleShape`

![侧栏展开](docs/images/rail-expand.png)

- 栏宽 78dp → 178dp；图标起点 16dp、文字起点 48dp，随展开进度线性插值，文字是平移而非淡入淡出
- 收起时图标居中、文字在图标下方；展开时二者并排
- 展开进度由 `animateFloatAsState(LinearEasing)` 驱动，只触发绘制层变化

## Java 玻璃组件（`:glassbutton`）

不依赖 Compose 的一套 View 组件，视觉参数集中在 `GlassButtonDrawable.java` 顶部常量：

- `GlassCapsuleButton`：胶囊按钮，默认态 / 选中态 / 按压态三套玻璃分层
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`：单选、底部导航、玻璃弹窗

## Glass UI Demo（`:sample`）

只调用公开 API、从零写的参考 App。三页（导航一 ~ 三）：3 / 4 / 5 项即时重排、三个开关、五选项弹窗回显、全屏二级页、语言按钮循环 **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी**（默认英语）、互斥单选、透明度滑杆带实时百分比与预览、输入文本弹窗、颜色选择器。第二页 20 个开关加版本行，第三页 10 组说明加整行开关。

```bash
./gradlew :sample:assembleDebug     # 调试包
./gradlew :sample:assembleRelease   # R8 裁剪后的正式包，约 2.1MB
```

JDK 17 + Android SDK 37 即可，`local.properties` 写好 `sdk.dir`。

## 版本与许可

当前版本 **1.0.0**（`versionCode 1`），更新记录见 [CHANGELOG.md](CHANGELOG.md)。

底栏与液态玻璃实现来自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)（Apache-2.0），模糊与着色器来自 `io.github.suqi8.coui.kmp`（COUI）。本项目同样以 Apache-2.0 发布。
