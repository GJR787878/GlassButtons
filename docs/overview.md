# 项目介绍

> 这份文档回答“这是什么、为什么这样做、边界在哪”，不列 API。符号级内容看 [api.md](api.md)，按场景挑组件看 [components.md](components.md)，接入步骤看 [integration.md](integration.md)。English version: [overview.en.md](overview.en.md)。

## 一句话

一套 Android / Jetpack Compose 的导航组件：手机上是**会折射页面内容的液态玻璃底栏**，平板与展开的折叠屏上自动变成**可展开的玻璃侧栏**，两者共用同一份导航项。

## 它解决什么问题

系统自带的 `BottomNavigationView` 与 Compose 的 `NavigationBar` 有两个天花板：

1. **视觉上只能给一块纯色底**。想在底栏上做出“玻璃透镜压住滚动内容”的效果，需要自己拿 `RuntimeShader` 写折射、自己接 `backdrop`、自己算高光。
2. **平板/折叠屏上是“放大的手机导航”**。宽屏应该换成侧栏，但底栏与侧栏的项宽、动效、选中态、RTL 镜像全部要重写一遍。

这个库把两件事都收进同一套 API：一份 `List<LiquidNavItem>`，一个 `rememberIsWideScreenLayout()` 判定，布局就该换就换；玻璃的绘制与手势来自上游实现，不做二次发明。

## 上游关系（重要）

底栏底板、放大胶囊、拖动手势、`DampedDragAnimation` 等**原样移植自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)**（Apache-2.0），只改了包名，逻辑没有重写。模糊、backdrop、着色器来自 [COUI](https://github.com/suqi8/coui)。

这条关系的实际含义：

- 上游的视觉与手感是基准，本仓库不“优化”成另一套。
- 上游的 bug 会一起继承，所以本项目补了 `smoothScrollTo` 替代 `animateScrollTo`（R8 下会崩），并把这类坑写进 [AGENTS.md](../AGENTS.md) 的不变量。
- 想改玻璃本身的成像参数（折射强度、高光走向），入口是 `GlassTokens`，而不是散落在组件里的常量。

## 能力清单

| 层 | 内容 |
| --- | --- |
| 导航 | `FloatingBottomBar`（底栏）、`LiquidNavigationRail`（侧栏）、`LiquidNavItem`、`LiquidBadge` |
| 判定 | `rememberIsWideScreenLayout()`、`rememberLiquidNavLabelsVisible()`、`rememberBottomBarItemWidth()`、`rememberWindowPosture()`（折叠屏铰链）、`rememberBottomBarContentPadding()` |
| 内容组件 | `LiquidCard`、`LiquidListItem`、`LiquidSwitch`、`LiquidSegmented`、`LiquidSearchField`、`LiquidTopBar` |
| 反馈组件 | `LiquidGlassButton`（三态）、`LiquidInlineMessage`、`LiquidSnackbar`、`LiquidBottomSheet`、`LiquidDialog` |
| 主题 | `GlassTheme`、`GlassTokens`、`GlassTokensDark` / `GlassTokensLight`、`LocalGlassTokens`、`glassContentSecondary()` |
| 纯 Java | `:glassbutton` 模块：`GlassCapsuleButton`、`GlassRadioButton`、`GlassNavBar`、`GlassDialog` |

一共 47 个公开符号，`python3 tools/api_surface.py` 可复现。

## 架构与取舍

**为什么玻璃效果不自研。** 折射需要 AGSL `RuntimeShader` + 采样层（`rememberLayerBackdrop`），自己写意味着要为不同 GPU 调参数。上游已经调好，直接复用，代价是必须跟着 COUI 的版本走（当前 2.1.0）。

**为什么 minSdk 33。** `RuntimeShader` 是 API 33 才有的。低于 33 不是崩溃，而是退化：`useBlur` 自动变 `false`，组件画半透明实底 + 描边。宁可“扁一点”，不要“看起来坏了”。

**为什么所有尺寸进 token。** 底栏高度、侧栏宽度、动效时长、描边透明度、次要文字浓度全在 `GlassTokens` 里，深浅各一套。接入方改品牌圆角、改栏高不需要动源码，也不需要给库提 PR。

**为什么深浅色两套 token 而不是一个滤镜。** 深色下“白玻璃 + 白字”是高级感，同样的组合铺到白页面上就是“什么都看不见”。`GlassTokensLight` 因此改用极细深色描边、更高浓度的次要文字，以及 `surfaceColor`（淡黑底）替代半透明白。这不是美化，是可读性底线。

**为什么导航只有两个组件。** 底栏与侧栏覆盖了手机、平板、折叠屏三种形态；更多形态（车机、TV）需要完全不同的交互模型，硬塞进同一套 API 只会让参数爆炸。

## 质量保障

| 手段 | 抓什么 | 在哪 |
| --- | --- | --- |
| Release 构建 | R8 收缩/混淆后的崩溃、资源裁剪过度 | CI `sample-release` |
| 消费者冒烟 | 传递依赖缺失、API 签名不匹配、宿主要求（`useAndroidX`） | CI `consumer-smoke` + `tools/consumer-smoke` |
| API 面统计 | 公开符号被误删 / 误改 | `tools/api_surface.py`，数字对齐 `AGENTS.md` |
| 真机 | 手势跟手性、模糊表现、TalkBack、2.0× 字号 | 人工，每次出包 |

没有的部分也说清楚：没有 instrumentation 测试、没有截图对比、没有性能基准。这三样都要额外的时间与设备矩阵，目前靠真机人工兜底。

## 适用 / 不适用

**适合**：想要一套“手机底栏 + 平板侧栏”统一导航、又希望视觉上有玻璃质感的 Compose 应用；需要把玻璃按钮放进传统 View 体系的工程（用 `:glassbutton`）。

**不适合**：minSdk 必须低于 33 的项目（玻璃会退化成实底）；要求“零第三方依赖”的项目（COUI 是硬依赖）；需要 Material 3 严格规范的场景（这套是自成一套视觉语言，不是 M3 的换皮）。

## 后续可能做

按价值排序，都还没做：

1. **Maven Central 发布**——现在是源码内联 / 本地 Maven，JitPack 尚未实测（`compileSdk 37` 可能超出其镜像）。
2. **instrumentation + 截图测试**——把“真机人工”里能自动化的部分（布局、选中态、深浅色）固化下来。
3. **英文版 components / api 文档**——README 已经是八语，细节文档目前只有中文。
4. **更多形态**——车机 / TV 是另一套交互模型，需要独立组件而不是参数开关。
