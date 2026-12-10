package com.gjr.sample

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.gjr.liquid.component.FloatingBottomBar
import com.gjr.liquid.component.FloatingBottomBarItem
import com.gjr.liquid.component.LiquidBadge
import com.gjr.liquid.component.LiquidBadgeColor
import com.gjr.liquid.component.LiquidBottomSheet
import com.gjr.liquid.component.LiquidCard
import com.gjr.liquid.component.LiquidDialog
import com.gjr.liquid.component.LiquidListItem
import com.gjr.liquid.component.LiquidSearchField
import com.gjr.liquid.component.LiquidSegmented
import com.gjr.liquid.component.LiquidSwitch
import com.gjr.liquid.component.LiquidTopBar
import com.gjr.liquid.component.rememberWindowPosture
import com.gjr.liquid.component.smoothScrollTo
import com.gjr.liquid.component.bottomOcclusion
import com.gjr.liquid.component.endOcclusion
import com.gjr.liquid.component.LiquidBadgeView
import com.gjr.liquid.component.LiquidBottomBarWindowInsets
import com.gjr.liquid.component.LiquidNavItem
import com.gjr.liquid.component.LiquidNavSlot
import com.gjr.liquid.component.liquidNavLayout
import com.gjr.liquid.component.LiquidNavigationRail
import com.gjr.liquid.component.rememberBottomBarContentPadding
import com.gjr.liquid.component.rememberBottomBarItemWidth
import com.gjr.liquid.component.rememberIsWideScreenLayout
import com.gjr.liquid.component.rememberLiquidNavLabelsVisible
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalContentColor as CouiContentColor
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme
import com.gjr.liquid.component.GlassTheme
import com.gjr.liquid.component.LiquidButtonState
import com.gjr.liquid.component.LocalGlassTokens
import com.gjr.liquid.component.glassContentSecondary
import com.gjr.liquid.component.LiquidGlassButton
import com.gjr.liquid.component.LiquidInlineMessage
import com.gjr.liquid.component.LiquidMessageTone
import com.gjr.liquid.component.LiquidSnackbar
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** 从零写的示例：只用 :liquid-compose 的公开 API 组装导航。 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 上次若崩过，直接把堆栈摆到屏幕上（没有 logcat 的场景也能定位）
        val lastCrash = CrashCatcher.read(this)
        setContent {
            if (lastCrash != null) {
                CrashReportScreen(
                    text = lastCrash,
                    onClose = {
                        CrashCatcher.clear(this)
                        recreate()
                    },
                )
                return@setContent
            }
            var light by remember { mutableStateOf(false) }
            var rtl by remember { mutableStateOf(false) }
            COUITheme(colors = if (light) lightColorScheme() else darkColorScheme()) {
                // 玻璃 token 跟着明暗自动切换，深浅两套默认值都在库里
                GlassTheme {
                    // RTL 预览：真实环境由系统语言决定，这里给个开关方便验收镜像
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides
                            if (rtl) androidx.compose.ui.unit.LayoutDirection.Rtl
                            else androidx.compose.ui.unit.LayoutDirection.Ltr,
                    ) {
                        App(
                            lightTheme = light,
                            onLightThemeChange = { light = !light },
                            rtlPreview = rtl,
                            onRtlPreviewChange = { rtl = !rtl },
                        )
                    }
                }
            }
        }
    }
}

private data class TabItem(val icon: ImageVector, val titleKey: String)

private enum class BadgeMode { NONE, DOT, COUNT, TEXT }

private const val PREFS = "sample_prefs"
private const val MAX_VISIBLE_TABS = 5

private val ALL_TABS = listOf(
    TabItem(Icons.Filled.Home, "nav1"),
    TabItem(Icons.Filled.Star, "nav2"),
    TabItem(Icons.Filled.Settings, "nav3"),
    TabItem(Icons.Filled.Search, "nav4"),
    TabItem(Icons.Filled.Person, "nav5"),
    TabItem(Icons.Filled.Notifications, "nav6"),
    TabItem(Icons.Filled.Favorite, "nav7"),
    TabItem(Icons.Filled.Email, "nav8"),
)

private val MORE_TAB = TabItem(Icons.Filled.MoreVert, "more")

/** demo 只准备了 8 套图标，超出后循环复用；文案用 `navN` 模板拼数字。 */
private const val TAB_COUNT_MIN = 3
private const val TAB_COUNT_MAX = 99

private fun tabAt(index: Int): TabItem =
    if (index < ALL_TABS.size) ALL_TABS[index]
    else ALL_TABS[index % ALL_TABS.size].copy(titleKey = "navN")

/** 第 index（0 基）个导航项的显示名，兼容 8 项以内与 9 项以上。 */
private fun tabLabel(context: android.content.Context, index: Int): String =
    if (index < ALL_TABS.size) Str.t(context, "nav${index + 1}")
    else Str.tf(context, "navN", index + 1)

@Composable
private fun App(
    lightTheme: Boolean = false,
    onLightThemeChange: () -> Unit = {},
    rtlPreview: Boolean = false,
    onRtlPreviewChange: () -> Unit = {},
) {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var tabCount by remember { mutableIntStateOf(3) }
    var selected by remember { mutableIntStateOf(0) }
    var railExpanded by rememberSaveable { mutableStateOf(false) }

    // 浮窗测试状态
    var badgeMode by remember { mutableStateOf(BadgeMode.NONE) }
    var badgeCount by remember { mutableIntStateOf(5) }
    var badgeTarget by remember { mutableIntStateOf(0) }
    var badgeAll by remember { mutableStateOf(false) }
    var hapticEnabled by remember { mutableStateOf(true) }
    var showMoreSheet by remember { mutableStateOf(false) }
    // 每个 tab 独立页内栈：只记深度，够 demo 验收“切 tab 回来还在原层 / 返回先退栈”
    val tabDepth = remember { androidx.compose.runtime.mutableStateMapOf<Int, Int>() }
    val depth = tabDepth[selected] ?: 0
    var snackbar by remember { mutableStateOf<String?>(null) }

    // 每个 tab 独立滚动位置；切页保留，重按已选 tab 回顶。
    val scrollStates = remember { mutableMapOf<Int, ScrollState>() }
    val currentScroll = scrollStates.getOrPut(selected) { ScrollState(0) }

    val allTabs = List(tabCount) { tabAt(it) }

    val badgeStyle = when (badgeMode) {
        BadgeMode.NONE -> null
        BadgeMode.DOT -> LiquidBadge.Dot
        BadgeMode.COUNT -> LiquidBadge.Count(badgeCount)
        BadgeMode.TEXT -> LiquidBadge.Text("New")
    }

    fun badgeFor(index: Int): LiquidBadge? =
        if (badgeAll || index == badgeTarget.coerceIn(0, (tabCount - 1).coerceAtLeast(0))) badgeStyle else null

    fun bumpHaptic() {
        if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // 导航项模型只建一次：底栏、侧栏、更多弹层共用同一份，避免三处各拼一遍文案 / 徽标
    val navItems = allTabs.mapIndexed { index, tab ->
        val label = tabLabel(context, index)
        LiquidNavItem(
            icon = tab.icon,
            label = label,
            badge = badgeFor(index),
            contentDescription = label,
        )
    }
    // 溢出映射交给库：底栏最多 5 个槽（4 项 + 更多），侧栏直接铺全部
    val barLayout = liquidNavLayout(
        items = navItems,
        maxVisible = MAX_VISIBLE_TABS,
        moreItem = LiquidNavItem(
            icon = MORE_TAB.icon,
            label = Str.t(context, "more"),
            contentDescription = Str.t(context, "more"),
        ),
    )

    fun selectTab(index: Int) {
        if (index == selected) {
            // 重按已选 tab：滚回顶部；清空该 tab 的返回栈（demo 目前无页内压栈，保留钩子）
            scope.launch { scrollStates[selected]?.smoothScrollTo(0) }
        } else {
            selected = index
        }
    }

    // 触觉由组件内部按 hapticFeedbackEnabled 触发，这里只处理选中 / 弹层
    fun onNavSelected(slotIndex: Int) {
        val slot = barLayout.slots.getOrNull(slotIndex) ?: return
        if (slot.isMore) showMoreSheet = true else selectTab(slot.index)
    }

    fun setCount(count: Int) {
        tabCount = count.coerceIn(TAB_COUNT_MIN, TAB_COUNT_MAX)
        if (selected > count - 1) selected = count - 1
    }

    val visibleSelected = barLayout.slotIndexFor(selected)

    androidx.activity.compose.BackHandler(enabled = depth > 0) {
        tabDepth[selected] = (depth - 1).coerceAtLeast(0)
    }
    // 无条件注册（用 enabled 控制是否接管），避免条件调用导致回调反复增删
    androidx.activity.compose.PredictiveBackHandler(enabled = depth > 0) { progress ->
        val tab = selected
        progress.collect { }
        tabDepth[tab] = ((tabDepth[tab] ?: 0) - 1).coerceAtLeast(0)
    }

    LaunchedEffect(snackbar) {
        if (snackbar != null) {
            kotlinx.coroutines.delay(2000)
            snackbar = null
        }
    }

    val wide = rememberIsWideScreenLayout()
    val posture = rememberWindowPosture()
    val labelsVisible = rememberLiquidNavLabelsVisible()
    // 页面底部预留：底栏本体 + 外边距 + 系统手势条/键盘 inset，换掉原来的固定 132dp
    val contentBottomPadding = rememberBottomBarContentPadding()
    val backdrop = rememberLayerBackdrop {
        drawRect(scheme.background)
        drawContent()
    }

    Box(modifier = Modifier.fillMaxSize().background(scheme.background)) {
        if (wide) {
            // 宽屏：侧栏不做「更多」折叠，全部项直出，项数不设上限，超出高度由栏内滚动承接。
            Row(modifier = Modifier.fillMaxSize().background(scheme.background)) {
                LiquidNavigationRail(
                    items = navItems,
                    selectedIndex = selected,
                    onSelected = { selectTab(it) },
                    expanded = railExpanded,
                    onExpandedChange = { railExpanded = it },
                    hapticFeedbackEnabled = hapticEnabled,
                )
                PageHost(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    selected = selected,
                    tabCount = tabCount,
                    onTabCountChange = { setCount(it) },
                    scrollState = currentScroll,
                    bottomPadding = 32.dp + posture.bottomOcclusion,
                    onShowSnackbar = { snackbar = it },
                    depth = depth,
                    onPush = { tabDepth[selected] = depth + 1 },
                    onPop = { tabDepth[selected] = (depth - 1).coerceAtLeast(0) },
                    endPadding = posture.endOcclusion,
                )
            }
        } else {
            val itemWidth = rememberBottomBarItemWidth(tabsCount = barLayout.slots.size)
            Box(modifier = Modifier.fillMaxSize().background(scheme.background)) {
                PageHost(
                    modifier = Modifier.fillMaxSize().layerBackdrop(backdrop),
                    selected = selected,
                    tabCount = tabCount,
                    onTabCountChange = { setCount(it) },
                    scrollState = currentScroll,
                    bottomPadding = contentBottomPadding + posture.bottomOcclusion,
                    onShowSnackbar = { snackbar = it },
                    depth = depth,
                    onPush = { tabDepth[selected] = depth + 1 },
                    onPop = { tabDepth[selected] = (depth - 1).coerceAtLeast(0) },
                    endPadding = posture.endOcclusion,
                )

                FloatingBottomBar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp)
                        .padding(bottom = 16.dp),
                    selectedIndex = visibleSelected,
                    onSelected = { onNavSelected(it) },
                    backdrop = backdrop,
                    tabsCount = barLayout.slots.size,
                    isBlurEnabled = true,
                    hapticFeedbackEnabled = hapticEnabled,
                    windowInsets = LiquidBottomBarWindowInsets,
                ) {
                    barLayout.slots.forEachIndexed { slotIndex, slot ->
                        val label = slot.item.label
                        val badge = slot.item.badge
                        FloatingBottomBarItem(
                            modifier = Modifier.defaultMinSize(minWidth = itemWidth),
                            selected = slotIndex == visibleSelected,
                            onClick = { onNavSelected(slotIndex) },
                        ) {
                            val color = CouiContentColor.current
                            val isLastSlot = slotIndex == barLayout.slots.lastIndex
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // 徽标只贴着图标，不再跟着整块内容右对齐：往上、往图标外侧挪一点，
                                // 靠最右一项时镜像到左边，避免越进旁边的按钮。
                                Box {
                                    Icon(
                                        modifier = Modifier.size(22.dp),
                                        imageVector = slot.item.icon,
                                        contentDescription = label,
                                        tint = color,
                                    )
                                    if (badge != null) {
                                        LiquidBadgeView(
                                            badge = badge,
                                            modifier = Modifier
                                                .align(if (isLastSlot) Alignment.TopStart else Alignment.TopEnd)
                                                .offset(
                                                    x = if (isLastSlot) (-8).dp else 8.dp,
                                                    y = (-8).dp,
                                                ),
                                        )
                                    }
                                }
                                if (labelsVisible) {
                                    Text(
                                        text = label,
                                        color = color,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LiquidSnackbar(
            message = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp)
                .padding(bottom = if (wide) 32.dp else contentBottomPadding)
                .padding(bottom = 12.dp),
        )

        FloatingDebugPanel(
            tabCount = tabCount,
            onTabCountChange = { setCount(it) },
            badgeMode = badgeMode,
            onBadgeModeChange = { badgeMode = BadgeMode.entries[(badgeMode.ordinal + 1) % BadgeMode.entries.size] },
            badgeCount = badgeCount,
            onBadgeCountChange = { badgeCount = it },
            badgeTarget = badgeTarget,
            onBadgeTargetChange = { badgeTarget = it },
            badgeAll = badgeAll,
            onBadgeAllChange = { badgeAll = it },
            hapticEnabled = hapticEnabled,
            onHapticChange = { hapticEnabled = it },
            lightTheme = lightTheme,
            onLightThemeChange = onLightThemeChange,
            rtlPreview = rtlPreview,
            onRtlPreviewChange = onRtlPreviewChange,
        )

        if (showMoreSheet) {
            // 折叠项直接来自库计算出的 layout.hidden，不再自己算 drop / 偏移
            MoreSheet(
                hidden = barLayout.hidden,
                onPick = { realIndex ->
                    showMoreSheet = false
                    bumpHaptic()
                    selectTab(realIndex)
                },
                onDismiss = { showMoreSheet = false },
            )
        }
    }
}

@Composable
private fun PageHost(
    modifier: Modifier,
    selected: Int,
    tabCount: Int,
    onTabCountChange: (Int) -> Unit,
    scrollState: ScrollState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onShowSnackbar: (String) -> Unit = {},
    depth: Int = 0,
    onPush: () -> Unit = {},
    onPop: () -> Unit = {},
    endPadding: androidx.compose.ui.unit.Dp = 0.dp,
) {
    // edge-to-edge 下内容会画到状态栏底下：顶部留 16dp + 状态栏 inset，别让标题压住系统图标
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(start = 24.dp, end = 24.dp + endPadding, top = 16.dp + statusTop, bottom = bottomPadding)
            // 键盘弹起时页面整体上移，不再只靠底栏自己避让
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (depth > 0) {
            // 页内二级：同一 tab 的栈里，返回先退它
            DetailPage(depth = depth, onBack = onPop, onPush = onPush)
        } else {
            when (selected) {
                0 -> PageOne(tabCount, onTabCountChange, onPush)
                1 -> PageTwo()
                2 -> PageThree(onShowSnackbar, onPush)
                else -> ExtraPage(selected)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 第一页
// ---------------------------------------------------------------------------

@Composable
private fun PageOne(tabCount: Int, onTabCountChange: (Int) -> Unit, onPush: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val scheme = COUITheme.colorScheme

    // 导航项数量
    Caption(Str.t(context, "tabs"))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (n in 3..5) {
            Box(modifier = Modifier.weight(1f)) {
                Capsule(text = n.toString(), active = tabCount == n) { onTabCountChange(n) }
            }
        }
    }

    // 三个开关
    for (i in 1..3) {
        val key = "sw1_$i"
        var on by remember { mutableStateOf(prefs.getBoolean(key, false)) }
        Caption(Str.t(context, "sw$i"))
        Capsule(
            text = Str.t(context, if (on) "on" else "off"),
            active = on,
        ) {
            on = !on
            prefs.edit().putBoolean(key, on).apply()
        }
    }

    // 五选项弹窗
    var showDialog by remember { mutableStateOf(false) }
    Capsule(text = Str.t(context, "opt4") + " · " + Str.t(context, choiceKey(prefs.getInt("choice", 0)))) {
        showDialog = true
    }
    if (showDialog) {
        ChoiceDialog(
            current = prefs.getInt("choice", 0),
            onPick = {
                prefs.edit().putInt("choice", it).apply()
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }

    // 二级界面（独立 Activity）
    Capsule(text = Str.t(context, "open_second")) {
        context.startActivity(Intent(context, SecondActivity::class.java))
    }

    // 页内二级（走 tab 自己的返回栈）
    Capsule(text = Str.t(context, "detail")) { onPush() }

    // 切换语言
    Capsule(
        text = Str.t(context, "lang") + Str.langName(context),
    ) {
        Str.setIndex(context, Str.index(context) + 1)
        (context as? Activity)?.recreate()
    }

    // 互斥单选
    var radio by remember { mutableIntStateOf(prefs.getInt("radio", 0)) }
    Caption(Str.t(context, "opt7"))
    for (i in 0..2) {
        RadioLine(
            text = Str.t(context, "radio${i + 1}"),
            selected = radio == i,
        ) {
            radio = i
            prefs.edit().putInt("radio", i).apply()
        }
    }

    // 透明度
    Caption(Str.t(context, "opt8"))
    var opacity by remember { mutableFloatStateOf(prefs.getInt("opacity", 50).toFloat()) }
    Text(
        text = Str.t(context, "opacity_now") + opacity.toInt() + "%",
        color = scheme.primary,
        fontSize = 15.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Slider(
        value = opacity,
        onValueChange = {
            opacity = it
            prefs.edit().putInt("opacity", it.toInt()).apply()
        },
        valueRange = 0f..100f,
        colors = SliderDefaults.colors(
            thumbColor = scheme.primary,
            activeTrackColor = scheme.primary,
        ),
    )
    Capsule(
        text = Str.t(context, "opacity_preview"),
        modifier = Modifier.alpha(opacity / 100f),
    )

    // 输入文本
    var showInput by remember { mutableStateOf(false) }
    val saved = prefs.getString("text", "").orEmpty()
    Capsule(text = if (saved.isEmpty()) Str.t(context, "tap_input") else saved) {
        showInput = true
    }
    if (showInput) {
        InputDialog(
            initial = saved,
            onDismiss = { showInput = false },
            onConfirm = {
                prefs.edit().putString("text", it).apply()
                showInput = false
            },
        )
    }

    // 颜色选择
    Caption(Str.t(context, "opt10"))
    var colorIndex by remember { mutableIntStateOf(prefs.getInt("color", 0)) }
    val palette = listOf(Color(0xFFFF3B30), Color(0xFF34C759), Color(0xFF0A84FF))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
    ) {
        palette.forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (colorIndex == index) {
                            Modifier.border(4.dp, Color.White, CircleShape)
                        } else {
                            Modifier
                        },
                    )
                    .clickable {
                        colorIndex = index
                        prefs.edit().putInt("color", index).apply()
                    },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 第二页：20 个开关 + 版本
// ---------------------------------------------------------------------------

@Composable
private fun PageTwo() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    for (i in 1..20) {
        val key = "s20_$i"
        var on by remember { mutableStateOf(prefs.getBoolean(key, false)) }
        Caption(Str.t(context, "sw_prefix") + i)
        Capsule(
            text = Str.t(context, if (on) "on" else "off"),
            active = on,
        ) {
            on = !on
            prefs.edit().putBoolean(key, on).apply()
        }
    }

    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Capsule(text = Str.t(context, "version") + version)
        }
        Box(modifier = Modifier.weight(1f)) {
            Capsule(text = Str.t(context, "check")) {
                Toast.makeText(context, Str.t(context, "latest"), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 第三页：10 组说明 + 整行开关
// ---------------------------------------------------------------------------

@Composable
private fun PageThree(onShowSnackbar: (String) -> Unit = {}, onPush: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    // —— 状态演示：普通 / 禁用 / 加载中 + 错误 / 空状态 + 底部提示条 ——
    Caption(Str.t(context, "states"))
    // 加载态是「点一下 → 1.5 秒 → 回到普通并弹提示」，不是常驻转圈：
    // 常驻 Loading 只是把静态样式摆出来，容易让人以为请求卡死了。
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (loading) {
            kotlinx.coroutines.delay(1500)
            loading = false
            onShowSnackbar(Str.t(context, "snackbar_text"))
        }
    }
    LiquidGlassButton(text = Str.t(context, "state_normal")) { onShowSnackbar(Str.t(context, "snackbar_text")) }
    LiquidGlassButton(text = Str.t(context, "state_disabled"), state = LiquidButtonState.Disabled) {}
    LiquidGlassButton(
        text = Str.t(context, "state_loading"),
        state = if (loading) LiquidButtonState.Loading else LiquidButtonState.Normal,
    ) { loading = true }
    LiquidGlassButton(text = Str.t(context, "show_snackbar")) { onShowSnackbar(Str.t(context, "snackbar_text")) }
    LiquidInlineMessage(text = Str.t(context, "error_example"), tone = LiquidMessageTone.Error)
    LiquidInlineMessage(text = Str.t(context, "empty_state"), tone = LiquidMessageTone.Empty)

    // —— 玻璃家族：卡片 / 列表项 / 开关 / 分段 / 搜索框 / 弹层 / 对话框 ——
    Caption(Str.t(context, "family"))
    LiquidTopBar(title = Str.t(context, "card_title"), subtitle = Str.t(context, "card_body"))

    LiquidCard {
        Text(Str.t(context, "card_body"), color = COUITheme.colorScheme.labelPrimary, fontSize = 14.sp)
    }

    var listClicks by remember { mutableIntStateOf(0) }
    LiquidListItem(
        title = Str.t(context, "list_title"),
        subtitle = Str.t(context, "list_sub") + if (listClicks > 0) " · ×$listClicks" else "",
        leading = { Icon(Icons.Filled.Star, contentDescription = null, tint = glassContentSecondary()) },
        trailing = { Text("›", color = glassContentSecondary(), fontSize = 18.sp) },
        onClick = {
            // 先改自己的状态，再弹提示：这样即使提示条被别的东西盖住，也能看见点击生效
            listClicks += 1
            onShowSnackbar(Str.t(context, "snackbar_text"))
        },
    )

    var switchOn by remember { mutableStateOf(true) }
    LiquidSwitch(
        label = Str.t(context, "haptic"),
        checked = switchOn,
        onCheckedChange = { switchOn = it },
    )

    var segment by remember { mutableIntStateOf(0) }
    LiquidSegmented(
        options = listOf(Str.t(context, "state_normal"), Str.t(context, "state_disabled"), Str.t(context, "state_loading")),
        selectedIndex = segment,
        onSelected = { segment = it },
    )

    var query by remember { mutableStateOf("") }
    LiquidSearchField(
        query = query,
        onQueryChange = { query = it },
        placeholder = Str.t(context, "search_hint"),
    )

    var sheetVisible by remember { mutableStateOf(false) }
    var dialogVisible by remember { mutableStateOf(false) }
    LiquidGlassButton(text = Str.t(context, "open_sheet")) { sheetVisible = true }
    LiquidGlassButton(text = Str.t(context, "open_dialog")) { dialogVisible = true }

    LiquidBottomSheet(
        visible = sheetVisible,
        onDismiss = { sheetVisible = false },
        title = Str.t(context, "sheet_title"),
    ) {
        Text(Str.t(context, "card_body"), color = glassContentSecondary(), fontSize = 13.sp)
        LiquidGlassButton(text = Str.t(context, "ok")) { sheetVisible = false }
    }

    LiquidDialog(
        visible = dialogVisible,
        onDismiss = { dialogVisible = false },
        title = Str.t(context, "dialog_title"),
    ) {
        Text(Str.t(context, "card_body"), color = glassContentSecondary(), fontSize = 13.sp)
        LiquidGlassButton(text = Str.t(context, "ok")) { dialogVisible = false }
    }

    Caption(Str.t(context, "nav3"))
    for (i in 1..10) {
        val key = "g10_$i"
        var on by remember { mutableStateOf(prefs.getBoolean(key, false)) }
        Caption(Str.t(context, "desc_prefix") + i)
        Capsule(
            text = Str.t(context, if (on) "on" else "off"),
            active = on,
        ) {
            on = !on
            prefs.edit().putBoolean(key, on).apply()
        }
    }
}

// ---------------------------------------------------------------------------
// 页内二级（tab 返回栈）
// ---------------------------------------------------------------------------

@Composable
private fun DetailPage(depth: Int, onBack: () -> Unit, onPush: () -> Unit) {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    Caption(Str.t(context, "detail") + " · $depth")
    LiquidCard {
        Text(
            text = Str.t(context, "detail") + " · $depth",
            color = scheme.labelPrimary,
            fontSize = 15.sp,
        )
    }
    LiquidGlassButton(text = Str.t(context, "back")) { onBack() }
    LiquidGlassButton(text = Str.t(context, "detail")) { onPush() }
}

// ---------------------------------------------------------------------------
// 溢出后的占位页
// ---------------------------------------------------------------------------

@Composable
private fun ExtraPage(index: Int) {
    val context = LocalContext.current
    Caption(tabLabel(context, index))
    Capsule(text = tabLabel(context, index))
}

// ---------------------------------------------------------------------------
// 通用小件
// ---------------------------------------------------------------------------

/** 五选项弹窗的文案 key：前三个是 opt1..opt3，后两个是 opt4i / opt5i。 */
private fun choiceKey(index: Int): String = if (index < 3) "opt${index + 1}" else "opt${index + 1}i"

@Composable
private fun Caption(text: String) {
    Text(
        text = text,
        color = glassContentSecondary(),
        fontSize = 14.sp,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun Capsule(
    text: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (active) scheme.primary.copy(alpha = 0.22f) else LocalGlassTokens.current.surfaceColor)
            .border(1.dp, LocalGlassTokens.current.strokeColor, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 28.dp, vertical = 18.dp),
    ) {
        Text(
            text = text,
            color = if (active) scheme.primary else scheme.labelPrimary,
            fontSize = 17.sp,
        )
    }
}

@Composable
private fun RadioLine(text: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = COUITheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) scheme.primary.copy(alpha = 0.18f) else LocalGlassTokens.current.surfaceColor)
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) scheme.primary else glassContentSecondary(), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(scheme.primary))
            }
        }
        Text(
            text = text,
            color = if (selected) scheme.primary else scheme.labelPrimary,
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 14.dp),
        )
    }
}

@Composable
private fun ChoiceDialog(current: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(scheme.backgroundElevated)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = Str.t(context, "dlg_title"),
                color = scheme.labelPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            for (i in 0..4) {
                Text(
                    text = Str.t(context, choiceKey(i)),
                    color = if (i == current) scheme.primary else scheme.labelPrimary,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (i == current) scheme.primary.copy(alpha = 0.16f) else Color.Transparent,
                        )
                        .clickable { onPick(i) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun InputDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    var value by remember { mutableStateOf(initial) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(scheme.backgroundElevated)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = Str.t(context, "input_title"), color = scheme.labelPrimary, fontSize = 18.sp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(LocalGlassTokens.current.surfaceColor)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                if (value.isEmpty()) {
                    Text(text = Str.t(context, "input_hint"), color = glassContentSecondary(), fontSize = 16.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    textStyle = TextStyle(color = scheme.labelPrimary, fontSize = 16.sp),
                    cursorBrush = SolidColor(scheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    Capsule(text = Str.t(context, "cancel")) { onDismiss() }
                }
                Box(modifier = Modifier.weight(1f)) {
                    Capsule(text = Str.t(context, "ok"), active = true) { onConfirm(value) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 「更多」溢出弹窗
// ---------------------------------------------------------------------------

@Composable
private fun MoreSheet(
    hidden: List<LiquidNavSlot>,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(scheme.backgroundElevated)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = Str.t(context, "more_title"),
                color = scheme.labelPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            // 项数可能很多（最多 99），弹层内部自己滚，别把按钮顶出屏幕
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
            hidden.forEach { slot ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPick(slot.index) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            imageVector = slot.item.icon,
                            contentDescription = null,
                            tint = scheme.labelPrimary,
                        )
                        slot.item.badge?.let { badge ->
                            LiquidBadgeView(
                                badge = badge,
                                modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-8).dp),
                            )
                        }
                    }
                    Text(
                        text = slot.item.label,
                        color = scheme.labelPrimary,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(start = 14.dp),
                    )
                }
            }
            }
        }
    }
}


// ---------------------------------------------------------------------------
// 外挂浮窗：一个可拖动的悬浮球，点开才是测试面板
// ---------------------------------------------------------------------------

private fun badgeModeName(context: android.content.Context, mode: BadgeMode): String = when (mode) {
    BadgeMode.NONE -> Str.t(context, "badge_none")
    BadgeMode.DOT -> Str.t(context, "badge_dot")
    BadgeMode.COUNT -> Str.t(context, "badge_count")
    BadgeMode.TEXT -> Str.t(context, "badge_text")
}

@Composable
private fun FloatingDebugPanel(
    tabCount: Int,
    onTabCountChange: (Int) -> Unit,
    badgeMode: BadgeMode,
    onBadgeModeChange: () -> Unit,
    badgeCount: Int,
    onBadgeCountChange: (Int) -> Unit,
    badgeTarget: Int,
    onBadgeTargetChange: (Int) -> Unit,
    badgeAll: Boolean,
    onBadgeAllChange: (Boolean) -> Unit,
    hapticEnabled: Boolean,
    onHapticChange: (Boolean) -> Unit,
    lightTheme: Boolean,
    onLightThemeChange: () -> Unit,
    rtlPreview: Boolean,
    onRtlPreviewChange: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scheme = COUITheme.colorScheme
    val density = LocalDensity.current
    var open by remember { mutableStateOf(false) }
    var showCountInput by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }
        val ballPx = with(density) { 52.dp.toPx() }
        val marginPx = with(density) { 14.dp.toPx() }

        // 默认停在右侧、屏幕 45% 高度处，避开状态栏和底部导航栏
        var ballX by remember { mutableFloatStateOf(maxW - ballPx - marginPx) }
        var ballY by remember { mutableFloatStateOf(maxH * 0.45f) }
        var panelHeightPx by remember { mutableIntStateOf(0) }

        fun clampX(value: Float) = value.coerceIn(0f, (maxW - ballPx).coerceAtLeast(0f))
        fun clampY(value: Float) = value.coerceIn(0f, (maxH - ballPx).coerceAtLeast(0f))

        val x = clampX(ballX)
        val y = clampY(ballY)

        // 悬浮球：zIndex 拉到面板之上，展开后 × 不会被面板压住
        Box(
            modifier = Modifier
                .zIndex(2f)
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .size(52.dp)
                .clip(CircleShape)
                .background(if (open) scheme.primary.copy(alpha = 0.92f) else scheme.backgroundElevated)
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                // pointerInput 的 key 带上当前可用宽高：窗口变宽（大屏 / 展开折叠屏）后
                // 手势闭包里夹取用的 maxW 才不会还是窄屏那份，否则球会被锁在旧右边界。
                .pointerInput(maxW, maxH) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        ballX = clampX(ballX + drag.x)
                        ballY = clampY(ballY + drag.y)
                    }
                }
                .clickable { open = !open },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (open) "×" else Str.t(context, "ball"),
                color = if (open) Color.White else scheme.labelPrimary,
                fontSize = if (open) 24.sp else 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        if (open) {
            val panelW = with(density) { 232.dp.toPx() }
            val gap = with(density) { 10.dp.toPx() }
            val panelX = x.coerceIn(marginPx, (maxW - panelW - marginPx).coerceAtLeast(marginPx))
            val below = y + ballPx + gap
            val panelY = when {
                panelHeightPx == 0 -> below
                below + panelHeightPx <= maxH - marginPx -> below
                else -> (y - panelHeightPx - gap).coerceAtLeast(marginPx)
            }

            Column(
                modifier = Modifier
                    .zIndex(1f)
                    .offset { IntOffset(panelX.roundToInt(), panelY.roundToInt()) }
                    .width(232.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(scheme.backgroundElevated.copy(alpha = 0.97f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                    .onSizeChanged { panelHeightPx = it.height }
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // 标题即拖动条：按住标题可以整体移动面板
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(maxW, maxH) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                ballX = clampX(ballX + drag.x)
                                ballY = clampY(ballY + drag.y)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Str.t(context, "panel_title"),
                            color = scheme.labelPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = Str.t(context, "panel_hint"),
                            color = glassContentSecondary(),
                            fontSize = 10.sp,
                        )
                    }
                    Text(
                        text = "×",
                        color = glassContentSecondary(),
                        fontSize = 16.sp,
                        modifier = Modifier
                            .clickable { open = false }
                            .padding(horizontal = 6.dp),
                    )
                }

                DebugAction(label = Str.t(context, "badge"), value = badgeModeName(context, badgeMode), onClick = onBadgeModeChange)

                if (badgeMode != BadgeMode.NONE) {
                    DebugStepper(
                        label = Str.t(context, "position"),
                        value = badgeTarget.coerceIn(0, (tabCount - 1).coerceAtLeast(0)) + 1,
                        onDec = { onBadgeTargetChange((badgeTarget - 1).coerceIn(0, tabCount - 1)) },
                        onInc = { onBadgeTargetChange((badgeTarget + 1).coerceIn(0, tabCount - 1)) },
                    )
                    DebugToggle(
                        label = Str.t(context, "show_all"),
                        value = badgeAll,
                        onChange = onBadgeAllChange,
                    )
                }

                if (badgeMode == BadgeMode.COUNT) {
                    DebugStepper(
                        label = Str.t(context, "count"),
                        value = badgeCount,
                        onDec = { onBadgeCountChange((badgeCount - 1).coerceAtLeast(1)) },
                        onInc = { onBadgeCountChange((badgeCount + 1).coerceAtMost(9999)) },
                        onValueClick = { showCountInput = true },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (preset in listOf(9, 99, 100, 999)) {
                            Box(modifier = Modifier.weight(1f)) {
                                DebugChip(
                                    text = preset.toString(),
                                    active = badgeCount == preset,
                                    onClick = { onBadgeCountChange(preset) },
                                )
                            }
                        }
                        Box(modifier = Modifier.weight(1.2f)) {
                            DebugChip(text = Str.t(context, "input"), active = false, onClick = { showCountInput = true })
                        }
                    }
                }

                DebugStepper(
                    label = Str.t(context, "tabs_short"),
                    value = tabCount,
                    onDec = { onTabCountChange((tabCount - 1).coerceAtLeast(TAB_COUNT_MIN)) },
                    onInc = { onTabCountChange((tabCount + 1).coerceAtMost(TAB_COUNT_MAX)) },
                )

                DebugToggle(
                    label = Str.t(context, "haptic"),
                    value = hapticEnabled,
                    onChange = onHapticChange,
                )

                DebugToggle(
                    label = Str.t(context, "light"),
                    value = lightTheme,
                    onChange = { onLightThemeChange() },
                )

                DebugToggle(
                    label = Str.t(context, "rtl"),
                    value = rtlPreview,
                    onChange = { onRtlPreviewChange() },
                )
            }
        }

        if (showCountInput) {
            NumberInputDialog(
                initial = badgeCount.toString(),
                onDismiss = { showCountInput = false },
                onConfirm = {
                    onBadgeCountChange(it)
                    showCountInput = false
                },
            )
        }
    }
}

@Composable
private fun DebugAction(label: String, value: String, onClick: () -> Unit) {
    val scheme = COUITheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LocalGlassTokens.current.surfaceColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = glassContentSecondary(), fontSize = 12.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, color = scheme.primary, fontSize = 12.sp)
    }
}

@Composable
private fun DebugStepper(
    label: String,
    value: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    onValueClick: (() -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = glassContentSecondary(), fontSize = 12.sp)
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(LocalGlassTokens.current.surfaceColor)
                .clickable(onClick = onDec),
            contentAlignment = Alignment.Center,
        ) {
            Text("−", color = scheme.labelPrimary, fontSize = 14.sp)
        }
        Text(
            text = value.toString(),
            color = scheme.labelPrimary,
            fontSize = 13.sp,
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .then(if (onValueClick != null) Modifier.clickable { onValueClick() } else Modifier)
                .padding(vertical = 2.dp),
        )
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(LocalGlassTokens.current.surfaceColor)
                .clickable(onClick = onInc),
            contentAlignment = Alignment.Center,
        ) {
            Text("+", color = scheme.labelPrimary, fontSize = 14.sp)
        }
    }
}

@Composable
private fun DebugChip(text: String, active: Boolean, onClick: () -> Unit) {
    val scheme = COUITheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) scheme.primary.copy(alpha = 0.22f) else LocalGlassTokens.current.surfaceColor)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (active) scheme.primary else glassContentSecondary(),
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun DebugToggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scheme = COUITheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LocalGlassTokens.current.surfaceColor)
            .clickable { onChange(!value) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = glassContentSecondary(), fontSize = 12.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = if (value) Str.t(context, "on") else Str.t(context, "off"),
            color = if (value) scheme.primary else glassContentSecondary(),
            fontSize = 12.sp,
        )
    }
}

/** 数字角标的手输弹窗，弹数字键盘，允许 1–9999（超过 99 会显示 99+）。 */
@Composable
private fun NumberInputDialog(initial: String, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scheme = COUITheme.colorScheme
    var text by remember { mutableStateOf(initial) }
    val value = text.toIntOrNull()
    val error = when {
        text.isBlank() -> Str.t(context, "input_required")
        value == null || value !in 1..9999 -> Str.t(context, "input_range")
        else -> null
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(scheme.backgroundElevated)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(text = Str.t(context, "input_title"), color = scheme.labelPrimary, fontSize = 17.sp)
            Text(
                text = Str.t(context, "input_hint"),
                color = glassContentSecondary(),
                fontSize = 12.sp,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(LocalGlassTokens.current.surfaceColor)
                    .border(
                        1.dp,
                        if (error != null) LiquidBadgeColor else Color.White.copy(alpha = 0.12f),
                        RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { input -> text = input.filter { it.isDigit() }.take(4) },
                    textStyle = TextStyle(color = scheme.labelPrimary, fontSize = 16.sp),
                    cursorBrush = SolidColor(scheme.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (error != null) {
                LiquidInlineMessage(text = error, tone = LiquidMessageTone.Error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    Capsule(text = Str.t(context, "cancel")) { onDismiss() }
                }
                Box(modifier = Modifier.weight(1f)) {
                    Capsule(
                        text = Str.t(context, "ok"),
                        active = error == null,
                    ) {
                        if (error == null) {
                            value?.let { onConfirm(it) }
                        }
                    }
                }
            }
        }
    }
}

/** 上次崩溃的堆栈展示：可滚动、可关闭。 */
@androidx.compose.runtime.Composable
private fun CrashReportScreen(text: String, onClose: () -> Unit) {
    androidx.compose.foundation.layout.Column(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
    ) {
        Text(
            text = "上次运行崩溃了（点关闭清除记录）",
            color = Color(0xFFFF6B6B),
            fontSize = 16.sp,
        )
        Spacer(modifier = androidx.compose.ui.Modifier.height(12.dp))
        androidx.compose.foundation.layout.Box(
            modifier = androidx.compose.ui.Modifier
                .weight(1f)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Text(text = text, color = Color.White, fontSize = 11.sp)
        }
        Spacer(modifier = androidx.compose.ui.Modifier.height(12.dp))
        LiquidGlassButton(text = "关闭并清除", onClick = onClose)
    }
}
