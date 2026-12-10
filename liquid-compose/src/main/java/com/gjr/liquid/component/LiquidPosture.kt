package com.gjr.liquid.component

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/**
 * 折叠屏「姿态」信息。
 *
 * @property isSeparatingHinge 是否有分隔型铰链（铰链/折叠缝把窗口分成两块）
 * @property isVerticalHinge true 表示缝是竖的（左右分区，书本模式）；false 表示横的（上下分区，桌面模式）
 * @property start 缝在窗口内的起始坐标（竖缝看 x，横缝看 y）
 * @property thickness 缝的厚度，用于给内容留出避让空间
 */
@Immutable
data class LiquidWindowPosture(
    val isSeparatingHinge: Boolean = false,
    val isVerticalHinge: Boolean = true,
    val start: Dp = 0.dp,
    val thickness: Dp = 0.dp,
)

/**
 * 读取当前窗口姿态（是否被铰链分割、缝的位置与厚度）。
 *
 * 用法：把返回值喂给页面根布局，横缝就加 `padding(top/bottom)`，竖缝就加 `padding(start/end)`，
 * 这样内容不会画到那条缝上被截断。
 */
@Composable
fun rememberWindowPosture(): LiquidWindowPosture {
    val context = LocalContext.current
    val density = LocalDensity.current
    var posture by remember { mutableStateOf(LiquidWindowPosture()) }

    val activity = context as? Activity
    LaunchedEffect(activity) {
        val host = activity ?: return@LaunchedEffect
        runCatching {
            WindowInfoTracker.getOrCreate(host).windowLayoutInfo(host).collect { info ->
                val feature = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
                posture = if (feature == null) {
                    LiquidWindowPosture()
                } else {
                    val bounds = feature.bounds
                    val vertical = feature.orientation == FoldingFeature.Orientation.VERTICAL
                    LiquidWindowPosture(
                        isSeparatingHinge = feature.isSeparating,
                        isVerticalHinge = vertical,
                        start = with(density) { (if (vertical) bounds.left else bounds.top).toDp() },
                        thickness = with(density) {
                            (if (vertical) bounds.width() else bounds.height()).toDp()
                        },
                    )
                }
            }
        }
    }
    return posture
}

/** 横缝（桌面模式）时内容该留的下内边距；其它情况为 0。 */
val LiquidWindowPosture.bottomOcclusion: Dp
    get() = if (isSeparatingHinge && !isVerticalHinge) thickness else 0.dp

/** 竖缝（书本模式）时内容该留的右内边距；其它情况为 0。 */
val LiquidWindowPosture.endOcclusion: Dp
    get() = if (isSeparatingHinge && isVerticalHinge) thickness else 0.dp
