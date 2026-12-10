package com.gjr.liquid.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 底栏默认要避让的系统区域：手势条 / 三键导航栏，以及弹出键盘。
 *
 * 用法：`FloatingBottomBar(windowInsets = LiquidBottomBarWindowInsets)`，
 * 同时用 [rememberBottomBarContentPadding] 给页面底部留出同样高度，Snackbar / FAB 才不会压住胶囊。
 */
val LiquidBottomBarWindowInsets: WindowInsets
    @Composable get() = WindowInsets.navigationBars.union(WindowInsets.ime)

/**
 * 页面内容需要预留的底部高度 = 底栏本体 + 外边距 + [extraGap] + 系统 inset。
 *
 * 约定：调用方把返回值传给页面根布局的 `padding(bottom = ...)`，
 * 不要把固定值（例如 132dp）写死在页面里，否则开 edge-to-edge 或弹出键盘时会被底栏压住。
 *
 * @param barHeight 底栏本体高度（`FloatingBottomBarItem` 内容高度，默认 64dp）
 * @param bottomMargin 底栏与屏幕底部的视觉间距（与 `FloatingBottomBar` 外层的 `padding(bottom=)` 保持一致）
 * @param extraGap 内容与底栏之间额外留的呼吸空间
 * @param windowInsets 底栏避让的 inset，默认与 [LiquidBottomBarWindowInsets] 一致
 */
@Composable
fun rememberBottomBarContentPadding(
    barHeight: Dp = 64.dp,
    bottomMargin: Dp = 16.dp,
    extraGap: Dp = 8.dp,
    windowInsets: WindowInsets = LiquidBottomBarWindowInsets,
): Dp {
    val insetBottom = windowInsets.asPaddingValues().calculateBottomPadding()
    return barHeight + bottomMargin + extraGap + insetBottom
}
