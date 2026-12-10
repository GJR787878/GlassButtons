package com.gjr.liquid.component

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/** 宽屏阈值：窗口宽或 smallestScreenWidth 达到它就走侧边栏形态。 */
val LiquidWideScreenMinWidth = 600.dp

/**
 * 是否应该用宽屏导航（[LiquidNavigationRail]）而不是底部导航栏（[FloatingBottomBar]）。
 *
 * 命中任一条件：
 * 1. 当前窗口宽度 ≥ 600dp；
 * 2. 折叠屏已展开 / 半折叠（WindowManager 报 `FoldingFeature`，state 为 FLAT 或 HALF_OPENED）；
 * 3. `smallestScreenWidthDp` ≥ 600dp（平板）。
 *
 * 折叠屏那条不依赖窗口宽度：外屏合上时宽度只有 400 多 dp，展开后由 FoldingFeature 通知重组。
 */
@Composable
fun rememberIsWideScreenLayout(): Boolean {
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

    return widthDp >= LiquidWideScreenMinWidth ||
        foldableOpen ||
        smallestWidthDp >= LiquidWideScreenMinWidth
}

/**
 * 底部导航栏每项的推荐宽度：把 [FloatingBottomBar] 的底板铺到接近屏宽。
 *
 * 底板宽度 = 各项宽度之和（组件内部是 `Modifier.width(IntrinsicSize.Min)`，不按屏宽拉伸），
 * 所以每项给 `(窗口宽 - 左右外边距 - 内部 8dp) / tabsCount` 就能等分铺满。
 *
 * @param tabsCount 导航项数量（3 / 4 / 5 都可以）
 * @param outerHorizontalPadding 底板左右留白的总和（这里按两侧各 10dp 算）
 * @param innerHorizontalPadding 组件内部左右 padding（FloatingBottomBar 固定 8dp）
 * @param minWidth 单项最小宽度，避免项太多时挤成一团
 */
@Composable
fun rememberBottomBarItemWidth(
    tabsCount: Int,
    outerHorizontalPadding: Dp = 20.dp,
    innerHorizontalPadding: Dp = 8.dp,
    minWidth: Dp = 48.dp,
): Dp {
    val widthDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    if (tabsCount <= 0) return minWidth
    val each = (widthDp - outerHorizontalPadding - innerHorizontalPadding) / tabsCount
    return if (each < minWidth) minWidth else each
}
