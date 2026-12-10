# 更新日志

## v1.7.0 — 2026-12-10

### 变更（demo 全量迁到 Compose / 原版底栏）
- `MainActivity`、`SecondScreenActivity` 由 Java 逐项改写为 Compose（同名类，文案仍走 `L.java` 三语表，选项 / 数量 / 交互与旧版一致）
  - 导航一：l1~l3 开关、l4 五选项弹窗、l5 二级页、l6 循环切语言、l7 互斥单选、l8 透明度滑杆、l9 输入弹窗、l10 三色选择
  - 导航二：20 个开关 + 版本行；导航三：10 组描述 + 整行开/关
- 底栏直接用 `:liquid-compose` 的原版 `FloatingBottomBar`（AppMarket 代码，未改一行绘制逻辑），页面内容作为它的 backdrop 采样源
- 删除上一版自造的 `ComposeMainActivity` 及其 4 tab 页面
- 冒烟测试改名 `MainActivityTest`，继续覆盖「Compose Activity 可启动 / 可布局」

## v1.2.0 — 2026-12-10

### 变更（方向纠正：不再手搓，直接移植原版）
- 新增 `:liquid-compose` 模块：AppMarket 的液态玻璃底栏 **原样移植**（7 个 Kotlin 文件，1163 行，仅改包名）
  - `FloatingBottomBar.kt` / `animation/{DampedDragAnimation,InteractiveHighlight}.kt`
  - `liquid/{Lens,InnerShadow,Vibrancy,CombinedBackdrop}.kt`
  - 底层沿用上游 `io.github.suqi8.coui.kmp:coui-blur:2.1.0`（Maven Central），不自研 backdrop / 着色器
- 仓库工具链整体升级：AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose 1.11.1
- demo 启动页改为 Compose（`ComposeMainActivity`）：打开即原版底栏，4 个 tab
- Java 组件演示保留，入口移到「设置」页
- `:glassbutton` 仍是纯 Java，无 androidx / Compose 依赖；demo 与 liquid-compose 的 minSdk 提到 33（COUI 与 RuntimeShader 的下限）

### 修复
- ComposeView 放在普通 `Activity` 里会因缺 `ViewTreeLifecycleOwner` 闪退 → 改用 `ComponentActivity`
- 新增 Robolectric 冒烟测试（`ComposeMainActivityTest`）：JVM 上真实启动 Activity + 组合 + 布局，可复现此类启动崩溃

## v1.1.2 — 2026-12-10

### 新增（把原版的着色器直接搬过来了）
- **`GlassLensShader`**：圆角矩形折射 AGSL 着色器，源码原样移植自
  Kyant0/AndroidLiquidGlass（Apache-2.0）→ AppMarket `liquid/Lens.kt`
  - 包含圆角矩形 SDF、圆形映射位移、`depthEffect` 深度折射、`chromaticAberration` 七通道色散
  - 用 framework 自带的 `RuntimeShader` + `RenderEffect.createRuntimeShaderEffect(shader, "content")` 落地，
    不依赖 Compose / COUI，纯 Android API（33+）
- 渲染链路现在是三层：内容 →（提饱和 + 高斯模糊）→（AGSL 折射）→ 胶囊裁切
  - 底板用 `refractionHeight 24dp / amount 24dp`，与原版一致
  - 选中胶囊用 `10dp / 14dp + depthEffect + 色散 0.5`，与原版指示器参数一致
  - 指示器也参与背景采样，所以胶囊内部是「被放大/弯折的内容」，不再是半透明色块
- `setLensEnabled()` / `setRefraction(heightDp, amountDp, depth, chroma)` 可关可调

### 说明
- 折射需要 API 33+；31–32 只有模糊，31 以下回退渐变玻璃，均不会崩

## v1.1.1 — 2026-12-10

### 修复（视觉还原度）
- **液态玻璃改为真实背景采样**：上一版是用分层渐变「画」出来的假玻璃，所以和原版差得远。
  原版那种随内容变色的亮底、透出来的图标色块、被挤亮的边缘，本质都是「背后内容模糊后透出」。
  - 新增 `GlassLiquidNavBar#setBackdropSource(View)`：指定背后要透出的内容容器
  - 绘制时把该容器画进 `RenderNode`，套 `RenderEffect`（饱和度 1.5 + 高斯模糊 18dp），按胶囊形状裁切
  - 滚动时自动重新采样（监听 `OnScrollChanged`），静态时零额外开销
  - `setBlurDp()` / `setBackdropSaturation()` / `setGlassTint()` 可调模糊、鲜艳度、玻璃色
  - API 31 以下或未指定采样源时自动退回渐变玻璃，不会崩
- 指示器（选中胶囊）加强为「凸透镜」观感：外圈柔光 + 2dp 亮边环 + 更强顶面高光 + 底部内阴影
- 选中图标放大 1.08 → 1.16，接近原版的选中放大比例

### Demo
- 内容区抽成 `content` 容器并交给导航栏采样，底部色块会真的透进玻璃里
- Demo 版本 1.2 → 1.3（versionCode 3 → 4）

## v1.1.0 — 2026-12-10

### 新增
- **GlassLiquidNavBar**：液态玻璃导航栏，`GlassNavBar` 的子类，公开 API 完全一致，可原地替换
  - 选中态改为一块连续胶囊浮层，切换时弹性滑动（`OvershootInterpolator`）
  - 支持在导航栏上拖动胶囊跨项跳转：越界带橡皮筋阻尼，松手吸附最近项
  - 双层玻璃：分层底板 + 更亮的小玻璃胶囊，选中图标轻微放大，强调色 ↔ 白色插值过渡
  - 竖排侧栏同样支持，胶囊沿纵向滑动（平板左侧悬浮胶囊规则不变）
  - 新增 `setTranslucency()` / `setDragEnabled()` / `setIndicatorInsetDp()` / `setShadowElevationDp()` / `setHapticEnabled()` / `setSelectedImmediate()`
- **GlassLiquidSurfaceDrawable**：液态玻璃底板 Drawable，`STYLE_SURFACE` 与 `STYLE_INDICATOR` 两种形态
  - 分层：双色渐变底、顶部高光、底部内阴影、渐变描边环、两端镜面收口、顶部细亮线

### 变更
- `GlassNavBar`：内部字段与 `getInner()` / `makeItemParams()` / `updateItemStyle()` / `applyGlassBackground()` 由 `private` 放宽为 `protected`，并新增 `getItemCount()`，便于子类复用（外部行为不变）

### Demo
- **主界面底部导航直接改用 `GlassLiquidNavBar`**：打开 demo 即液态玻璃效果，不需要任何开关或额外页面
- 移除演示用的临时开关页（通透/实心、拖动、圆角切换），液态玻璃作为默认样式
- Demo 版本 1.1 → 1.2（versionCode 2 → 3）

## v1.0 — 2026-10-03

### 修复
- **Demo 导航二页面**："当前版本"和"检查更新"按钮原使用独立 `Gravity.BOTTOM` 固定浮层，不随内容滚动且与底部 `GlassNavBar` 重叠；已移入 `ScrollView` 内容末尾，随页面正常滚动
- **Demo 导航二底部 padding**：从 210dp 改回 112dp（不再需要为固定浮层预留空间）

### Demo 增强
- 导航一：弹窗选择、语言切换、输入框、透明度调节、颜色选择、跳转第二屏
- 导航二：20 组带文案开关 + 版本信息/检查更新
- 导航三：10 组描述行 + 整行开关（仅显示开/关）
- 多语言支持（中/英/俄），语言切换后 `recreate()` 真正重渲染
- 深色弹窗（单选、文本输入）


## v1.0.0 — 2026-09-05

### 新增
- **GlassCapsuleButton**：玻璃拟态胶囊按钮，支持 `setGlassSelected()` 切换选中态
- **GlassRadioButton**：玻璃单选按钮，去掉原生圆圈，兼容 RadioGroup
- **GlassNavBar**：玻璃底部导航栏，支持图标+文字、选中高亮、点击回调
- **GlassButtonDrawable**：五层叠加玻璃效果（半透明填充 + 顶部高光 + 底部内阴影 + 边缘亮线 + 渐变描边）
- **GlassButtonStyle**：样式常量与工具方法
- **Demo App**：密集文字背景可滑动界面，直观展示半透明穿透效果
- **GitHub Actions**：push 自动编译 + 签名，产出可安装 APK

### 特性
- 纯 Java + Android framework 实现，无 androidx、无第三方依赖
- 支持 XML 布局与纯代码两种调用方式
- 半透明填充（未选中 20% / 选中 35%），底部内容可穿透可见
- 选中态：蓝色文字 `#0A84FF` + 2dp 加粗加亮描边
- 按压态：填充轻微提亮
- minSdk 26，compileSdk 34，Java 17

### 来源
- 按钮风格提取自 [RamStatusBar](https://github.com/GJR787878/RamStatusBar) 项目的 MainActivity / ColorSettingsActivity / TimeSettingsActivity
