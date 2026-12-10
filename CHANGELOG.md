# 更新日志

## 未发布

### 文档
- 8 个 README 全部重写为同一结构（定位 / 能力 / 环境要求 / 三种接入方式 / 模块 / 文档 / 用法 / 设计要点 / 演示 / 验证 / 边界 / 许可），并逐语种本地化
- 删除 README 里过时的"组件库未发布到 Maven"说法、`355b98c` 版本警告与重复的参数大表（签名以 `docs/api.md` 为准）
- 新增 `docs/overview.md`（中文）与 `docs/overview.en.md`（English）：定位、上游关系、架构取舍、验证手段、适用边界、后续计划
- `docs/components.md` / `docs/api.md` / `docs/integration.md` 增加总览入口与语言说明
- GitHub 仓库简介、topics、Release 说明改为覆盖整个库（此前简介还停留在"从 RamStatusBar 提取的按钮库"）

### 工程化
- `:liquid-compose` 加 `maven-publish`（`com.github.GJR787878:liquid-compose`，含 sources jar），`:glassbutton` 补 version；此前只有纯 Java 模块能发，主体模块发不出去
- 新增 `tools/consumer-smoke`：独立 Gradle 工程，只用 Maven 坐标依赖已发布 AAR 并编译一段真实调用，验证「别人能不能接」
- 新增 `docs/integration.md`：消费者坐标、minSdk 33 / compileSdk 37 / Kotlin 2.4.10 / `android.useAndroidX` 等硬性要求
- CI 增加 `consumer-smoke` job（publishToMavenLocal → 构建消费者工程）
- `.gitignore` 的 `*/build/` 只匹配一层，改成 `**/build/`（否则 `tools/consumer-smoke/build` 会被误提交）
- 新增 `LICENSE`（Apache-2.0），8 个 README 加 Build / License 徽章
- 新增 `.github/workflows/build.yml`：push / PR 自动 `:sample:assembleRelease`（JDK 17 + android-37 + build-tools 36），产出未签名 APK artifact，并顺带打印公开符号数
- `v1.0.0` tag 从 `8f2f7e9` 移到发布提交，Release 的源码包与附件 APK 对齐

### 浅色模式对比度
- 新增 `GlassTokens.surfaceColor`（深色 `#14FFFFFF` 级别的淡白、浅色 `Color.Black 6%`）与 `GlassTokens.contentSecondaryAlpha`（深色 0.60 / 浅色 0.75）
- 新增 `glassContentSecondary(alpha)`：次要文字改为「主文字色降透明度」，不再直接用 `labelSecondary`（COUI 浅色主题下只有 #737373 左右，12–14sp 压在白底上糊成一片）
- 库内 `LiquidSwitch` / `LiquidGlassCard` / `LiquidGlassRow` / `LiquidSearchField` / `LiquidInlineMessage` / `LiquidNavigationRail` 未选中态全部改用上述语义色
- 修复浅色主题下胶囊 / 开关轨道 / 侧栏选中底 / 底栏无模糊退化底「铺在白页面上等于没有」：`cardBackground` 是半透明白，统一换为 `surfaceColor`
- demo 的 `Capsule` / `DebugChip` / `DebugToggle` 描边改用 `tokens.strokeColor`（浅色下是黑色 10%，此前写死白色 12%，白底不可见）

### 清理
- 删除 `:demo` 模块（7 个文件，上游移植自带的 Compose 演示，与 `:sample` 重复）及其 CI 工作流 `build-demo.yml`
- `Str.kt` 移除 14 个未被引用的文案 key（八语共 112 条字符串）：`sw1`~`sw3`、`opt1`~`opt3`、`opt4i`、`opt5i`、`opt9`、`langname`、`radio1`~`radio3`、`row_on`
- 清理 2 处未使用 import（`LiquidFeedback.Kt` 的 `Column`、`SecondActivity` 的 `Arrangement`）

### 稳定性与工具
- `LiquidNavItem`、`LiquidBadge` 补 `@Immutable`：此前 `List<LiquidNavItem>` 与徽标被 Compose 判为不稳定，接入方每次重组都会重算 `liquidNavLayout`
- `tools/api_surface.py` 补扫 `suspend` 扩展函数，之前漏掉 `smoothScrollTo`（45 → 46 个符号）

### 崩溃修复
- 新增 `ScrollState.smoothScrollTo(target, durationMillis)`：逐帧写 `value` 的平滑滚动，替代 `animateScrollTo`。后者是返回 `Unit` 的 suspend 函数、函数体末尾是返回动画结果的 `animate(...)`，release 下 R8 内联后 `Unit` 转换丢失，恢复协程时抛 `Float cannot be cast to kotlin.Unit`（重按已选 tab 回顶 100% 复现）；侧栏自动滚入视野同步替换
- 所有以 `animateTo` / `snapTo` 结尾的 suspend lambda 显式收尾 `Unit`（同类隐患，防 R8 优化后类型丢失）

### 弹层体验 / 键盘 / 无障碍
- `LiquidBottomSheet` / `LiquidDialog` 增加开合动画（遮罩淡入、弹层上移 120dp、对话框 0.92→1 缩放），关闭先播退场再销毁窗口
- 两个弹层加 `imePadding()`：弹层内输入时不被键盘压住；demo 页面同步加 `imePadding()`，MainActivity 改 `adjustResize`
- 语义补齐：`LiquidCard` / `LiquidListItem` 带 `Role.Button` + `mergeDescendants`，`LiquidSwitch` 改 `toggleable(role = Role.Switch)` 并带按下态，`LiquidSegmented` 每段 `Role.RadioButton` + `selected`

### 导航完整性 / 视觉一致性
- 每个 tab 独立返回栈：demo 新增 `tabDepth`，系统返回与预测返回手势都先退页内栈，切 tab 回来仍在原层
- `LiquidNavigationRail` 全面 RTL：图标、文字、徽标坐标经 `mirror()` 镜像，分隔线与展开按钮按 start/end 换边
- 新增 `LiquidPosture.kt`：`rememberWindowPosture()` 读 `FoldingFeature`，`bottomOcclusion` / `endOcclusion` 让内容避开铰链
- 新增 `LiquidGlassFamily.kt`：`LiquidCard` / `LiquidListItem` / `LiquidSwitch` / `LiquidSegmented` / `LiquidSearchField` / `LiquidTopBar` / `LiquidBottomSheet` / `LiquidDialog`
- `LiquidNavItem` 新增 `selectedIcon`（选中态换图标），`icon` 仍为未选中态
- 侧栏动画 `tween` → `spring`（`motionDampingRatio` / `motionStiffness`），手势中断可自然回弹
- `GlassTokens` 新增 `specularAlpha`（高光强度，浅色 0.35）、`motionDampingRatio`、`motionStiffness`；底栏高光改读 token

### 文档
- `docs/api.md` 补齐玻璃家族 8 个组件、`rememberWindowPosture`、`selectedIcon`、`specularAlpha` / `motionDampingRatio` / `motionStiffness`
- `docs/components.md` 新增「玻璃家族」「折叠屏与 RTL」两节与速查表条目；`AGENTS.md` 公开符号数更新为 45

### `:liquid-compose`（导航功能补齐 + 通用化）
- `LiquidBadge` / `LiquidBadgeView`：Dot / Count / Text 三种徽标，`LiquidBadgeMaxCount`（默认 99）以上显示 `99+`
- `LiquidNavItem` 新增 `badge`、`contentDescription`；侧栏按展开进度在图标右上与文字末尾之间插值并夹在栏宽内
- `LiquidNavigationRail`：项数不限，超出高度栏内滚动，顶部展开按钮固定；新增 `scrollState`、`hapticFeedbackEnabled`，选中项变化自动滚入视野
- `FloatingBottomBar`：轻点 / 拖到新槽都会回调 `onSelected`（支持重按回顶与“更多”复用同一入口）；新增 `hapticFeedbackEnabled`
- 新增 `LiquidOverflow.kt`：`liquidNavLayout` / `LiquidNavSlot` / `LiquidNavLayout`，统一“前 n-1 项 + 更多”的折叠、选中映射与隐藏项来源
- `DampedDragAnimation` 手势改为 touch-slop 定向判定，横向越阈才抢手势，竖向滚动不再被底栏吞掉

### 系统适配（insets / 无障碍 / 宽屏判定）
- `FloatingBottomBar(windowInsets = ...)` 自己避让手势条与键盘；新增 `LiquidBottomBarWindowInsets`、`rememberBottomBarContentPadding()`，页面不再手写底部留白
- 字号放大超过 `LiquidNavLabelMaxFontScale`(1.3) 时导航只留图标：新增 `rememberLiquidNavLabelsVisible()`，侧栏新增 `showLabels`
- `rememberIsWideScreenLayout()` 加入高度与宽高比二次判定（`LiquidWideScreenMinHeight` / `LiquidWideScreenMaxAspectRatio`），横屏手机不再误判成侧栏
- `:sample` 页面顶部接入状态栏 inset；`Glass UI Demo` 首次启动按系统语言自动选择文案（`zh/ru/fr/de/es/pt/hi`，其余英语兜底），悬浮测试面板与数字输入弹窗全部八语化

### 设计 token 与状态组件
- 新增 `GlassTokens`（尺寸 / 动效 / 透明度 / 描边）、`GlassTheme(tokens)`、`LocalGlassTokens`，组件内部不再写死 dp
- 深色 / 浅色两套默认 token（`GlassTokensDark` / `GlassTokensLight`），浅色改用深色描边
- `rememberGlassBlurSupported()`：设备不支持 AGSL 时底栏自动退化为实底 + 描边
- 新增 `LiquidFeedback.kt`：`LiquidGlassButton`（Normal / Disabled / Loading）、`LiquidInlineMessage`（Error / Info / Empty）、`LiquidSnackbar`
- demo：面板新增浅色开关；导航三页加入三态按钮、行内错误 / 空状态、底部提示条（用 `rememberBottomBarContentPadding` 定位）、数字输入框空值 / 越界校验

### 文档
- 新增 `docs/components.md`：按 UI 类型（导航 / 角标 / 溢出 / 按钮三态 / 提示 / token / inset）索引，每条附最小可复制调用
- 新增 `sample/.../ApiSmokeTest.kt`：编译期接口自检，公开组件全部用最少参数调一遍
- 新增 `tools/api_surface.py`：列出 33 个顶层公开符号，可 `--check` 防误删
- README 中英版增加“组件目录”入口，`AGENTS.md` 增加文档索引
- 新增 `docs/api.md`（公共 API、接入端口、反例）与 `AGENTS.md`（仓库约定、构建、不变量、验证清单）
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
