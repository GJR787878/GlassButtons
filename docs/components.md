# 组件目录（按 UI 选项类型）

> 这一份是**按“我要做什么”索引**的。要按符号查签名看 [`api.md`](api.md)，要改库看 [`../AGENTS.md`](../AGENTS.md)，想知道这套东西为什么这么设计看 [`overview.md`](overview.md)。
> 每个条目都给「最小可运行调用」，可以直接抄给 AI 用。
> 语言说明：细节文档目前只有中文，多语言入口在仓库根目录的 8 个 README。

## 0. 需求 → 组件速查

| 我要做的 UI | 用哪个 | 一句话 |
|---|---|---|
| 手机底部导航 | `FloatingBottomBar` + `FloatingBottomBarItem` | 玻璃胶囊底栏，指示器可拖拽 |
| 平板 / 折叠屏左侧导航 | `LiquidNavigationRail` | 可展开侧栏，项数不限、内部滚动 |
| 未读红点 / 数字 / 文字角标 | `LiquidBadge` + `LiquidBadgeView` | Dot / Count(99+) / Text |
| 导航项超过 5 个 | `liquidNavLayout` | 自动折叠成“前 n-1 项 + 更多” |
| 普通按钮 / 禁用 / 加载 | `LiquidGlassButton` | 三态胶囊按钮 |
| 行内错误 / 提示 / 空状态 | `LiquidInlineMessage` | 带左侧色条的提示行 |
| 底部 toast 式提示 | `LiquidSnackbar` | 玻璃胶囊提示条 |
| 换品牌色 / 尺寸 / 动效 | `GlassTheme` + `GlassTokens` | 设计 token 覆盖 |
| 避开手势条 / 键盘 | `rememberBottomBarContentPadding` | 页面底部预留高度 |
| 手机 / 平板自动切换 | `rememberIsWideScreenLayout` | 带高度与宽高比二次判定 |
| 大字号只留图标 | `rememberLiquidNavLabelsVisible` | fontScale > 1.3 时收起文字 |
| 图标选中态要染色/换形 | `LiquidNavItem(selectedIcon = ...)` | 选中换另一个图标，未选中用 `icon` |
| 深/浅两套高光强度 | `GlassTokens.specularAlpha` | 浅色主题默认 0.35 |
| 折叠屏铰链不压内容 | `rememberWindowPosture()` | 取 `bottomOcclusion` / `endOcclusion` |
| RTL 语言 | 无需额外代码 | 底栏 / 侧栏自动镜像 |
| 卡片容器 | `LiquidCard` | 玻璃圆角卡片 |
| 列表行 | `LiquidListItem` | 前导/标题/副标题/尾随 |
| 开关 | `LiquidSwitch` | 带文字的玻璃开关行 |
| 分段选择 | `LiquidSegmented` | 2~4 段胶囊切换 |
| 搜索框 | `LiquidSearchField` | 带前置图标的玻璃输入 |
| 顶部标题栏 | `LiquidTopBar` | 标题 + 副标题 + 右侧动作 |
| 底部弹层 | `LiquidBottomSheet` | 遮罩 + 从底部升起 |
| 对话框 | `LiquidDialog` | 居中玻璃卡 + 遮罩 |

## 1. 导航类

### `FloatingBottomBar`（手机底栏）

```kotlin
val backdrop = rememberLayerBackdrop { drawRect(bg); drawContent() }
FloatingBottomBar(
    selectedIndex = 0,            // 槽位，不是真实下标
    onSelected = { slot -> },
    backdrop = backdrop,
    tabsCount = 3,
) {
    FloatingBottomBarItem(selected = true, onClick = {}) {
        Icon(Icons.Filled.Home, contentDescription = "首页")
        Text("首页", fontSize = 11.sp)
    }
    // …每个槽一个 item，数量必须等于 tabsCount
}
```

- 什么时候用：窗口窄（手机竖屏、横屏手机）。
- 坑：`FloatingBottomBarItem` 不要加 `clickable`；`tabsCount` 必须等于 item 数。

### `LiquidNavigationRail`（平板 / 折叠屏侧栏）

```kotlin
LiquidNavigationRail(
    items = items,               // List<LiquidNavItem>，数量不限
    selectedIndex = selected,    // 真实下标
    onSelected = { select(it) },
    expanded = railExpanded,
    onExpandedChange = { railExpanded = it },
)
```

- 什么时候用：`rememberIsWideScreenLayout()` 为 true。
- 特性：超出可用高度自动栏内滚动，顶部展开按钮固定；选中项变化自动滚入视野。

### `FloatingBottomBarItem`

底栏项的唯一正确写法：`selected` + `onClick` + 内容（`Icon` / 文案 / 徽标）。语义已内置 `Role.Tab`、`selected`、键盘 Enter/Space 激活。

## 2. 角标类

```kotlin
LiquidNavItem(icon = Icons.Filled.Email, label = "信箱", badge = LiquidBadge.Count(12))
LiquidBadgeView(badge = LiquidBadge.Count(120))   // 显示 99+
LiquidBadgeView(badge = LiquidBadge.Dot)
LiquidBadgeView(badge = LiquidBadge.Text("New"))
```

- `Count` 超过 `LiquidBadgeMaxCount`（默认 99）自动 `99+`；`Count(0)` 不特判，要隐藏就传 `null`。
- 侧栏由组件自己渲染徽标；底栏是自定义内容，需要自己把 `LiquidBadgeView` 贴到图标右上角（右 8dp / 上 -8dp，最右项镜像到左侧）。

## 3. 折叠与溢出

```kotlin
val layout = liquidNavLayout(items, maxVisible = 5, moreItem = LiquidNavItem(Icons.Filled.MoreVert, "更多"))
layout.slots            // 底栏按序渲染的槽
layout.slotIndexFor(selected)   // 真实下标 → 槽位；折叠项落到“更多”
layout.hidden           // 被折叠的项，给弹层用
layout.overflow         // 是否发生折叠
```

- 只有超过 `maxVisible` 才折叠；`maxVisible` 最少按 2 处理。
- 选中项在折叠区时，指示器停在“更多”上——这是有意行为，不是 bug。

## 4. 按钮与状态

```kotlin
LiquidGlassButton(text = "保存") { save() }
LiquidGlassButton(text = "不可用", state = LiquidButtonState.Disabled) {}
LiquidGlassButton(text = "提交中", state = LiquidButtonState.Loading) {}
```

- `Loading` 只负责“转圈 + 吞点击”，**何时结束由调用方决定**（接网络时绑定 `uiState.loading`），不要当常驻样式摆着。
- `Disabled` 置灰且不响应点击，仍保留读屏描述。

## 5. 提示与反馈

```kotlin
LiquidInlineMessage(text = "出错了，请重试", tone = LiquidMessageTone.Error)
LiquidInlineMessage(text = "已切换到离线模式", tone = LiquidMessageTone.Info)
LiquidInlineMessage(text = "暂无数据", tone = LiquidMessageTone.Empty)

LiquidSnackbar(
    message = snackbar,
    modifier = Modifier.align(Alignment.BottomCenter)
        .padding(bottom = rememberBottomBarContentPadding()),
)
```

- 三档语气：错误（红）/ 提示（主色）/ 空状态（淡）。空状态建议配合图标或插画使用。
- `LiquidSnackbar` 不管定位，位置交给调用方；配合 `rememberBottomBarContentPadding()` 才能落在底栏上方。

## 6. 主题与尺寸

```kotlin
GlassTheme {                                  // 按明暗自动选深浅 token
    App()
}
GlassTheme(tokens = GlassTokensDark.copy(itemHeight = 72.dp, strokeColor = Color.White.copy(alpha = 0.24f))) {
    App()
}
```

| token | 作用 |
|---|---|
| `itemHeight` | 导航项高度（底栏 / 侧栏共用） |
| `barInnerPadding` / `barItemSpacing` | 底栏内部留白与项间距 |
| `railCollapsedWidth` / `railExpandedWidth` | 侧栏收起 / 展开宽 |
| `railAnimationMillis` | 展开收起时长 |
| `containerAlpha` | 玻璃填充透明度（无模糊时不生效） |
| `strokeColor` / `dividerColor` | 描边与分隔线 |
| `indicatorShadowRadius` / `indicatorShadowAlpha` | 指示器阴影 |
| `cornerRadius` | 圆角 |

- 深浅两套默认值：`GlassTokensDark` / `GlassTokensLight`。
- `rememberGlassBlurSupported()` 为 false 时底栏自动退化为实底 + 描边。

## 7. 自适应与 inset

```kotlin
val wide = rememberIsWideScreenLayout()     // 宽度≥600 且（高度≥480 或 宽高比<1.6）
val bottom = rememberBottomBarContentPadding()
LiquidNavigationRail(showLabels = rememberLiquidNavLabelsVisible(), ...)
```

- 页面底部别写死高度，统一用 `rememberBottomBarContentPadding()`。
- 需要键盘也避让时：`FloatingBottomBar(windowInsets = LiquidBottomBarWindowInsets)`。

## 8. 玻璃家族（内容容器）

统一用 `scheme.backgroundElevated` 作不透明底 + `tokens.strokeColor` 描边，深浅模式下都不会出现“纯白块”。

```kotlin
LiquidCard { Text("卡片内容") }

LiquidListItem(
    title = "通知",
    subtitle = "每天 9:00",
    leading = { Icon(Icons.Filled.Star, null) },
    trailing = { Text("›") },
    onClick = {},
)

var on by remember { mutableStateOf(true) }
LiquidSwitch(label = "触觉反馈", checked = on, onCheckedChange = { on = it })

LiquidSegmented(
    options = listOf("普通", "禁用", "加载中"),
    selectedIndex = i,
    onSelected = { i = it },
)

LiquidSearchField(query = q, onQueryChange = { q = it }, placeholder = "搜索")

LiquidTopBar(title = "设置", subtitle = "3 项", actions = { Icon(Icons.Filled.Settings, null) })

LiquidBottomSheet(visible = v, onDismiss = { v = false }, title = "选择") { /* 内容 */ }
LiquidDialog(visible = d, onDismiss = { d = false }, title = "确认") { /* 内容 */ }
```

- 八个组件都只吃 `modifier` + 内容参数，不依赖宿主页面结构，可单独塞进任何 `Column`。
- 弹层自带开合动画与焦点隔离；有 `onClick` 的卡片 / 列表项带 `Role.Button`，开关是 `Role.Switch`，分段是 `Role.RadioButton`，读屏可直接操作。
- 弹层类用 `visible` 驱动，遮罩点击回调 `onDismiss`，无模糊设备自动退化为实底。

## 9. 折叠屏与 RTL

```kotlin
val posture = rememberWindowPosture()
Column(modifier = Modifier.padding(bottom = posture.bottomOcclusion)) { /* … */ }
Row(modifier = Modifier.padding(end = posture.endOcclusion)) { /* … */ }
```

- 横折（上下两屏）取 `bottomOcclusion`，竖折（左右两屏）取 `endOcclusion`，非折叠设备返回 `0.dp`。
- RTL 不需要任何开关：底栏 item 顺序、侧栏图标/文字/徽标、分隔线位置全部按 `LocalLayoutDirection` 镜像。
- 自定义 `CompositionLocalProvider(LocalLayoutDirection provides Rtl)` 即可预览。

## 10. 调用自检

`sample/src/main/java/com/gjr/sample/ApiSmokeTest.kt` 用最少参数把每个公开组件都调了一遍（只编译不运行）。
改了公开签名先跑 `./gradlew :sample:compileReleaseKotlin`，这个文件会第一时间报错。
