package com.gjr.glassbutton.demo

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.util.lerp
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gjr.liquid.component.FloatingBottomBar
import com.gjr.liquid.component.FloatingBottomBarItem
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import kotlin.math.roundToInt
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalContentColor as CouiLocalContentColor
import io.github.suqi8.coui.kmp.theme.darkColorScheme

/**
 * Demo 主页：原 Java 页面（导航一/二/三 + 弹窗 + 二级界面）逐项迁到 Compose，
 * 文案、选项数量、交互行为与旧版一致（文案仍走 L.java 的三语表）。
 *
 * 底部导航栏换成 AppMarket 原版 FloatingBottomBar（:liquid-compose 原样移植），
 * 页面内容就是它 backdrop 的采样源。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            COUITheme(colors = darkColorScheme()) {
                DemoApp()
            }
        }
    }
}

private const val PREFS = "demo_prefs"

private data class DemoTab(val key: String, val icon: ImageVector)

private val demoTabs = listOf(
    DemoTab("nav1", Icons.Filled.Home),
    DemoTab("nav2", Icons.Filled.Star),
    DemoTab("nav3", Icons.Filled.Settings),
    DemoTab("nav4", Icons.Filled.Search),
    DemoTab("nav5", Icons.Filled.Person),
)

@Composable
private fun DemoApp() {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    var selected by remember { mutableIntStateOf(0) }
    // 底栏 tab 数量：3 / 4 / 5 即时切换，用来观察均分与指示器
    var tabCount by remember { mutableIntStateOf(3) }
    val tabs = demoTabs.take(tabCount)
    val isWide = rememberIsWideScreen()

    fun pick(count: Int) {
        tabCount = count
        selected = selected.coerceAtMost(count - 1)
    }

    if (isWide) {
        // 平板 / 折叠屏：左侧可展开导航栏（点顶部图标在线性动画里展开/收起）
        var railExpanded by rememberSaveable { mutableStateOf(false) }
        Row(modifier = Modifier.fillMaxSize().background(scheme.background)) {
            DemoRail(
                tabs = tabs,
                selected = selected,
                onSelect = { selected = it },
                expanded = railExpanded,
                onToggle = { railExpanded = !railExpanded },
                labels = tabs.map { L.t(context, it.key) },
            )
            DemoContent(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                selected = selected,
                tabCount = tabCount,
                onTabCountChange = { pick(it) },
                bottomPadding = 32.dp,
            )
        }
    } else {
        // 手机：液态玻璃 FloatingBottomBar，底板宽 = 各项均分后的总和
        val screenWidth = LocalConfiguration.current.screenWidthDp.dp
        val itemMinWidth = (((screenWidth - 20.dp - 8.dp) / tabs.size)).coerceAtLeast(48.dp)

        val backdrop = rememberLayerBackdrop {
            drawRect(scheme.background)
            drawContent()
        }

        Box(modifier = Modifier.fillMaxSize().background(scheme.background)) {
            DemoContent(
                modifier = Modifier.fillMaxSize().layerBackdrop(backdrop),
                selected = selected,
                tabCount = tabCount,
                onTabCountChange = { pick(it) },
                bottomPadding = 132.dp,
            )

            FloatingBottomBar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 10.dp)
                    .padding(bottom = 16.dp),
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = backdrop,
                tabsCount = tabs.size,
                isBlurEnabled = true,
            ) {
                tabs.forEachIndexed { index, tab ->
                    FloatingBottomBarItem(
                        modifier = Modifier.defaultMinSize(minWidth = itemMinWidth),
                        selected = selected == index,
                        onClick = { selected = index },
                    ) {
                        val contentColor = CouiLocalContentColor.current
                        Icon(
                            modifier = Modifier.size(22.dp),
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = contentColor,
                        )
                        Text(
                            text = L.t(context, tab.key),
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            maxLines = 1,
                            softWrap = false,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}

/** 页面内容本体：手机和平板共用，只改导航部分，内容一行没动。 */
@Composable
private fun DemoContent(
    modifier: Modifier,
    selected: Int,
    tabCount: Int,
    onTabCountChange: (Int) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (selected) {
            0 -> TabOne(tabCount = tabCount, onTabCountChange = onTabCountChange)
            1 -> TabTwo()
            else -> TabThree()
        }
    }
}

/**
 * 平板侧边导航栏：复刻参考项目「点顶部图标展开」的行为。
 * 收起 = 图标在上、文字在下（窄栏）；展开 = 图标在左、文字在右（宽栏）。
 * 宽度与文字/图标的坐标都用 LinearEasing 线性插值，所以文字是「平移」过去的，不是淡入淡出。
 */
@Composable
private fun DemoRail(
    tabs: List<DemoTab>,
    selected: Int,
    onSelect: (Int) -> Unit,
    expanded: Boolean,
    onToggle: () -> Unit,
    labels: List<String>,
) {
    val scheme = COUITheme.colorScheme
    val t by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = LinearEasing),
        label = "railProgress",
    )
    val railWidth = (78f + (178f - 78f) * t).dp
    val density = LocalDensity.current
    val iconStart = with(density) { 16.dp.toPx() }
    val labelStart = with(density) { 48.dp.toPx() }

    Row {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(railWidth)
                .background(scheme.background)
                .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Vertical))
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Vertical))
                .padding(vertical = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.CenterStart,
            ) {
                Icon(
                    modifier = Modifier.padding(start = 16.dp).size(24.dp),
                    imageVector = Icons.Filled.Menu,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = scheme.labelPrimary,
                )
            }

            for (index in tabs.indices) {
                val isSelected = index == selected
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .height(64.dp)
                        .clip(shape)
                        .background(
                            if (isSelected) scheme.cardBackground else Color.Transparent,
                            shape,
                        )
                        .clickable { onSelect(index) },
                ) {
                    RailItemContent(
                        tab = tabs[index],
                        label = labels[index],
                        progress = t,
                        iconStartPx = iconStart,
                        labelStartPx = labelStart,
                        tint = if (isSelected) scheme.labelPrimary else scheme.labelSecondary,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(Color.White.copy(alpha = 0.08f)),
        )
    }
}

/** 一个 rail item 的内部布局：图标与文字的坐标随 progress 在「上下」和「左右」之间线性插值。 */
@Composable
private fun RailItemContent(
    tab: DemoTab,
    label: String,
    progress: Float,
    iconStartPx: Float,
    labelStartPx: Float,
    tint: Color,
) {
    Layout(
        content = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = tab.icon,
                contentDescription = null,
                tint = tint,
            )
            Text(
                text = label,
                color = tint,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                maxLines = 1,
                softWrap = false,
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { measurables, constraints ->
        val iconPlaceable = measurables[0].measure(Constraints())
        val textPlaceable = measurables[1].measure(Constraints())
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val iconX = lerp((width - iconPlaceable.width) / 2f, iconStartPx, progress)
        val iconY = lerp(
            (height - iconPlaceable.height) / 2f - 8.dp.toPx(),
            (height - iconPlaceable.height) / 2f,
            progress,
        )
        val textX = lerp((width - textPlaceable.width) / 2f, labelStartPx, progress)
        val textY = lerp(
            (height - textPlaceable.height) / 2f + 12.dp.toPx(),
            (height - textPlaceable.height) / 2f,
            progress,
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            iconPlaceable.place(iconX.roundToInt(), iconY.roundToInt())
            textPlaceable.place(textX.roundToInt(), textY.roundToInt())
        }
    }
}

private val WideScreenMinWidth = 600.dp

/**
 * 是否走平板布局：
 * 1) 窗口宽 ≥ 600dp（与 AppMarket 的 WideScreenMinWidth 一致）；
 * 2) 设备本身是折叠屏且已展开（WindowManager 报 FoldingFeature 且 state 为 FLAT / HALF_OPENED）；
 * 3) smallestScreenWidthDp ≥ 600dp（平板）。
 */
@Composable
private fun rememberIsWideScreen(): Boolean {
    val context = LocalContext.current
    val widthDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val smallestWidthDp = context.resources.configuration.smallestScreenWidthDp.dp
    var foldableOpen by remember { mutableStateOf(false) }

    val activity = context as? Activity
    LaunchedEffect(activity) {
        val host = activity ?: return@LaunchedEffect
        runCatching {
            WindowInfoTracker.getOrCreate(host).windowLayoutInfo(host).collect { info ->
                foldableOpen = info.displayFeatures.any { feature ->
                    feature is FoldingFeature &&
                        (feature.state == FoldingFeature.State.FLAT ||
                            feature.state == FoldingFeature.State.HALF_OPENED)
                }
            }
        }
    }

    return widthDp >= WideScreenMinWidth ||
        foldableOpen ||
        smallestWidthDp >= WideScreenMinWidth
}

// ---------------------------------------------------------------------------
// 导航一
// ---------------------------------------------------------------------------

@Composable
private fun TabOne(tabCount: Int, onTabCountChange: (Int) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    // 底栏导航数量：3 / 4 / 5，点了立即重建底栏
    Label(L.t(context, "nav_count"))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        for (n in 3..5) {
            Box(modifier = Modifier.weight(1f)) {
                Capsule(text = n.toString(), selected = tabCount == n) { onTabCountChange(n) }
            }
        }
    }

    // 1~3：带文案开关
    for (i in 1..3) {
        Label(L.t(context, "l$i"))
        CapsuleSwitch(base = L.optName(context, i), prefs = prefs, prefKey = "t1_s$i")
    }

    // 4：五选项弹窗
    Label(L.t(context, "l4"))
    var showChoice by remember { mutableStateOf(false) }
    Capsule(text = L.dialogOpt(context, prefs.getInt("t1_dialog", 0) + 1)) {
        showChoice = true
    }
    if (showChoice) {
        ChoiceDialog(prefs, onDismiss = { showChoice = false })
    }

    // 5：全屏二级界面
    Label(L.t(context, "l5"))
    Capsule(text = L.t(context, "open_second")) {
        context.startActivity(Intent(context, SecondScreenActivity::class.java))
    }

    // 6：循环切换语言
    Label(L.t(context, "l6"))
    Capsule(text = L.t(context, "cur_lang") + L.langName(L.idx(context))) {
        prefs.edit().putInt("t1_lang", (L.idx(context) + 1) % 3).apply()
        (context as? Activity)?.recreate()
    }

    // 7：页面内互斥单选组
    Label(L.t(context, "l7"))
    var radio by remember { mutableIntStateOf(prefs.getInt("t1_radio", 0)) }
    for (i in 1..3) {
        RadioRow(
            text = L.radioOpt(context, i),
            selected = radio == i - 1,
        ) {
            radio = i - 1
            prefs.edit().putInt("t1_radio", radio).apply()
        }
    }

    // 8：透明度滑杆
    Label(L.t(context, "l8"))
    var opacity by remember { mutableFloatStateOf(prefs.getInt("t1_opacity", 50).toFloat()) }
    Text(
        text = L.t(context, "cur_opacity") + opacity.toInt() + "%",
        color = COUITheme.colorScheme.primary,
        fontSize = 15.sp,
        modifier = Modifier.fillMaxWidth(),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
    Slider(
        value = opacity,
        onValueChange = {
            opacity = it
            prefs.edit().putInt("t1_opacity", it.toInt()).apply()
        },
        valueRange = 0f..100f,
        colors = SliderDefaults.colors(
            thumbColor = COUITheme.colorScheme.primary,
            activeTrackColor = COUITheme.colorScheme.primary,
        ),
    )
    Capsule(text = L.t(context, "opacity_preview"), modifier = Modifier.alpha(opacity / 100f))

    // 9：输入文本
    Label(L.t(context, "l9"))
    var showInput by remember { mutableStateOf(false) }
    val savedInput = prefs.getString("t1_input", "").orEmpty()
    Capsule(
        text = if (savedInput.isEmpty()) L.t(context, "tap_input") else savedInput,
    ) { showInput = true }
    if (showInput) {
        InputDialog(
            initial = savedInput,
            onDismiss = { showInput = false },
            onConfirm = { value ->
                prefs.edit().putString("t1_input", value).apply()
                showInput = false
            },
        )
    }

    // 10：颜色选择器
    Label(L.t(context, "l10"))
    var colorIndex by remember { mutableIntStateOf(prefs.getInt("t1_color", 0)) }
    val colors = listOf(Color(0xFFFF3B30), Color(0xFF34C759), Color(0xFF0A84FF))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
    ) {
        colors.forEachIndexed { index, color ->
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
                        prefs.edit().putInt("t1_color", index).apply()
                    },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 导航二：20 个开关 + 版本行
// ---------------------------------------------------------------------------

@Composable
private fun TabTwo() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    for (i in 1..20) {
        Label(L.swName(context, i))
        CapsuleSwitch(base = L.swName(context, i), prefs = prefs, prefKey = "t2_s$i")
    }

    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Capsule(text = L.t(context, "cur_version") + version)
        }
        Box(modifier = Modifier.weight(1f)) {
            Capsule(text = L.t(context, "check_update")) {
                Toast.makeText(context, L.t(context, "latest"), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 导航三：描述 + 整行开关（10 组）
// ---------------------------------------------------------------------------

@Composable
private fun TabThree() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    Label(L.t(context, "tab3_title"))
    for (i in 1..10) {
        Label(L.desc3(context, i))
        CapsuleSwitch(prefs = prefs, prefKey = "t3_s$i", onOffOnly = true)
    }
}

// ---------------------------------------------------------------------------
// 复用件（视觉沿用旧版胶囊：圆角 28dp、深色玻璃底、1dp 描边）
// ---------------------------------------------------------------------------

@Composable
private fun Label(text: String) {
    Text(
        text = text,
        color = COUITheme.colorScheme.labelSecondary,
        fontSize = 14.sp,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun Capsule(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) scheme.primary.copy(alpha = 0.22f) else scheme.cardBackground)
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 28.dp, vertical = 18.dp),
    ) {
        Text(
            text = text,
            color = if (selected) scheme.primary else scheme.labelPrimary,
            fontSize = 17.sp,
        )
    }
}

@Composable
private fun CapsuleSwitch(
    prefs: android.content.SharedPreferences,
    prefKey: String,
    base: String = "",
    onOffOnly: Boolean = false,
) {
    val context = LocalContext.current
    var on by remember { mutableStateOf(prefs.getBoolean(prefKey, false)) }
    val state = L.t(context, if (on) "on" else "off")
    Capsule(
        text = if (onOffOnly) state else "$base（$state）",
        selected = on,
    ) {
        on = !on
        prefs.edit().putBoolean(prefKey, on).apply()
    }
}

@Composable
private fun RadioRow(text: String, selected: Boolean, onClick: () -> Unit) {
    val scheme = COUITheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) scheme.primary.copy(alpha = 0.18f) else scheme.cardBackground)
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) scheme.primary else scheme.labelSecondary, CircleShape),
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
private fun ChoiceDialog(prefs: android.content.SharedPreferences, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    var selected by remember { mutableIntStateOf(prefs.getInt("t1_dialog", 0)) }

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
                text = L.t(context, "dlg_title"),
                color = scheme.labelPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            for (i in 0 until 5) {
                val itemSelected = selected == i
                Text(
                    text = L.dialogOpt(context, i + 1),
                    color = if (itemSelected) scheme.primary else scheme.labelPrimary,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (itemSelected) scheme.primary.copy(alpha = 0.16f) else Color.Transparent,
                        )
                        .clickable {
                            selected = i
                            prefs.edit().putInt("t1_dialog", i).apply()
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun InputDialog(
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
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
            Text(
                text = L.t(context, "input_title"),
                color = scheme.labelPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(scheme.cardBackground)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = L.t(context, "input_hint"),
                        color = scheme.labelSecondary,
                        fontSize = 16.sp,
                    )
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
                    Capsule(text = L.t(context, "cancel")) { onDismiss() }
                }
                Box(modifier = Modifier.weight(1f)) {
                    Capsule(text = L.t(context, "ok"), selected = true) { onConfirm(value) }
                }
            }
        }
    }
}
