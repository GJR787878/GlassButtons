package com.gjr.liquid.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 导航项右上角的提示徽标颜色（未读红点 / 数字 / 文本共用）。 */
val LiquidBadgeColor: Color = Color(0xFFFF3B30)

/**
 * 导航项的提示徽标。
 *
 * - [Dot]：纯红点，适合“有未读但不显示数量”
 * - [Count]：数字角标，超过 99 自动显示 `99+`
 * - [Text]：短文本角标，例如 `New`
 */
@Immutable
sealed interface LiquidBadge {
    /** 纯红点。 */
    data object Dot : LiquidBadge

    /** 数字角标，`value <= 0` 视为无标（由调用方过滤），大于 [LiquidBadgeMaxCount] 显示 `99+`。 */
    data class Count(val value: Int) : LiquidBadge

    /** 短文本角标，建议不超过 4 个字符，超出会被胶囊撑宽。 */
    data class Text(val value: String) : LiquidBadge
}

/** 数字角标超过这个值就显示 `99+`，想放宽改这里即可（绘制与无障碍描述共用）。 */
const val LiquidBadgeMaxCount: Int = 99

/**
 * 徽标的统一绘制；侧边栏内部直接用它渲染，底栏的使用方也可以把它叠在 item 内容上。
 */
@Composable
fun LiquidBadgeView(badge: LiquidBadge, modifier: Modifier = Modifier) {
    when (badge) {
        is LiquidBadge.Dot -> {
            Box(
                modifier = modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(LiquidBadgeColor),
            )
        }

        is LiquidBadge.Count -> {
            val text = if (badge.value > LiquidBadgeMaxCount) "$LiquidBadgeMaxCount+" else badge.value.toString()
            BadgeCapsule(text, modifier)
        }

        is LiquidBadge.Text -> BadgeCapsule(badge.value, modifier)
    }
}

@Composable
private fun BadgeCapsule(text: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(LiquidBadgeColor)
            .padding(horizontal = 5.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            maxLines = 1,
            softWrap = false,
        )
    }
}
