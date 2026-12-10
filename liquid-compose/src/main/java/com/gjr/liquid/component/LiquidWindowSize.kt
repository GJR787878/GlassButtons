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

/** 切侧栏还要求的最小可用高度，低于它（横屏手机约 360dp 高）不切，否则 178dp 侧栏挤成一团。 */
val LiquidWideScreenMinHeight = 480.dp

/** 宽高比超过它视为“矮胖窗口”（横屏手机），即使宽度够也不切侧栏。 */
const val LiquidWideScreenMaxAspectRatio = 1.6f

/** 字号放大超过它就把导航文字收掉、只留图标，避免 200% 字体把底栏撑爆。 */
const val LiquidNavLabelMaxFontScale = 1.3f

/**
 * 是否应该用宽屏导航（[LiquidNavigationRail]）而不是底部导航栏（[FloatingBottomBar]）。
 *
 * 命中任一条件：
 * 1. 窗口宽度 ≥ [minWidth]，**且**（高度 ≥ [minHeight] 或 宽高比 < [maxAspectRatio]）；
 * 2. 折叠屏已展开 / 半折叠（WindowManager 报 `FoldingFeature`，state 为 FLAT 或 HALF_OPENED）；
 * 3. `smallestScreenWidthDp` ≥ [minWidth]（平板）。
 *
 * 第 1 条的高度/宽高比是二次判定：横屏手机（约 800×360dp）宽度够了但高度只有 360dp，
 * 硬切侧栏会把 178dp 的栏挤在很矮的窗口里，所以按矮胖窗口处理，继续用底栏。
 *
 * 折叠屏那条不依赖窗口宽度：外屏合上时宽度只有 400 多 dp，展开后由 FoldingFeature 通知重组。
 */
@Composable
fun rememberIsWideScreenLayout(
    minWidth: Dp = LiquidWideScreenMinWidth,
    minHeight: Dp = LiquidWideScreenMinHeight,
    maxAspectRatio: Float = LiquidWideScreenMaxAspectRatio,
): Boolean {
    val context = LocalContext.current
    val size = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val widthDp = with(density) { size.width.toDp() }
    val heightDp = with(density) { size.height.toDp() }
    val smallestWidthDp = context.resources.configuration.smallestScreenWidthDp.dp
    val fitsRailHeight = heightDp >= minHeight ||
        (heightDp.value > 0f && widthDp.value / heightDp.value < maxAspectRatio)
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

    return (widthDp >= minWidth && fitsRailHeight) ||
        foldableOpen ||
        smallestWidthDp >= minWidth
}

/**
 * 当前是否该显示导航文字：字号放大到 [LiquidNavLabelMaxFontScale] 以上时建议只留图标。
 * 底栏 / 侧栏都可以用它决定要不要画 label，保证大字号下不被撑破。
 */
@Composable
fun rememberLiquidNavLabelsVisible(): Boolean {
    val fontScale = LocalDensity.current.fontScale
    return fontScale <= LiquidNavLabelMaxFontScale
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
