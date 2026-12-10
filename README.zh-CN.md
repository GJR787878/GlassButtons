# GlassButtons

[English](README.md) · **简体中文** · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Android / Jetpack Compose 的**液态玻璃导航组件库**。手机上是会折射页面内容的玻璃底栏；平板、展开的折叠屏上，同一份导航项自动变成可展开的侧边栏。另附一套纯 Java 的玻璃拟态按钮，给不使用 Compose 的工程。

底板、放大胶囊和拖动手势**原样移植自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)**（Apache-2.0）；模糊、backdrop 与 AGSL 着色器来自 [COUI](https://github.com/suqi8/coui)（`io.github.suqi8.coui.kmp`）。没有自造着色器，也没有重写手势。

![自适应导航：手机 / 折叠屏 / 平板](docs/images/adaptive-navigation.png)

## 有什么

- **`FloatingBottomBar`**：手机底栏。玻璃底板 + 会放大折射下方内容的胶囊 + 拖动回弹 + 跟随设备倾斜的高光；3 / 4 / 5 / N 项自动等分宽度。
- **`LiquidNavigationRail`**：平板与折叠屏侧栏。一个按钮在窄栏（图标在上、文字在下）与宽栏（图标在左、文字在右）之间切换，每个坐标都做线性插值，文字是滑出去而不是淡出；支持 RTL 镜像、弹簧可打断。
- **`rememberIsWideScreenLayout()`**：一次调用决定用底栏还是侧栏——窗口宽 ≥ 600dp、折叠屏已展开（`FoldingFeature`）、或 `smallestScreenWidthDp ≥ 600dp`。
- **另外 16 个组件**：角标（圆点 / 数字 / 文本）、三态玻璃按钮（普通 / 禁用 / 加载）、行内提示、Snackbar、卡片、列表项、开关、分段控件、搜索框、顶栏、底部弹层、对话框。
- **`GlassTheme` + `GlassTokens`**：尺寸、时长、透明度、描边全部收在一套可替换的 token 里，深浅各一套默认值；改一处，整棵组件树跟着变。
- **`:glassbutton`**：不依赖 androidx 与 Compose 的纯 Java 版本，minSdk 26。
- **Glass UI Demo**：只使用公开 API 写的示例 App，8 种语言，同时也是本仓库所有截图的回归现场。

## 环境要求

| 项 | 值 |
| --- | --- |
| minSdk | 33（`:liquid-compose`，AGSL `RuntimeShader` 的下限）；`:glassbutton` 为 26 |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / Compose 编译器插件 | 2.4.10 |
| Compose Multiplatform | 1.11.1（Android 上解析到 androidx compose 1.11.2） |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| 宿主工程 | `android.useAndroidX=true`，且组件树必须包在 `COUITheme` 里 |

## 接入

三种方式，按**今天的验证程度**排序。

**1. 直接引源码（立即可用）**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. 本地 Maven（每次 CI 都会验一遍）**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```groovy
// settings.gradle
repositories { mavenLocal(); google(); mavenCentral() }
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. JitPack 坐标（配置已就绪，但还没在 JitPack 上真跑过）**

发布配置按 JitPack 约定写好（`com.github.GJR787878:liquid-compose`，含 sources jar）。`compileSdk 37` 可能超出 JitPack 构建镜像自带的 SDK，所以这个坐标现在是"随时可发"而不是"已经发布"：推到 JitPack 或你自己的仓库，产物本身就是对的。

图标**不在**库的 `api` 依赖里——`LiquidNavItem` 收 `ImageVector`，需要宿主自己加 `androidx.compose.material:material-icons-core` 或用自己的图标资源。

## 模块

![模块依赖](docs/images/modules.png)

| 模块 | 内容 | 依赖 |
| --- | --- | --- |
| `:glassbutton` | 纯 Java 玻璃视图：`GlassCapsuleButton`、`GlassRadioButton`、`GlassNavBar`、`GlassDialog` | 无，不依赖 androidx |
| `:liquid-compose` | 主库：导航、16 个组件、主题 token、窗口辅助 | COUI 2.1.0、Compose 1.11.1、androidx.window |
| `:sample` | **Glass UI Demo** 示例 App | `:liquid-compose` |

## 文档

- **[项目介绍](docs/overview.md)**：这个库要解决什么、刻意不做什么、内部怎么组织。
- **[按 UI 类型索引的组件目录](docs/components.md)**：从"我要做什么"出发选组件，每条给最小可复制调用。
- **[API 参考](docs/api.md)**：每个公开符号、参数语义与反例。
- **[接入说明](docs/integration.md)**：坐标、宿主要求、消费者冒烟怎么跑。
- **[AGENTS.md](AGENTS.md)**：仓库地图、不变量与验证清单，给 AI Agent 看。

组件目录与 API 参考目前是中文；README 这一层是八语入口。

## 用法

一份导航项，两种布局共用：

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "首页"),
    LiquidNavItem(Icons.Filled.Star, label = "收藏"),
    LiquidNavItem(Icons.Filled.Settings, label = "设置"),
)

COUITheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
    GlassTheme {
        if (rememberIsWideScreenLayout()) {
            Row(Modifier.fillMaxSize()) {
                LiquidNavigationRail(
                    items = tabs,
                    selectedIndex = selected,
                    onSelected = { selected = it },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                )
                Page(Modifier.weight(1f), selected)
            }
        } else {
            val backdrop = rememberLayerBackdrop { drawRect(scheme.background); drawContent() }
            Box(Modifier.fillMaxSize()) {
                Page(Modifier.layerBackdrop(backdrop), selected)   // 页面内容成为采样源
                FloatingBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
                    selectedIndex = selected,
                    onSelected = { selected = it },
                    backdrop = backdrop,
                    tabsCount = tabs.size,                         // 必须等于实际项数
                ) {
                    tabs.forEachIndexed { i, tab ->
                        FloatingBottomBarItem(
                            modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                            selected = selected == i,
                            onClick = { selected = i },
                        ) { Text(tab.label) }
                    }
                }
            }
        }
    }
}
```

其余组件——角标、按钮、对话框、弹层、提示——都是一次 composable 调用，见[组件目录](docs/components.md)。

## 设计要点

![底栏几何](docs/images/bottom-bar-metrics.png)

- 底板宽度等于各 item 之和（`IntrinsicSize.Min`），不会撑满屏幕；每个 item 用 `rememberBottomBarItemWidth()` 或自己的算式给宽度。
- 胶囊宽 = `(底板宽 - 8dp) / tabsCount`，拖动范围 `0..tabsCount-1`，松手吸附到 `round()`；栏高 64dp，内边距 4dp，底板与胶囊都是 `CircleShape`。

![侧栏展开](docs/images/rail-expand.png)

- 侧栏 78dp → 178dp，图标起点 16dp、文字起点 48dp，全部线性插值；进度只用一个 `animateFloatAsState` 驱动，所以只有绘制层在变。
- 深浅色不是滤镜关系。`GlassTokensLight` 用极细的深色描边和更强的次要文字浓度——深色下好看的"白玻璃压白字"，放到白页面上会直接消失。

## Glass UI Demo

`:sample` 只依赖公开 API，同时是验收现场：三页内容、3 / 4 / 5 项即时重排、覆盖全部组件、语言按钮按 English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी 循环（默认英语），以及一个应用内调试面板（角标、项数、触觉、浅色模式、RTL 预览）。

```bash
./gradlew :sample:assembleDebug     # 调试
./gradlew :sample:assembleRelease   # R8 包，约 2.2 MB
```

JDK 17 + Android SDK 37 即可，`local.properties` 写 `sdk.dir`。已签名的包挂在 [Releases](https://github.com/GJR787878/GlassButtons/releases)。

## 验证

- **CI**（`.github/workflows/build.yml`）每次 push 都跑：带 R8 的 `:sample:assembleRelease`，以及一个"消费者"任务——把库发布到本地 Maven 仓库，再用一个独立工程依赖那个 AAR 编译。
- **消费者冒烟**（`tools/consumer-smoke`）：因为"我这儿能编译"不等于"别人能依赖"。它能抓出缺失的传递依赖、坏掉的 API 签名，以及 `android.useAndroidX` 这类宿主要求。
- **API 面**（`tools/api_surface.py`）打印 47 个公开符号，数字与 `AGENTS.md` 对齐，公开 API 不会悄悄消失。

## 边界

这个项目刻意不做的事：

- 没有上 Maven Central，JitPack 也还没真正构建过——见[接入](#接入)。
- 组件目录与 API 参考只有中文。
- 没有 instrumentation / 截图测试；手势、TalkBack 顺序、2.0× 大字号靠真机人工确认。
- minSdk 33 是硬门槛：没有 AGSL 时玻璃退化成半透明实底，老设备看到的是"扁的版本"，而不是看起来错的版本。

## 许可

Apache-2.0。底栏与液态玻璃绘制派生自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)（Apache-2.0）；模糊、backdrop、着色器由 COUI 提供。见 [LICENSE](LICENSE)。
