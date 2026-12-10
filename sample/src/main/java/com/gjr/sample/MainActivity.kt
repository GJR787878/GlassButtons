package com.gjr.sample

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gjr.liquid.component.FloatingBottomBar
import com.gjr.liquid.component.FloatingBottomBarItem
import com.gjr.liquid.component.LiquidNavItem
import com.gjr.liquid.component.LiquidNavigationRail
import com.gjr.liquid.component.rememberBottomBarItemWidth
import com.gjr.liquid.component.rememberIsWideScreenLayout
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalContentColor as CouiContentColor
import io.github.suqi8.coui.kmp.theme.darkColorScheme

/** 从零写的示例：只用 :liquid-compose 的公开 API 组装导航。 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            COUITheme(colors = darkColorScheme()) {
                App()
            }
        }
    }
}

private data class TabItem(val icon: ImageVector, val titleKey: String)

private val ALL_TABS = listOf(
    TabItem(Icons.Filled.Home, "nav1"),
    TabItem(Icons.Filled.Star, "nav2"),
    TabItem(Icons.Filled.Settings, "nav3"),
    TabItem(Icons.Filled.Search, "nav4"),
    TabItem(Icons.Filled.Person, "nav5"),
)

private const val PREFS = "sample_prefs"

@Composable
private fun App() {
    val context = LocalContext.current
    val scheme = COUITheme.colorScheme
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    var tabCount by remember { mutableIntStateOf(3) }
    var selected by remember { mutableIntStateOf(0) }
    var railExpanded by rememberSaveable { mutableStateOf(false) }
    val tabs = ALL_TABS.take(tabCount)
    val wide = rememberIsWideScreenLayout()

    fun setCount(count: Int) {
        tabCount = count
        if (selected > count - 1) selected = count - 1
    }

    if (wide) {
        Row(modifier = Modifier.fillMaxSize().background(scheme.background)) {
            LiquidNavigationRail(
                items = tabs.map { LiquidNavItem(it.icon, Str.t(context, it.titleKey)) },
                selectedIndex = selected,
                onSelected = { selected = it },
                expanded = railExpanded,
                onExpandedChange = { railExpanded = it },
            )
            PageHost(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                selected = selected,
                tabCount = tabCount,
                onTabCountChange = { setCount(it) },
                bottomPadding = 32.dp,
            )
        }
    } else {
        val backdrop = rememberLayerBackdrop {
            drawRect(scheme.background)
            drawContent()
        }
        val itemWidth = rememberBottomBarItemWidth(tabsCount = tabs.size)

        Box(modifier = Modifier.fillMaxSize().background(scheme.background)) {
            PageHost(
                modifier = Modifier.fillMaxSize().layerBackdrop(backdrop),
                selected = selected,
                tabCount = tabCount,
                onTabCountChange = { setCount(it) },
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
                        modifier = Modifier.defaultMinSize(minWidth = itemWidth),
                        selected = selected == index,
                        onClick = { selected = index },
                    ) {
                        val color = CouiContentColor.current
                        Icon(
                            modifier = Modifier.size(22.dp),
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = color,
                        )
                        Text(
                            text = Str.t(context, tab.titleKey),
                            color = color,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageHost(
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
            0 -> PageOne(tabCount, onTabCountChange)
            1 -> PageTwo()
            else -> PageThree()
        }
    }
}

// ---------------------------------------------------------------------------
// 第一页
// ---------------------------------------------------------------------------

@Composable
private fun PageOne(tabCount: Int, onTabCountChange: (Int) -> Unit) {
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

    // 二级界面
    Capsule(text = Str.t(context, "open_second")) {
        context.startActivity(Intent(context, SecondActivity::class.java))
    }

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
private fun PageThree() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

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
// 通用小件
// ---------------------------------------------------------------------------

/** 五选项弹窗的文案 key：前三个是 opt1..opt3，后两个是 opt4i / opt5i。 */
private fun choiceKey(index: Int): String = if (index < 3) "opt${index + 1}" else "opt${index + 1}i"

@Composable
private fun Caption(text: String) {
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
    active: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (active) scheme.primary.copy(alpha = 0.22f) else scheme.cardBackground)
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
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
                    .background(scheme.cardBackground)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                if (value.isEmpty()) {
                    Text(text = Str.t(context, "input_hint"), color = scheme.labelSecondary, fontSize = 16.sp)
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
