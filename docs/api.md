# GlassButtons 公共 API 参考（AI 可读版）

> 目标读者：要接入这套导航组件的 App，或要改库的 AI Agent。
> 这里只写**公开符号、参数语义、必须遵守的约定**。实现细节看源码 KDoc。
> 模块坐标：`:liquid-compose`（组件库）/ `:sample`（Glass UI Demo）。发布坐标与宿主最低要求见 [`integration.md`](integration.md)。
> 语言说明：本文档为中文；多语言入口见仓库根目录的 8 个 README，设计取舍见 [`overview.md`](overview.md)。

## 0. 一屏速览（接入只需要这 6 步）

```kotlin
// 1) 背景源：整页内容要能被玻璃采样
val backdrop = rememberLayerBackdrop { drawRect(background); drawContent() }

// 2) 导航数据：一项 = 图标 + 文案 + 可选徽标
val items = listOf(
    LiquidNavItem(icon = Icons.Filled.Home, label = "首页", badge = LiquidBadge.Count(3)),
    LiquidNavItem(icon = Icons.Filled.Settings, label = "设置"),
)

// 3) 按窗口宽度二选一：宽屏用侧栏，竖屏用底栏
if (rememberIsWideScreenLayout()) {
    LiquidNavigationRail(items, selectedIndex, onSelected, expanded, onExpandedChange)
} else {
    // 4) 溢出交给库：超过 maxVisible 自动补「更多」槽
    val layout = liquidNavLayout(items, maxVisible = 5, moreItem = moreItem)
    FloatingBottomBar(
        selectedIndex = layout.slotIndexFor(selected),
        onSelected = { slot -> if (layout.slots[slot].isMore) openSheet() else select(layout.slots[slot].index) },
        backdrop = backdrop,
        tabsCount = layout.slots.size,
    ) {
        // 5) 每个槽画一个 item；徽标自己贴图标右上角
        layout.slots.forEachIndexed { i, slot ->
            FloatingBottomBarItem(selected = i == layout.slotIndexFor(selected), onClick = { /* 同上 */ }) {
                // 图标 + LiquidBadgeView(slot.item.badge) + 文案
            }
        }
    }
    // 6) 折叠项列表 = layout.hidden，点哪项就用 slot.index 回到真实下标
}
```

## 1. 数据模型

### `LiquidNavItem`
```kotlin
data class LiquidNavItem(
    val icon: ImageVector,
    val label: String,
    val badge: LiquidBadge? = null,
    val contentDescription: String? = null,
)
```
- `label` 是导航项文字；`contentDescription` 给读屏用，缺省回落到 `label` 是**调用方**的责任，不是库的。
- 侧栏会自己渲染 `badge`；底栏是自定义内容，需要调用方把 `LiquidBadgeView(badge)` 叠在图标上。

- `selectedIcon`：选中态换用的 filled 图标；不传则一直用 `icon`。**该参数插在 `icon` 之后、`label` 之前，位置参数会错位，请一律用具名参数。**
### `LiquidBadge`
```kotlin
sealed interface LiquidBadge {
    data object Dot : LiquidBadge                    // 红点
    data class Count(val value: Int) : LiquidBadge   // 数字，> LiquidBadgeMaxCount 显示 "99+"
    data class Text(val value: String) : LiquidBadge // 短文本，例如 "New"
}
const val LiquidBadgeMaxCount = 99
val LiquidBadgeColor = Color(0xFFFF3B30)
```
约定：`Count(0)` 不做特判，要隐藏就传 `null`。

### `LiquidNavSlot` / `LiquidNavLayout`
```kotlin
data class LiquidNavSlot(val item: LiquidNavItem, val index: Int, val isMore: Boolean = false)

class LiquidNavLayout(
    val slots: List<LiquidNavSlot>,   // 底栏按顺序渲染的槽
    val maxVisible: Int,              // 计算用的上限（含「更多」槽）
    val overflow: Boolean,
    val hidden: List<LiquidNavSlot>,  // 被折叠的项，index 是原始下标
) {
    fun slotIndexFor(realIndex: Int): Int  // 选中项 → 槽位；折叠项映射到「更多」槽
    val moreSlotIndex: Int                 // 没折叠时为 -1
}
const val MORE_INDEX = -1                  // 「更多」槽的占位下标
```

### `liquidNavLayout(items, maxVisible, moreItem)`
- `items.size <= maxVisible`：全部直出，`overflow = false`，`hidden` 为空。
- 否则：前 `maxVisible - 1` 项直出，末尾补「更多」槽，其余进 `hidden`。
- `maxVisible` 至少按 2 处理（1 项 + 更多）。
- **这是唯一推荐的做法**：不要在 App 里手算 `take(n-1) + drop(n-1)`，否则选中态、徽标、弹层会三处各算一遍并对不上。

## 2. 容器组件

### `FloatingBottomBar`
```kotlin
@Composable
fun FloatingBottomBar(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    hapticFeedbackEnabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
)
```
- `selectedIndex` 是**槽位**，不是真实下标；已折叠时传 `layout.slotIndexFor(realIndex)`。
- `onSelected` 每次轻点 / 拖到新槽都会回调（同一槽也回调，供“重按回顶”用）。
- `tabsCount` 必须等于 `content` 里声明的 item 数，变号会重建手势层。
- `hapticFeedbackEnabled` 打开时，每次选中由组件内部触发一次 `LongPress` 触觉，调用方不要重复震。
- 玻璃效果依赖 `backdrop`：把页面内容画进 `rememberLayerBackdrop` 再传进来。

### `RowScope.FloatingBottomBarItem`
```kotlin
@Composable
fun RowScope.FloatingBottomBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
)
```
- 只有语义点击，没有 `clickable`：真正的轻点由容器的拖拽手势统一识别，**不要**再叠 `clickable`，否则会双触发。
- 内容建议 `Column{ Icon + 文案 }`，图标 22dp、文字 11sp/14sp 行高。

### `LiquidNavigationRail`
```kotlin
@Composable
fun LiquidNavigationRail(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    hapticFeedbackEnabled: Boolean = true,
    collapsedWidth: Dp = 78.dp,
    expandedWidth: Dp = 178.dp,
    itemHeight: Dp = 64.dp,
    animationDurationMillis: Int = 280,
    showDivider: Boolean = true,
)
```
- 项数不限：超出可用高度时栏内可上下滚动，顶部展开按钮固定不滚。
- `selectedIndex` 是**真实下标**（侧栏不做折叠）。
- 选中项变化会自动滚进视野；`scrollState` 可外部持有，用于额外控制。

## 3. 设计 token 与主题

```kotlin
@Immutable data class GlassTokens(
    itemHeight: Dp = 64.dp, barInnerPadding: Dp = 8.dp, barItemSpacing: Dp = 4.dp,
    railCollapsedWidth: Dp = 78.dp, railExpandedWidth: Dp = 178.dp,
    railAnimationMillis: Int = 280, containerAlpha: Float = 0.4f,
    strokeColor: Color, dividerColor: Color,
    indicatorShadowRadius: Dp = 10.dp, indicatorShadowAlpha: Float = 0.35f,
    cornerRadius: Dp = 28.dp,
    specularAlpha: Float = 0.75f,          // 指示器高光强度，浅色主题 Default 0.35
    motionDampingRatio: Float = 0.9f,      // 侧栏 spring 阻尼
    motionStiffness: Float = 500f,         // 侧栏 spring 刚度
)
val GlassTokensDark / GlassTokensLight : GlassTokens
val LocalGlassTokens: ProvidableCompositionLocal<GlassTokens>

@Composable fun GlassTheme(tokens: GlassTokens? = null, content: @Composable () -> Unit)
@Composable fun rememberGlassBlurSupported(): Boolean
```

- 组件内部只从 `LocalGlassTokens` 取值，不写死 dp；换品牌/圆角/时长只需 `GlassTheme(tokens = GlassTokensDark.copy(...))`。
- `GlassTheme()` 不传 tokens 时按 `COUITheme.colorScheme.isDark` 自动选深/浅两套默认值（浅色用深色描边、更高不透明度，白底才看得见边界）。
- `rememberGlassBlurSupported()` 为 false 时，底栏自动退化为「实底 + 描边」，不会出现关掉模糊后一片透明看不清；`isBlurEnabled=false` 走同一分支。

## 4. 状态与反馈

```kotlin
enum class LiquidButtonState { Normal, Disabled, Loading }
enum class LiquidMessageTone { Error, Info, Empty }

@Composable fun LiquidGlassButton(text: String, modifier: Modifier = Modifier,
                                  state: LiquidButtonState = LiquidButtonState.Normal, onClick: () -> Unit)
@Composable fun LiquidInlineMessage(text: String, modifier: Modifier = Modifier,
                                    tone: LiquidMessageTone = LiquidMessageTone.Info)
@Composable fun LiquidSnackbar(message: String?, modifier: Modifier = Modifier)
```

- `Disabled` 置灰且不触发点击；`Loading` 左侧转圈并吞掉点击，避免重复提交。
- `LiquidSnackbar` 不带定位：调用方用 `Modifier.align(BottomCenter).padding(bottom = rememberBottomBarContentPadding())` 放置，就能稳落在底栏上方。
- 输入校验建议：空值 / 越界各自给一条 `LiquidInlineMessage(Error)`，确认按钮跟 `error == null` 联动置灰。

## 4A. 玻璃家族（内容容器）

统一「`scheme.backgroundElevated` 不透明底 + `tokens.strokeColor` 描边 + `tokens.cornerRadius` 圆角」，
可点组件带按下态（`interactionSource` + 8% 高亮，不依赖宿主主题是否提供 ripple）。

```kotlin
@Composable fun LiquidCard(modifier: Modifier = Modifier, contentPadding: PaddingValues = ..., onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit)
@Composable fun LiquidListItem(title: String, modifier: Modifier = Modifier, subtitle: String? = null,
                               leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
                               onClick: (() -> Unit)? = null)
@Composable fun LiquidSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
                             modifier: Modifier = Modifier, enabled: Boolean = true)
@Composable fun LiquidSegmented(options: List<String>, selectedIndex: Int, onSelected: (Int) -> Unit, modifier: Modifier = Modifier)
@Composable fun LiquidSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier,
                                  placeholder: String = "", leading: (@Composable () -> Unit)? = null)
@Composable fun LiquidTopBar(title: String, modifier: Modifier = Modifier, subtitle: String? = null,
                             actions: (@Composable RowScope.() -> Unit)? = null)
@Composable fun LiquidBottomSheet(visible: Boolean, onDismiss: () -> Unit, title: String? = null,
                                  modifier: Modifier = Modifier, maxWidth: Dp = 640.dp, content: @Composable ColumnScope.() -> Unit)
@Composable fun LiquidDialog(visible: Boolean, onDismiss: () -> Unit, title: String,
                             modifier: Modifier = Modifier, maxWidth: Dp = 420.dp, content: @Composable ColumnScope.() -> Unit)
```

- `LiquidBottomSheet` / `LiquidDialog` 自己开全屏窗口层（`usePlatformDefaultWidth = false`），
  遮罩铺满、弹层贴底 / 居中，**塞进任何 `Column` 都不会被父布局挤到屏幕中间**；点遮罩 = `onDismiss`。
- 弹层内容过高时自己套 `verticalScroll`（组件不内置滚动），底部弹层已自带 `navigationBarsPadding()` 与 `imePadding()`。
- 打开 / 关闭都有动画：遮罩 0→45% 淡入、底部弹层上移 120dp（spring 0.85/520），对话框 scale 0.92→1；关闭时先播 140~160ms 退场再销毁窗口。
- 焦点隔离由独立 Dialog 窗口天然保证，TalkBack 不会跑到后面的页面。
- `LiquidCard` / `LiquidListItem` 有 `onClick` 时带 `Role.Button` 并 `mergeDescendants`（读屏整行一句）；`LiquidSwitch` 用 `toggleable(role = Role.Switch)`；`LiquidSegmented` 每段 `Role.RadioButton` + `selected`。

## 4B. 折叠屏与姿态

```kotlin
@Immutable data class LiquidWindowPosture(isSeparatingHinge: Boolean, isVerticalHinge: Boolean,
                                          start: Dp, thickness: Dp)
@Composable fun rememberWindowPosture(): LiquidWindowPosture
val LiquidWindowPosture.bottomOcclusion: Dp   // 横折（上下两屏）= thickness，否则 0
val LiquidWindowPosture.endOcclusion: Dp      // 竖折（左右两屏）= thickness，否则 0

Column(Modifier.padding(bottom = posture.bottomOcclusion)) { ... }
Row(Modifier.padding(end = posture.endOcclusion)) { ... }
```

- 非折叠设备、或折叠屏完全展开/合上（`isSeparatingHinge = false`）都返回 `0.dp`，不需要额外判断。
- 用 `WindowInfoTracker` 取 `FoldingFeature.bounds`，不依赖 `DisplayManager`。

## 4C. 滚动工具

```kotlin
suspend fun ScrollState.smoothScrollTo(target: Int, durationMillis: Long = 240L)
```

- 逐帧写 `ScrollState.value`（ease-out quad），替代 `ScrollState.animateScrollTo`。
- **不要用 `animateScrollTo`**：它是返回 `Unit` 的 suspend 函数，函数体末尾却是返回动画结果的 `animate(...)`；release 下 R8 内联后 `Unit` 转换丢失，恢复协程时抛 `ClassCastException: Float cannot be cast to kotlin.Unit`（本项目实测，重按已选 tab 回顶 100% 复现）。

## 5. 环境、inset 与无障碍

```kotlin
val LiquidBottomBarWindowInsets: WindowInsets      // @Composable get()，navigationBars ∪ ime
@Composable fun rememberBottomBarContentPadding(
    barHeight: Dp = 64.dp,
    bottomMargin: Dp = 16.dp,
    extraGap: Dp = 8.dp,
    windowInsets: WindowInsets = LiquidBottomBarWindowInsets,
): Dp

@Composable fun rememberIsWideScreenLayout(
    minWidth: Dp = LiquidWideScreenMinWidth,        // 600dp
    minHeight: Dp = LiquidWideScreenMinHeight,      // 480dp
    maxAspectRatio: Float = LiquidWideScreenMaxAspectRatio, // 1.6
): Boolean

@Composable fun rememberLiquidNavLabelsVisible(): Boolean  // fontScale <= 1.3
```

- 底栏自己避让 `windowInsets`（默认手势条），页面底部用 `rememberBottomBarContentPadding()` 预留，**不要写死 dp**。
- 宽屏判定是「宽度达标 **且**（高度 ≥480dp 或 宽高比 <1.6）」：横屏手机（约 800×360dp）应继续用底栏；折叠屏展开由 `FoldingFeature` 单独命中。
- 字号放大到 1.3 倍以上时建议只留图标：侧栏读 `showLabels`（默认取 `rememberLiquidNavLabelsVisible()`），底栏由调用方决定是否画 label。
- 侧栏与底栏的 item 都带 `Role.Tab` + `selected` 语义；`contentDescription` 缺省时回落到 `label`。

## 6. 环境与工具

```kotlin
@Composable fun rememberBottomBarItemWidth(tabsCount: Int, outerHorizontalPadding: Dp = 20.dp,
                                           innerHorizontalPadding: Dp = 8.dp, minWidth: Dp = 48.dp): Dp
const val LiquidWideScreenMinWidth: Dp = 600.dp
@Composable fun LiquidBadgeView(badge: LiquidBadge, modifier: Modifier = Modifier)
```

## 6A. 接入端口清单（扩展点一览）

| 想做的事 | 用哪个口 |
|---|---|
| 挂未读红点 / 数字 | `LiquidNavItem.badge`（侧栏自动渲染；底栏用 `LiquidBadgeView` 自己叠） |
| 改 `99+` 阈值 | `LiquidBadgeMaxCount` |
| 项太多要折叠 | `liquidNavLayout(items, maxVisible, moreItem)` + `layout.hidden` |
| 点“更多”后弹什么 | `LiquidNavSlot.isMore` 为 true 时自己弹层，条目取 `layout.hidden` |
| 当前选中项落在哪个槽 | `layout.slotIndexFor(realIndex)` |
| 重按已选回顶 | `onSelected` 同值也会回调，在回调里判等即可 |
| 关掉触觉 | `hapticFeedbackEnabled = false` |
| 侧栏滚动控制 / 切页入视野 | `LiquidNavigationRail(scrollState = ...)` |
| 深色 / 品牌色 | `COUITheme.colorScheme`，组件内部统一取它 |
| 避开手势条 / 键盘 | `FloatingBottomBar(windowInsets = LiquidBottomBarWindowInsets)` + `rememberBottomBarContentPadding()` |
| 大字号只留图标 | `rememberLiquidNavLabelsVisible()` / `LiquidNavigationRail(showLabels = ...)` |
| 卡片 / 列表 / 开关 / 分段 / 搜索 / 顶栏 | `LiquidCard` / `LiquidListItem` / `LiquidSwitch` / `LiquidSegmented` / `LiquidSearchField` / `LiquidTopBar` |
| 底部弹层 / 对话框 | `LiquidBottomSheet` / `LiquidDialog`（全屏窗口层，自动贴底/居中） |
| 折叠屏铰链避让 | `rememberWindowPosture()` + `bottomOcclusion` / `endOcclusion` |
| 选中换图标 | `LiquidNavItem(icon = ..., selectedIcon = ...)` |
| 横屏手机不切侧栏 | `rememberIsWideScreenLayout(minHeight = 480.dp, maxAspectRatio = 1.6f)` |

## 7. 反例（踩过的坑）

1. **不要**给 `FloatingBottomBarItem` 加 `clickable`：容器的 `DampedDragAnimation` 已经接管轻点，叠加会双触发并抢走横向拖拽。
2. **不要**用「整块内容 `TopEnd`」贴徽标：会压住文字；正确做法是徽标只贴图标框，右 8dp / 上 -8dp，最右一项镜像到左侧。
3. **不要**在 `pointerInput(Unit)` 里捕获窗口尺寸：窗口变宽后闭包里的 `maxWidth` 不会更新，拖动会被锁在旧边界；key 要带上尺寸。
4. **不要**自己做 `take(n-1)`：折叠槽、选中映射、弹层条目必须共用同一个 `LiquidNavLayout`。
5. **不要**期望底栏在 `tabsCount` 变化时保留手势状态：库内部按 `tabsCount` 重建，App 侧要保持 `tabsCount == content.size`。
6. **不要**把页面底部留白写死（如 132dp）：开 edge-to-edge 后手势条会压住胶囊，用 `rememberBottomBarContentPadding()`。
7. **不要**只按宽度切侧栏：横屏手机宽度也 ≥600dp，必须带上高度/宽高比二次判定。
