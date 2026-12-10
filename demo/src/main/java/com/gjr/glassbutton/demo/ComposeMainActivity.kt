package com.gjr.glassbutton.demo

import android.content.Intent
import android.widget.TextView
import java.io.File
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gjr.liquid.component.FloatingBottomBar
import com.gjr.liquid.component.FloatingBottomBarItem
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.darkColorScheme

/**
 * Compose 版演示主页：底部导航栏直接用 AppMarket 原版的 [FloatingBottomBar]
 * （代码原样移植，见 :liquid-compose 模块），打开 App 即是原版液态玻璃效果。
 *
 * 页面内容刻意做成和 AppMarket「更新」页同构（深色底 + 卡片列表），
 * 这样玻璃背后有亮色卡片，能直接看出背景模糊 / 折射是否生效。
 */
class ComposeMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 上一个进程崩过就把栈直接贴在屏幕上（截图即可定位，不用连电脑抓 logcat）
        val crashFile = File(filesDir, "last_crash.txt")
        if (crashFile.exists()) {
            val trace = runCatching { crashFile.readText() }.getOrDefault("")
            crashFile.delete()
            setContentView(
                TextView(this).apply {
                    text = trace
                    textSize = 10f
                    setTextIsSelectable(true)
                    setPadding(24, 96, 24, 24)
                },
            )
            return
        }
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { crashFile.writeText(error.stackTraceToString()) }
            previous?.uncaughtException(thread, error)
        }

        val view = ComposeView(this).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool,
            )
            setContent {
                COUITheme(colors = darkColorScheme()) {
                    LiquidDemoScreen()
                }
            }
        }
        setContentView(view)
    }
}

private data class DemoTab(val label: String, val icon: ImageVector)

private val demoTabs = listOf(
    DemoTab("今日", Icons.Filled.Home),
    DemoTab("更新", Icons.Filled.Refresh),
    DemoTab("搜索", Icons.Filled.Search),
    DemoTab("设置", Icons.Filled.Settings),
)

@Composable
private fun LiquidDemoScreen() {
    val colorScheme = COUITheme.colorScheme
    val surface = colorScheme.background
    var selected by remember { mutableIntStateOf(1) }

    // 页面内容录进 backdrop：底栏的模糊 / 折射都是从这里采样
    val glassBackdrop = rememberLayerBackdrop {
        drawRect(surface)
        drawContent()
    }

    Box(modifier = Modifier.fillMaxSize().background(surface)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(glassBackdrop)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 56.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = when (selected) {
                    0 -> "今日"
                    1 -> "更新"
                    2 -> "搜索"
                    else -> "设置"
                },
                color = colorScheme.labelPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )

            UpdateSummaryCard()

            AppCard("浏览器", "40.10.27.1", "213.3MB", Color(0xFF2F6BFF))
            AppCard("语音唤醒服务", "17.0.1", "46.7MB", Color(0xFF101014))
            AppCard("相册", "16.50.10", "199.3MB", Color(0xFF3E8BFF))

            if (selected == 3) {
                JavaDemoEntry()
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        FloatingBottomBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            selectedIndex = selected,
            onSelected = { selected = it },
            backdrop = glassBackdrop,
            tabsCount = demoTabs.size,
            isBlurEnabled = true,
        ) {
            demoTabs.forEachIndexed { index, tab ->
                FloatingBottomBarItem(
                    modifier = Modifier.defaultMinSize(minWidth = 76.dp),
                    selected = selected == index,
                    onClick = { selected = index },
                ) {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        imageVector = tab.icon,
                        contentDescription = null,
                    )
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateSummaryCard() {
    val colorScheme = COUITheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colorScheme.cardBackground)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "3 个应用待更新",
                color = colorScheme.labelPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "459.3MB",
                color = colorScheme.labelSecondary,
                fontSize = 14.sp,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colorScheme.primary)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text(
                text = "全部更新",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun AppCard(title: String, version: String, size: String, accent: Color) {
    val colorScheme = COUITheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colorScheme.cardBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.55f)))),
            )
            Spacer(modifier = Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colorScheme.labelPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "版本: $version",
                    color = colorScheme.labelSecondary,
                    fontSize = 14.sp,
                )
                Text(
                    text = size,
                    color = colorScheme.labelSecondary,
                    fontSize = 14.sp,
                )
            }
        }
        Text(
            text = "修复了线上部分已知的体验问题，优化细节",
            color = colorScheme.labelSecondary,
            fontSize = 15.sp,
        )
    }
}

@Composable
private fun JavaDemoEntry() {
    val colorScheme = COUITheme.colorScheme
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colorScheme.cardBackground)
            .clickable { context.startActivity(Intent(context, MainActivity::class.java)) }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Java 组件演示",
                color = colorScheme.labelPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "玻璃按钮 / 玻璃导航栏（View 版）",
                color = colorScheme.labelSecondary,
                fontSize = 14.sp,
            )
        }
        Text(
            text = "打开",
            color = colorScheme.primary,
            fontSize = 16.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colorScheme.primary.copy(alpha = 0.12f))
                .padding(horizontal = 18.dp, vertical = 8.dp),
        )
    }
}
