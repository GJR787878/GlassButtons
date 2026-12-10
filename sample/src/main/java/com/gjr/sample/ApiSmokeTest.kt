package com.gjr.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gjr.liquid.component.FloatingBottomBar
import com.gjr.liquid.component.FloatingBottomBarItem
import com.gjr.liquid.component.GlassTheme
import com.gjr.liquid.component.GlassTokensDark
import com.gjr.liquid.component.LiquidBadge
import com.gjr.liquid.component.LiquidBadgeView
import com.gjr.liquid.component.LiquidButtonState
import com.gjr.liquid.component.LiquidGlassButton
import com.gjr.liquid.component.endOcclusion
import com.gjr.liquid.component.bottomOcclusion
import com.gjr.liquid.component.rememberWindowPosture
import com.gjr.liquid.component.smoothScrollTo
import com.gjr.liquid.component.LiquidDialog
import com.gjr.liquid.component.LiquidBottomSheet
import com.gjr.liquid.component.LiquidTopBar
import com.gjr.liquid.component.LiquidSearchField
import com.gjr.liquid.component.LiquidSegmented
import com.gjr.liquid.component.LiquidSwitch
import com.gjr.liquid.component.LiquidListItem
import com.gjr.liquid.component.LiquidCard
import com.gjr.liquid.component.LiquidInlineMessage
import com.gjr.liquid.component.LiquidMessageTone
import com.gjr.liquid.component.LiquidNavItem
import com.gjr.liquid.component.LiquidNavigationRail
import com.gjr.liquid.component.LiquidSnackbar
import com.gjr.liquid.component.liquidNavLayout
import com.gjr.liquid.component.rememberBottomBarContentPadding
import com.gjr.liquid.component.rememberBottomBarItemWidth
import com.gjr.liquid.component.rememberGlassBlurSupported
import com.gjr.liquid.component.rememberIsWideScreenLayout
import com.gjr.liquid.component.rememberLiquidNavLabelsVisible
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop

/**
 * 接口自检：把每个公开组件用**最少参数**调一遍，只编译不运行。
 *
 * 作用：任何人（包括 AI）改了公开签名，这里会先在编译期炸掉，
 * 而不是等到接入方抄示例才发现调不通。新增组件时请在这里补一行。
 *
 * 这个函数不会被任何页面调用，因此不会出现在运行时。
 */
@Composable
fun ApiSmokeTest() {
    val backdrop = rememberLayerBackdrop {
        drawRect(Color.Black)
        drawContent()
    }
    val items = listOf(
        LiquidNavItem(icon = Icons.Filled.Home, label = "首页", badge = LiquidBadge.Count(3)),
        LiquidNavItem(icon = Icons.Filled.Search, label = "搜索", badge = LiquidBadge.Dot, contentDescription = "搜索"),
    )
    val layout = liquidNavLayout(
        items = items,
        maxVisible = 5,
        moreItem = LiquidNavItem(icon = Icons.Filled.MoreVert, label = "更多"),
    )

    // 主题：默认深浅自动切换，也可以显式给一套 token
    GlassTheme(tokens = GlassTokensDark.copy(itemHeight = 64.dp)) {
        val wide = rememberIsWideScreenLayout(minWidth = 600.dp, minHeight = 480.dp, maxAspectRatio = 1.6f)
        val labelsVisible = rememberLiquidNavLabelsVisible()
        val contentPadding = rememberBottomBarContentPadding()
        rememberBottomBarItemWidth(tabsCount = layout.slots.size)
        rememberGlassBlurSupported()

        if (wide) {
            // 侧栏：项数不限，超出高度自己滚
            LiquidNavigationRail(
                items = items,
                selectedIndex = 0,
                onSelected = {},
                expanded = true,
                onExpandedChange = {},
                scrollState = rememberScrollState(),
                hapticFeedbackEnabled = true,
                showLabels = labelsVisible,
            )
        } else {
            // 底栏：槽位来自 layout，点“更多”由调用方弹层
            FloatingBottomBar(
                selectedIndex = layout.slotIndexFor(0),
                onSelected = {},
                backdrop = backdrop,
                tabsCount = layout.slots.size,
                isBlurEnabled = true,
                hapticFeedbackEnabled = true,
            ) {
                layout.slots.forEachIndexed { index, slot ->
                    FloatingBottomBarItem(
                        selected = index == layout.slotIndexFor(0),
                        onClick = {},
                    ) {
                        Box {
                            Text(text = slot.item.label, fontSize = 11.sp, color = Color.White)
                            slot.item.badge?.let { LiquidBadgeView(it) }
                        }
                    }
                }
            }
        }

        ColumnLike(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            paddingBottom = contentPadding,
        ) {
            LiquidBadgeView(LiquidBadge.Dot)
            LiquidBadgeView(LiquidBadge.Count(120))
            LiquidBadgeView(LiquidBadge.Text("New"))

            LiquidGlassButton(text = "普通") {}
            LiquidGlassButton(text = "禁用", state = LiquidButtonState.Disabled) {}
            LiquidGlassButton(text = "加载中", state = LiquidButtonState.Loading) {}

            LiquidInlineMessage(text = "出错了", tone = LiquidMessageTone.Error)
            LiquidInlineMessage(text = "提示", tone = LiquidMessageTone.Info)
            LiquidInlineMessage(text = "暂无数据", tone = LiquidMessageTone.Empty)

            LiquidSnackbar(message = "已保存")

            // —— 玻璃家族：每个组件都过一遍编译期签名 ——
            LiquidCard { Text("卡片") }
            LiquidCard(onClick = {}) { Text("可点卡片") }
            LiquidListItem(
                title = "列表项",
                subtitle = "副标题",
                leading = { Text("★") },
                trailing = { Text("›") },
                onClick = {},
            )
            LiquidSwitch(label = "触觉", checked = true, onCheckedChange = {})
            LiquidSwitch(label = "禁用项", checked = false, onCheckedChange = {}, enabled = false)
            LiquidSegmented(options = listOf("A", "B"), selectedIndex = 0, onSelected = {})
            LiquidSearchField(query = "", onQueryChange = {}, placeholder = "搜索")
            LiquidTopBar(title = "标题", subtitle = "副标题", actions = { Text("⋯") })
            LiquidBottomSheet(visible = false, onDismiss = {}, title = "弹层") { Text("内容") }
            LiquidDialog(visible = false, onDismiss = {}, title = "对话框") { Text("内容") }

            // 替代 animateScrollTo 的逐帧滚动（避免 R8 内联把 Float 当 Unit）
            val demoScroll = rememberScrollState()
            androidx.compose.runtime.LaunchedEffect(Unit) { demoScroll.smoothScrollTo(0) }

            // 折叠屏姿态：两个避让扩展属性也要能被引用
            val posture = rememberWindowPosture()
            Column(modifier = Modifier.padding(bottom = posture.bottomOcclusion, end = posture.endOcclusion)) {}
        }
    }
}

/** 仅为了让自检文件不依赖页面级脚手架的最小容器。 */
@Composable
private fun ColumnLike(
    modifier: Modifier = Modifier,
    paddingBottom: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.padding(bottom = paddingBottom),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}
